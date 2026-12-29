// rememberInfiniteTransition, from the Flexible type page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The font is Google Sans Flex, in app/src/main/res/font there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.flexibletype.rememberinfinitetransition

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RememberInfiniteTransitionExample() {
    BoxWithConstraints {
        val size = with(LocalDensity.current) { (maxWidth / 6.4f).coerceAtMost(88.dp).toSp().value }
        WavingWord("One hour by train".substringBefore(" by"), size, MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun WavingWord(word: String, size: Float, color: Color) {
    val at = rememberInfiniteTransition(label = "wave")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "wave")
    Row(Modifier.clearAndSetSemantics { contentDescription = word }) {
        word.forEachIndexed { i, letter ->
            WaveLetter(letter, size, color) { 0.5f + 0.5f * sin((at.value - i * 0.11f) * 2f * PI.toFloat()) }
        }
    }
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
