// RangeSlider, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.rangeslider

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RangeSliderExample() {
    Ranges()
}

@Composable
private fun Ranges() {
    val price = rememberRangeSliderState(24f, 68f, trackRange = 0f..100f)
    val counts = remember { List(28) { 0.18f + 0.8f * abs(sin(it * 0.21f) * sin(it * 0.9f + 1f)) } }
    val c = MaterialTheme.colorScheme
    Stack(ColumnWidth) {
        Stack(gap = 0.dp) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("$${price.startValue.roundToInt()}", style = MaterialTheme.typography.titleLargeEmphasized)
                Text("$${price.endValue.roundToInt()}", style = MaterialTheme.typography.titleLargeEmphasized)
            }
            Canvas(Modifier.fillMaxWidth().height(72.dp).padding(top = 8.dp)) {
                val step = size.width / counts.size
                counts.forEachIndexed { i, count ->
                    val at = (i + 0.5f) / counts.size * 100f
                    val h = size.height * count
                    drawRoundRect(
                        if (at in price.startValue..price.endValue) c.primary else c.secondaryContainer,
                        Offset(i * step + step * 0.15f, size.height - h), Size(step * 0.7f, h), CornerRadius(step * 0.35f),
                    )
                }
            }
            RangeSlider(price, { price.startValue = it.start; price.endValue = it.endInclusive })
        }
        val stepped = rememberRangeSliderState(2f, 6f, steps = 7, trackRange = 0f..8f)
        RangeSlider(
            stepped, { stepped.startValue = it.start; stepped.endValue = it.endInclusive },
            startThumb = { ShapeThumb(MaterialShapes.Clover4Leaf, c.tertiary) },
            endThumb = { ShapeThumb(MaterialShapes.Sunny, c.tertiary) },
            track = {
                SliderDefaults.Track(
                    it, 12.dp, Modifier.height(24.dp),
                    colors = SliderDefaults.colors(activeTrackColor = c.tertiary, activeTickColor = c.onTertiary, inactiveTrackColor = c.tertiaryContainer, inactiveTickColor = c.onTertiaryContainer),
                )
            },
        )
        RangeSlider(rememberRangeSliderState(0.3f, 0.7f), {}, enabled = false)
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun ShapeThumb(shape: RoundedPolygon, color: Color) =
    Box(Modifier.size(44.dp).background(color, shape.toShape()))

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()
