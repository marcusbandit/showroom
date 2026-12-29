// FontVariation.Settings, from the Flexible type page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The font is Google Sans Flex, in app/src/main/res/font there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.flexibletype.fontvariationsettings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt

@Composable
fun FontVariationSettingsExample() {
    FlexLab()
}

@Composable
private fun FlexLab() {
    var weight by remember { mutableFloatStateOf(700f) }
    var width by remember { mutableFloatStateOf(120f) }
    var round by remember { mutableFloatStateOf(100f) }
    var slant by remember { mutableFloatStateOf(0f) }
    var optical by remember { mutableFloatStateOf(60f) }
    val word = "Quick notes for today".substringBefore(' ')
    fun Float.near(step: Int) = (this / step).roundToInt() * step
    val axes = Axes(weight.near(20).coerceIn(1, 1000), width.near(3).coerceIn(25, 151), round.near(5), slant.roundToInt(), optical.near(6).coerceIn(6, 144))
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 12.dp), Alignment.Center) {
            val size = with(LocalDensity.current) { (maxWidth / 4.3f).coerceAtMost(128.dp).toSp() }
            Text(
                word, color = MaterialTheme.colorScheme.primary, softWrap = false, maxLines = 1,
                style = TextStyle(fontFamily = Families[axes], fontWeight = FontWeight(axes.weight), fontSize = size, lineHeight = size * 1.2f),
            )
        }
        AxisSlider("Weight", weight, 1f..1000f) { weight = it }
        AxisSlider("Width", width, 25f..151f) { width = it }
        AxisSlider("Roundness", round, 0f..100f) { round = it }
        AxisSlider("Slant", slant, -10f..0f) { slant = it }
        AxisSlider("Optical", optical, 6f..144f) { optical = it }
    }
}

private data class Axes(val weight: Int, val width: Int, val round: Int, val slant: Int, val size: Int)

private object Families {
    private val made = object : LinkedHashMap<Axes, FontFamily>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Axes, FontFamily>?) = size > 160
    }

    operator fun get(a: Axes): FontFamily = made.getOrPut(a) {
        flexFont(a.round.toFloat(), a.width.toFloat(), a.size.toFloat(), a.slant.toFloat(), listOf(a.weight))
    }
}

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

@Composable
private fun AxisSlider(name: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Tag(name, Modifier.width(72.dp))
        Slider(value, onChange, Modifier.weight(1f), valueRange = range)
        Tag("${value.roundToInt()}", Modifier.padding(start = 12.dp).width(36.dp))
    }
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")
