// Slider, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.slider

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SliderExample() {
    Stack(ColumnWidth) {
        val plain = rememberSliderState(0.4f)
        Slider(plain, { plain.value = it })
        val size = rememberSliderState(26f, steps = 4, trackRange = 14f..44f)
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            Slider(size, { size.value = it }, Modifier.weight(1f))
            Box(Modifier.size(72.dp, 56.dp), contentAlignment = Alignment.Center) {
                val sp by animateFloatAsState(size.value, MaterialTheme.motionScheme.fastSpatialSpec(), label = "size")
                Text("Aa", Modifier.wrapContentSize(unbounded = true), fontSize = sp.sp, softWrap = false)
            }
        }
        Slider(rememberSliderState(0.6f), {}, enabled = false)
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
