// strokeCap, from the Progress indicator page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.progressindicator.strokecap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun StrokeCapExample() {
    var value by remember { mutableFloatStateOf(0.65f) }
    Stack(gap = 24.dp) {
        LinearProgressIndicator({ value }, Bar.height(8.dp), strokeCap = StrokeCap.Butt, gapSize = 0.dp, drawStopIndicator = {})
        LinearProgressIndicator({ value }, Bar.height(8.dp), strokeCap = StrokeCap.Round, gapSize = 12.dp)
        CircularProgressIndicator({ value }, Modifier.size(72.dp), strokeWidth = 8.dp, strokeCap = StrokeCap.Butt, gapSize = 0.dp)
        Dial(value) { value = it }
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
private fun Dial(value: Float, range: ClosedFloatingPointRange<Float> = 0f..1f, onChange: (Float) -> Unit) =
    Slider(value, onChange, Modifier.widthIn(max = 420.dp), valueRange = range)

private val Bar = Modifier.widthIn(max = 420.dp).fillMaxWidth()
