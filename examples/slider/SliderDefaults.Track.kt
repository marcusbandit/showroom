// SliderDefaults.Track, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.sliderdefaultstrack

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SliderDefaultsTrackExample() {
    Stack(ColumnWidth, gap = 12.dp) {
        TrackSizes.forEachIndexed { i, size ->
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Tag(size.name, Modifier.width(20.dp))
                InsetSlider(rememberSliderState(0.7f - i * 0.1f), size, Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Spacer(Modifier.width(20.dp))
            InsetSlider(rememberSliderState(0.5f), TrackSizes[2], Modifier.weight(1f), enabled = false)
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

private class TrackSize(val name: String, val track: Dp, val handle: Dp, val corner: Dp, val icon: Dp)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

@Composable
private fun InsetSlider(
    state: SliderState,
    size: TrackSize,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    enabled: Boolean = true,
    icon: (Float) -> Int = ::volume,
) {
    val touch = remember { MutableInteractionSource() }
    val track: @Composable (SliderState) -> Unit = { s ->
        val c = MaterialTheme.colorScheme
        val near = if (enabled) c.onPrimary else c.surface
        val far = if (enabled) c.onSecondaryContainer else c.onSurface.copy(alpha = 0.38f)
        val id by remember(s) { derivedStateOf { icon(s.coercedValueAsFraction) } }
        val painter = painterResource(id)
        var length by remember { mutableIntStateOf(0) }
        val room = with(LocalDensity.current) { (size.icon + 28.dp).toPx() }
        val fits by remember(s, room) { derivedStateOf { length * s.coercedValueAsFraction > room } }
        val inside by animateFloatAsState(if (fits) 1f else 0f, MaterialTheme.motionScheme.fastEffectsSpec(), label = "inside")
        val inset = Modifier.onSizeChanged { length = if (vertical) it.height else it.width }.drawWithContent {
            drawContent()
            if (size.icon == 0.dp) return@drawWithContent
            val side = size.icon.toPx()
            val pad = 12.dp.toPx()
            val gap = 8.dp.toPx()
            if (vertical) {
                val x = (this.size.width - side) / 2
                val at = this.size.height * (1f - s.coercedValueAsFraction)
                icon(painter, x, this.size.height - pad - side, side, inside, near)
                icon(painter, x, at - gap - pad - side, side, 1f - inside, far)
            } else {
                val y = (this.size.height - side) / 2
                val at = this.size.width * s.coercedValueAsFraction
                icon(painter, pad, y, side, inside, near)
                icon(painter, at + gap + pad, y, side, 1f - inside, far)
            }
        }
        SliderDefaults.Track(
            s, size.corner,
            if (vertical) Modifier.width(size.track).fillMaxHeight().then(inset) else Modifier.height(size.track).then(inset),
            enabled = enabled,
        )
    }
    if (vertical) {
        VerticalSlider(
            state, { state.value = it }, modifier, enabled, topToBottom = false, interactionSource = touch,
            thumb = { SliderDefaults.Thumb(touch, isVertical = true, enabled = enabled, thumbSize = DpSize(size.handle, 4.dp)) },
            track = track,
        )
    } else {
        Slider(
            state, { state.value = it }, modifier, enabled, interactionSource = touch,
            thumb = { SliderDefaults.Thumb(touch, enabled = enabled, thumbSize = DpSize(4.dp, size.handle)) },
            track = track,
        )
    }
}

private fun volume(f: Float) = when {
    f <= 0.001f -> R.drawable.sym_volume_off_fill
    f < 0.5f -> R.drawable.sym_volume_down_fill
    else -> R.drawable.sym_volume_up_fill
}

private fun ContentDrawScope.icon(painter: Painter, x: Float, y: Float, side: Float, alpha: Float, color: Color) {
    if (alpha > 0.01f) translate(x, y) { with(painter) { draw(Size(side, side), alpha.coerceIn(0f, 1f), ColorFilter.tint(color)) } }
}

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

private val TrackSizes = listOf(
    TrackSize("XS", 16.dp, 44.dp, 8.dp, 0.dp),
    TrackSize("S", 24.dp, 44.dp, 8.dp, 0.dp),
    TrackSize("M", 40.dp, 52.dp, 12.dp, 24.dp),
    TrackSize("L", 56.dp, 68.dp, 16.dp, 24.dp),
    TrackSize("XL", 96.dp, 108.dp, 28.dp, 32.dp),
)
