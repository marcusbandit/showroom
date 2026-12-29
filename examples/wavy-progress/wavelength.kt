// wavelength, from the Wavy progress page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.wavyprogress.wavelength

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun WavelengthExample() {
    var value by remember { mutableFloatStateOf(40f) }
    WaveStage("${value.roundToInt()} dp", wavelength = value.roundToInt().dp) { Dial(value, 24f..96f) { value = it } }
}

@Composable
private fun WaveStage(
    tag: String,
    amplitude: Float = 1f,
    wavelength: Dp = 40.dp,
    speed: Dp = 40.dp,
    width: Dp = 8.dp,
    slider: @Composable () -> Unit,
) {
    val stroke = thick(width)
    Stack(gap = 24.dp) {
        CircularWavyProgressIndicator(
            { 0.7f }, Modifier.size(120.dp), stroke = stroke, trackStroke = stroke,
            amplitude = { amplitude }, wavelength = wavelength, waveSpeed = speed, gapSize = 8.dp,
        )
        LinearWavyProgressIndicator(
            { 0.7f }, Bar.height(36.dp), stroke = stroke, trackStroke = stroke,
            amplitude = { amplitude }, wavelength = wavelength, waveSpeed = speed, gapSize = 8.dp,
        )
        Tag(tag)
        slider()
    }
}

@Composable
private fun thick(width: Dp): Stroke {
    val density = LocalDensity.current
    return remember(width, density) { Stroke(with(density) { width.toPx() }, cap = StrokeCap.Round) }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

@Composable
private fun Dial(value: Float, range: ClosedFloatingPointRange<Float> = 0f..1f, onChange: (Float) -> Unit) =
    Slider(value, onChange, Modifier.widthIn(max = 420.dp), valueRange = range)

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Bar = Modifier.widthIn(max = 420.dp).fillMaxWidth()
