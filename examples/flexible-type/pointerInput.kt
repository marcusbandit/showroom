// pointerInput, from the Flexible type page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The font is Google Sans Flex, in app/src/main/res/font there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.flexibletype.pointerinput

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.R
import kotlin.math.exp
import kotlin.math.roundToInt

@Composable
fun PointerInputExample() {
    BoxWithConstraints {
        val size = with(LocalDensity.current) { (maxWidth / 6.6f).coerceAtMost(88.dp).toSp().value }
        TouchWord("Calendar", size)
    }
}

@Composable
private fun TouchWord(word: String, size: Float) {
    var touch by remember { mutableStateOf<Offset?>(null) }
    var width by remember { mutableFloatStateOf(1f) }
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 120.dp).pointerInput(Unit) { fingerAcross { touch = it; width = this.size.width.toFloat() } }
            .clearAndSetSemantics { contentDescription = word },
        Arrangement.Center, Alignment.CenterVertically,
    ) {
        word.forEachIndexed { i, letter ->
            val at = touch
            val near = if (at == null) 0.16f else {
                val d = at.x / width * word.length - (i + 0.5f)
                0.1f + 0.9f * exp(-d * d / 2.2f)
            }
            val level = animateFloatAsState(near, spring(0.5f, 260f), label = "near")
            val color by animateColorAsState(if (near > 0.5f) c.primary else c.onSurface, label = "color")
            WaveLetter(letter, size, color) { level.value }
        }
    }
}

internal suspend fun PointerInputScope.fingerAcross(onMeant: () -> Unit = {}, move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    var start: PointerInputChange? = null
    val decided = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
        true
    }
    if (decided == null) {
        onMeant()
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
    }
    val across = start
    if (across != null) {
        onMeant()
        move(across.position)
        horizontalDrag(across.id) { it.consume(); move(it.position) }
    } else if (currentEvent.changes.none { it.pressed || it.isConsumed }) {
        onMeant()
    }
    move(null)
}

@Composable
private fun WaveLetter(letter: Char, size: Float, color: Color, level: () -> Float) {
    val now by rememberUpdatedState(level)
    val step by remember { derivedStateOf { (now() * (WaveSteps - 1)).roundToInt().coerceIn(0, WaveSteps - 1) } }
    Text(
        letter.toString(), color = color, softWrap = false,
        style = TextStyle(fontFamily = waveFont(step), fontWeight = waveWeight(step), fontSize = size.sp, lineHeight = (size * 1.2f).sp),
    )
}

private fun waveFont(step: Int) = Families[Axes(160 + step * 65, 72 + step * 5, 100, 0, 60)]

private object Families {
    private val made = object : LinkedHashMap<Axes, FontFamily>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Axes, FontFamily>?) = size > 160
    }

    operator fun get(a: Axes): FontFamily = made.getOrPut(a) {
        flexFont(a.round.toFloat(), a.width.toFloat(), a.size.toFloat(), a.slant.toFloat(), listOf(a.weight))
    }
}

private data class Axes(val weight: Int, val width: Int, val round: Int, val slant: Int, val size: Int)

fun flexFont(
    round: Float = 100f,
    width: Float = 100f,
    size: Float = 18f,
    slant: Float = 0f,
    weights: List<Int> = listOf(400, 500, 600, 700, 800),
): FontFamily = FontFamily(
    weights.map { weight ->
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("wght", weight.toFloat()),
                FontVariation.Setting("wdth", width),
                FontVariation.Setting("ROND", round),
                FontVariation.Setting("opsz", size),
                FontVariation.Setting("slnt", slant),
            ),
        )
    },
)

private fun waveWeight(step: Int) = FontWeight(160 + step * 65)

private const val WaveSteps = 13
