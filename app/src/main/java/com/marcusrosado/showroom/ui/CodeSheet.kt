package com.marcusrosado.showroom.ui

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Specimen
import com.marcusrosado.showroom.data.Code
import com.marcusrosado.showroom.data.Ink
import com.marcusrosado.showroom.data.Source
import com.marcusrosado.showroom.data.inks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** What a hold on an example does, for a screen reader. */
const val ShowCode = "show Compose code"

/** Holding it opens its code, wherever nothing inside it answers the finger itself. */
@Composable
fun Modifier.holdForCode(onCode: () -> Unit): Modifier {
    val show by rememberUpdatedState(onCode)
    val haptics = LocalHapticFeedback.current
    return pointerInput(haptics) {
        awaitEachGesture {
            val down = awaitFirstDown()
            if (awaitLongPressOrCancellation(down.id) == null) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            show()
            // Letting go is not a tap on what lies under the finger.
            do {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
        }
    }
}

private val reading = Mutex()
private var read: Source? = null

/** The code of one example. What it calls of the app's own waits closed under it. */
@Composable
fun CodeSheet(element: Element, specimen: Specimen, seam: Seam?, onDismiss: () -> Unit) {
    val assets = LocalContext.current.applicationContext.assets
    val code by produceState<Code?>(null, element, specimen) {
        value = withContext(Dispatchers.Default) {
            val source = reading.withLock { read ?: Source.read(assets).also { read = it } }
            source.code(element.name, specimen.name, specimen.index, element.specimens.size)
        }
    }
    BottomSheet(seam, onDismiss) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, bottom = 12.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            Text(
                specimen.name.wrappable(), Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            CopyButton { code?.file }
        }
        // Holds the sheet open at a height while the code is cut.
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 160.dp), Arrangement.spacedBy(3.dp)) {
            code?.let { c ->
                val last = c.parts.lastIndex
                Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) { Lines(c.body, Modifier.padding(vertical = 20.dp)) }
                Column(Modifier.padding(top = 13.dp), Arrangement.spacedBy(3.dp)) {
                    c.parts.forEachIndexed { i, part -> PartRow(part.name, part.text, first = i == 0, last = i == last) }
                }
            }
        }
    }
}

@Composable
private fun CopyButton(text: () -> String?) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copies by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(copies) {
        if (copies == 0) return@LaunchedEffect
        done = true
        delay(1600)
        done = false
    }
    FilledTonalIconButton(
        onClick = {
            val file = text() ?: return@FilledTonalIconButton
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Kotlin", file)))
                copies++
            }
        },
        shapes = IconButtonDefaults.shapes(),
    ) {
        if (done) Sym(R.drawable.sym_check, description = "Code copied") else Sym(R.drawable.sym_content_copy, description = "Copy code")
    }
}

@Composable
private fun PartRow(name: String, text: String, first: Boolean, last: Boolean) {
    var open by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme

    @Composable
    fun corner(outer: Boolean) =
        animateDpAsState(if (open || outer) 28.dp else 6.dp, motion.fastSpatialSpec(), label = "corner").value.coerceAtLeast(0.dp)
    val top = corner(first)
    val bottom = corner(last)
    val turn by animateFloatAsState(if (open) 180f else 0f, motion.fastSpatialSpec(), label = "turn")
    Surface(shape = RoundedCornerShape(top, top, bottom, bottom), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { open = !open }.heightIn(min = 56.dp).padding(start = 20.dp, end = 16.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                Text(name.wrappable(), Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.titleSmall)
                Sym(R.drawable.sym_expand_more, Modifier.graphicsLayer { rotationZ = turn }, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AnimatedVisibility(
                open,
                enter = expandVertically(motion.defaultEffectsSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultEffectsSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) { Lines(text, Modifier.padding(bottom = 20.dp)) }
        }
    }
}

/** Kotlin that keeps its lines, however long, and moves sideways. */
@Composable
private fun Lines(text: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val painted = remember(text, colors) { paint(text, colors) }
    SelectionContainer {
        Box(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(painted, color = colors.onSurface, fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 20.sp, softWrap = false)
        }
    }
}

private val Keywords = setOf(
    "fun", "val", "var", "if", "else", "when", "for", "while", "do", "return", "in", "is", "as", "by", "class", "object", "data", "private", "internal",
    "true", "false", "null", "this", "it", "vararg", "override", "const", "suspend", "inline", "enum", "sealed", "break", "continue", "try", "catch", "finally",
)
private val Token = Regex("""@?[A-Za-z_]\w*|\d[\w.]*""")

private fun paint(text: String, colors: ColorScheme): AnnotatedString = buildAnnotatedString {
    val inks = inks(text)
    var at = 0
    while (at < text.length) {
        val ink = inks[at]
        var end = at
        while (end < text.length && inks[end] == ink) end++
        val run = text.substring(at, end)
        when (ink) {
            Ink.Text -> withStyle(SpanStyle(colors.tertiary)) { append(run) }
            Ink.Comment -> withStyle(SpanStyle(colors.onSurfaceVariant)) { append(run) }
            Ink.Code -> {
                var from = 0
                for (token in Token.findAll(run)) {
                    append(run, from, token.range.first)
                    val word = token.value
                    val style = when {
                        word in Keywords -> SpanStyle(colors.primary, fontWeight = FontWeight.Bold)
                        word[0].isDigit() || word[0] == '@' -> SpanStyle(colors.tertiary)
                        else -> null
                    }
                    if (style != null) withStyle(style) { append(word) } else append(word)
                    from = token.range.last + 1
                }
                append(run, from, run.length)
            }
        }
        at = end
    }
}
