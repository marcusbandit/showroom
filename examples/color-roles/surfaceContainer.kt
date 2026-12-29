// surfaceContainer, from the Color roles page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// Needs com.materialkolor:material-kolor:5.0.1.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.colorroles.surfacecontainer

import android.content.ClipData
import androidx.activity.compose.PredictiveBackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.materialkolor.hct.Hct
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SurfaceContainerExample() {
    val c = MaterialTheme.colorScheme
    RoleList(
        Role("surfaceContainerLowest", c.surfaceContainerLowest, c.onSurface, "onSurface"),
        Role("surfaceContainerLow", c.surfaceContainerLow, c.onSurface, "onSurface"),
        Role("surfaceContainer", c.surfaceContainer, c.onSurface, "onSurface"),
        Role("surfaceContainerHigh", c.surfaceContainerHigh, c.onSurface, "onSurface"),
        Role("surfaceContainerHighest", c.surfaceContainerHighest, c.onSurface, "onSurface"),
    )
}

@Composable
internal fun RoleList(vararg roles: Role) {
    var open by remember { mutableStateOf<Int?>(null) }
    // The row a hold began on and where the finger was, or null when nothing is held.
    var held by remember { mutableStateOf<Pair<Int, Float>?>(null) }
    var finger by remember { mutableFloatStateOf(0f) }
    var leaving by remember { mutableFloatStateOf(0f) }
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val text = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val count = roles.size
    val row = RowHeight * text
    // Large letters grow less than small ones, and most of these are large.
    val full = OpenHeight * ((1f + text) / 2f)
    // A back swipe starts to close it.
    val tall = full - (full - row) * (0.3f * leaving)
    // The rest give up their height for the open one, and a short list grows by what is missing.
    val sliver = ((row * count - tall) / (count - 1)).coerceIn(SliverHeight, row)
    // The list itself never overshoots, or everything below it on the page would shake.
    val height by animateDpAsState(
        (if (open == null) row * count else tall + sliver * (count - 1)) + Gap * (count - 1), motion.defaultEffectsSpec(), label = "height",
    )
    // Only there while a role is open, so of two lists the one opened last closes first.
    if (open != null) PredictiveBackHandler { events ->
        try {
            events.collect { leaving = it.progress }
            open = null
        } finally {
            leaving = 0f
        }
    }
    Column(
        Modifier.widthIn(max = 560.dp).fillMaxWidth().height(height).pointerInput(count, row) {
            val step = (row + Gap).toPx()
            awaitEachGesture {
                finger = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).position.y
                held = null
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val touch = event.changes.first()
                    finger = touch.position.y
                    val from = held
                    if (from != null && touch.pressed && touch.positionChanged()) {
                        // By how far it slid and the height of a row at rest. The rows themselves are on the move.
                        val at = (from.first + ((finger - from.second) / step).roundToInt()).coerceIn(0, count - 1)
                        if (at != open) {
                            open = at
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        }
                        touch.consume()
                    }
                } while (event.changes.any { it.pressed })
                held = null
            }
        },
        Arrangement.spacedBy(Gap),
    ) {
        roles.forEachIndexed { i, role ->
            val share by animateFloatAsState(
                (if (open == null) row else if (open == i) tall else sliver).value, motion.defaultSpatialSpec(), label = "share",
            )
            RoleRow(
                role,
                Modifier.weight(share.coerceAtLeast(1f)),
                first = i == 0,
                last = i == count - 1,
                open = open == i,
                squeezed = open != null && open != i,
                onTap = if (open == null) null else ({ open = if (open == i) null else i }),
                onHold = { open = i; held = i to finger },
            )
        }
    }
}

internal class Role(val name: String, val color: Color, val on: Color, val onName: String)

@Composable
private fun RoleRow(
    role: Role, modifier: Modifier, first: Boolean, last: Boolean, open: Boolean, squeezed: Boolean,
    /** What a tap does instead of trading the colours. */
    onTap: (() -> Unit)?,
    onHold: () -> Unit,
) {
    var flipped by remember { mutableStateOf(false) }
    var taps by remember { mutableIntStateOf(0) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        flipped = true
        delay(1400)
        flipped = false
    }
    val motion = MaterialTheme.motionScheme
    val touch = remember { MutableInteractionSource() }
    val down by touch.collectIsPressedAsState()
    // The row a hold began on stays pressed until the finger lifts, also when it has slid on.
    val pressed = down && !squeezed
    val swap by animateFloatAsState(if (flipped && !open) 1f else 0f, motion.defaultEffectsSpec(), label = "swap")
    val detail by animateFloatAsState(if (open) 1f else 0f, motion.defaultEffectsSpec(), label = "detail")
    val label by animateFloatAsState(if (open || squeezed) 0f else 1f, motion.defaultEffectsSpec(), label = "label")

    @Composable
    fun corner(outer: Boolean): Dp {
        val to = if (open || pressed || flipped) 28.dp else if (outer) 20.dp else 6.dp
        return animateDpAsState(to, motion.fastSpatialSpec(), label = "corner").value.coerceAtLeast(0.dp)
    }
    val top = corner(first)
    val bottom = corner(last)
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    val back = lerp(role.color, role.on, swap)
    val front = lerp(role.on, role.color, swap)
    // Some surfaces are the very colour of the stage they lie on.
    val low = role.name.startsWith("surface") && role.name != "surfaceTint" || role.name == "background" || role.name == "scrim"
    val edge = if (low) MaterialTheme.colorScheme.outlineVariant else Color.Transparent
    Box(
        modifier.fillMaxWidth().clip(shape).background(back).border(1.dp, edge, shape).combinedClickable(
            interactionSource = touch,
            indication = if (squeezed) null else ripple(color = front),
            onLongClickLabel = "Open",
            onLongClick = onHold,
            onClick = { if (onTap != null) onTap() else taps++ },
        ).semantics { if (squeezed) contentDescription = role.name },
        Alignment.CenterStart,
    ) {
        if (label > 0f) Row(
            Modifier.wrapContentHeight(unbounded = true).graphicsLayer { alpha = label }.padding(horizontal = 16.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text((if (flipped) role.onName else role.name).wrappable(), color = front, style = MaterialTheme.typography.labelLargeEmphasized)
                Text((if (flipped) role.name else role.onName).wrappable(), color = front, style = MaterialTheme.typography.labelMedium)
            }
            // Very large text needs the whole width for the names. The open row still has the value.
            if (LocalDensity.current.fontScale < 1.5f) Text(
                (if (flipped) role.on else role.color).hex(), color = front, style = MaterialTheme.typography.labelMedium,
            )
        }
        if (detail > 0f) RoleDetail(
            role, Modifier.wrapContentHeight(unbounded = true).graphicsLayer { alpha = detail }.padding(start = 20.dp, end = 12.dp),
        )
    }
}

fun String.wrappable() = replace(Hump, "\u200B")

internal fun Color.hex() = "#%06X".format(toArgb() and 0xFFFFFF)

@Composable
private fun RoleDetail(role: Role, modifier: Modifier) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val type = MaterialTheme.typography
    val hex = role.color.hex()
    CompositionLocalProvider(LocalContentColor provides role.on) {
        Column(modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
            Text(role.name.wrappable(), style = type.titleMediumEmphasized)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(hex, Modifier.weight(1f), style = type.displaySmallEmphasized, maxLines = 1, softWrap = false)
                IconButton({ scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(role.name, hex))) } }) {
                    Sym(R.drawable.sym_content_copy, description = "Copy")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Tone ${Hct.fromInt(role.color.toArgb()).tone.roundToInt()}", style = type.labelLarge)
                Text("%.1f:1 %s".format(Locale.ROOT, contrast(role.color, role.on), role.onName), style = type.labelLarge)
            }
        }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private fun contrast(a: Color, b: Color): Float {
    val (x, y) = a.luminance() to b.luminance()
    return (max(x, y) + 0.05f) / (min(x, y) + 0.05f)
}

private val RowHeight = 64.dp

private val OpenHeight = 176.dp

private val SliverHeight = 18.dp

private val Gap = 3.dp

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")
