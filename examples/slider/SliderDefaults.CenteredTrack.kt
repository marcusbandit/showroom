// SliderDefaults.CenteredTrack, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.sliderdefaultscenteredtrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun SliderDefaultsCenteredTrackExample() {
    Stack(ColumnWidth) {
        val plain = rememberSliderState(-0.4f, trackRange = -1f..1f)
        Slider(plain, { plain.value = it }, track = { SliderDefaults.CenteredTrack(it) })
        val warm = rememberSliderState(2f, steps = 9, trackRange = -5f..5f)
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Slider(
                warm, { warm.value = it }, Modifier.weight(1f),
                track = { SliderDefaults.CenteredTrack(it, Modifier.height(40.dp), trackCornerSize = 12.dp) },
            )
            val v = warm.value.roundToInt()
            Text(if (v > 0) "+$v" else "$v", Modifier.width(36.dp), style = MaterialTheme.typography.titleLargeEmphasized)
        }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()
