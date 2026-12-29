// track, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.track

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun TrackExample() {
    Stack(ColumnWidth, gap = 24.dp) {
        Scrubber()
        Waveform()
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
private fun Scrubber() {
    val track = Sample.tracks[0]
    val state = rememberSliderState(64f, trackRange = 0f..track.seconds.toFloat())
    var playing by remember { mutableStateOf(true) }
    LaunchedEffect(playing) {
        while (playing) {
            delay(250)
            if (!state.isDragging) state.value = if (state.value >= track.seconds) 0f else state.value + 0.25f
        }
    }
    val touch = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        FilledIconToggleButton(playing, { playing = it }, shapes = IconButtonDefaults.toggleableShapes(), modifier = Modifier.size(56.dp)) {
            Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (playing) "Pause" else "Play")
        }
        Stack(Modifier.weight(1f), gap = 0.dp) {
            Slider(
                state, { state.value = it }, interactionSource = touch,
                thumb = { SliderDefaults.Thumb(touch, thumbSize = DpSize(4.dp, 32.dp)) },
                track = { s ->
                    LinearWavyProgressIndicator(
                        progress = { s.coercedValueAsFraction },
                        modifier = Modifier.fillMaxWidth(),
                        gapSize = 8.dp,
                        amplitude = { if (playing && !s.isDragging) 1f else 0f },
                    )
                },
            )
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Tag(clock(state.value))
                Tag(clock(track.seconds.toFloat()))
            }
        }
    }
}

data class Track(val title: String, val artist: String, val album: String, val seconds: Int)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private fun clock(seconds: Float) = "%d:%02d".format(seconds.toInt() / 60, seconds.toInt() % 60)

@Composable
private fun Waveform() {
    val state = rememberSliderState(0.35f)
    val touch = remember { MutableInteractionSource() }
    val bars = remember { List(44) { 0.2f + 0.8f * abs(sin(it * 0.55f) * sin(it * 0.17f + 0.6f)) } }
    val c = MaterialTheme.colorScheme
    Slider(
        state, { state.value = it }, interactionSource = touch,
        thumb = { SliderDefaults.Thumb(touch, thumbSize = DpSize(4.dp, 64.dp), colors = SliderDefaults.colors(thumbColor = c.tertiary)) },
        track = { s ->
            Canvas(Modifier.fillMaxWidth().height(56.dp)) {
                val step = size.width / bars.size
                val at = size.width * s.coercedValueAsFraction
                bars.forEachIndexed { i, bar ->
                    val x = (i + 0.5f) * step
                    if (abs(x - at) > 6.dp.toPx()) {
                        val h = size.height * bar
                        drawLine(
                            if (x < at) c.tertiary else c.tertiaryContainer,
                            Offset(x, (size.height - h) / 2), Offset(x, (size.height + h) / 2), step * 0.55f, StrokeCap.Round,
                        )
                    }
                }
            }
        },
    )
}

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

object Sample {
    val tracks: List<Track> = listOf(
        Track("Sunday", "Eric", "North", 214),
        Track("Drive", "Vera", "Transit", 186),
        Track("Home", "Nolan", "Rooms", 248),
        Track("October", "Tessa", "Months", 195),
        Track("Morning", "Jude", "Hours", 162),
        Track("Coast", "Joel", "Maps", 279),
        Track("Two days", "Adam", "Later", 231),
        Track("Station", "Maya", "Lines", 304)
    )
}
