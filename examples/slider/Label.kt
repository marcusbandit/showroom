// Label, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.label

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun LabelExample() {
    Stack(ColumnWidth.padding(top = 48.dp), gap = 40.dp) {
        Pin()
        val state = rememberSliderState(40f, trackRange = 0f..100f)
        val touch = remember { MutableInteractionSource() }
        Slider(
            state, { state.value = it }, interactionSource = touch,
            thumb = { s ->
                Label(
                    label = {
                        PlainTooltip(Modifier.sizeIn(minWidth = 48.dp, minHeight = 32.dp).wrapContentWidth()) {
                            Text("${s.value.roundToInt()}", style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    interactionSource = touch,
                ) { SliderDefaults.Thumb(touch) }
            },
        )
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
private fun Pin() {
    val state = rememberSliderState(62f, trackRange = 0f..100f)
    val touch = remember { MutableInteractionSource() }
    Slider(
        state, { state.value = it }, interactionSource = touch,
        thumb = { s ->
            val at = s.coercedValueAsFraction
            val behind by animateFloatAsState(at, spring(0.35f, Spring.StiffnessMediumLow), label = "lean")
            val grow by animateFloatAsState(if (s.isDragging) 1.2f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
            Box {
                SliderDefaults.Thumb(touch)
                Box(
                    Modifier.align(Alignment.TopCenter)
                        .layout { measurable, _ ->
                            val p = measurable.measure(Constraints())
                            layout(0, 0) { p.place(-p.width / 2, -p.height - 14.dp.roundToPx()) }
                        }
                        .size(44.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 1.2f)
                            rotationZ = ((behind - at) * 160f).coerceIn(-40f, 40f)
                            scaleX = grow
                            scaleY = grow
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.fillMaxSize().graphicsLayer { rotationZ = 45f }
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50, 50, 8, 50)),
                    )
                    Text("${s.value.roundToInt()}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLargeEmphasized)
                }
            }
        },
    )
}

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()
