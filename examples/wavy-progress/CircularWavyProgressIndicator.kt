// CircularWavyProgressIndicator, from the Wavy progress page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.wavyprogress.circularwavyprogressindicator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun CircularWavyProgressIndicatorExample() {
    var value by remember { mutableFloatStateOf(0.6f) }
    val stroke = thick(12.dp)
    Stack(gap = 24.dp) {
        Box(contentAlignment = Alignment.Center) {
            CircularWavyProgressIndicator({ value }, Modifier.size(192.dp), stroke = stroke, trackStroke = stroke, wavelength = 40.dp, gapSize = 8.dp)
            Text("${(value * 100).roundToInt()}%", style = MaterialTheme.typography.displaySmallEmphasized)
        }
        Dial(value) { value = it }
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
private fun Dial(value: Float, range: ClosedFloatingPointRange<Float> = 0f..1f, onChange: (Float) -> Unit) =
    Slider(value, onChange, Modifier.widthIn(max = 420.dp), valueRange = range)
