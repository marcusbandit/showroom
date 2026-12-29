// FontVariation.Setting, from the Flexible type page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The font is Google Sans Flex, in app/src/main/res/font there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.flexibletype.fontvariationsetting

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.R

@Composable
fun FontVariationSettingExample() {
    AxisRows()
}

@Composable
private fun AxisRows() {
    val base = Axes(500, 100, 0, 0, 48)
    val rows = listOf(
        "wght" to listOf(100, 300, 500, 700, 1000).map { base.copy(weight = it) to it },
        "wdth" to listOf(25, 60, 100, 125, 151).map { base.copy(weight = 700, width = it) to it },
        "ROND" to listOf(0, 25, 50, 75, 100).map { base.copy(weight = 800, round = it) to it },
        "slnt" to listOf(0, -3, -5, -8, -10).map { base.copy(weight = 600, slant = it) to it },
        "opsz" to listOf(6, 18, 48, 96, 144).map { base.copy(weight = 600, size = it) to it },
    )
    val c = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
        rows.forEachIndexed { r, (axis, cells) ->
            Column {
                Tag(axis)
                Row(Modifier.fillMaxWidth()) {
                    cells.forEach { (axes, value) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Rg", color = listOf(c.primary, c.tertiary, c.secondary)[r % 3], softWrap = false,
                                style = TextStyle(fontFamily = Families[axes], fontWeight = FontWeight(axes.weight), fontSize = 34.sp, lineHeight = 44.sp),
                            )
                            Tag("$value")
                        }
                    }
                }
            }
        }
    }
}

private data class Axes(val weight: Int, val width: Int, val round: Int, val slant: Int, val size: Int)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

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

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")
