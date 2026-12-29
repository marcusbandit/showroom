// customItem, from the Button group page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.buttongroup.customitem

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun CustomItemExample() {
    PlayerRow()
}

@Composable
private fun PlayerRow() {
    var track by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val sources = remember { List(3) { MutableInteractionSource() } }
    val height = ButtonDefaults.LargeContainerHeight
    Stack(Modifier.widthIn(max = 420.dp), gap = 20.dp) {
        AnimatedContent(track, label = "track") { i ->
            val t = Sample.tracks[i]
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t.title, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(t.artist, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        ButtonGroup(
            overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
            modifier = Modifier.fillMaxWidth(),
            expandedRatio = 0.3f,
        ) {
            val previous = { track = (track - 1).mod(Sample.tracks.size) }
            val next = { track = (track + 1) % Sample.tracks.size }
            customItem(
                {
                    FilledTonalButton(
                        previous, ButtonDefaults.shapesFor(height), Modifier.weight(1f).animateWidth(sources[0]).height(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[0],
                    ) { Sym(R.drawable.sym_skip_previous_fill, Modifier.size(32.dp), "Previous") }
                },
                { menu -> DropdownMenuItem({ Text("Previous") }, { previous(); menu.dismiss() }) },
            )
            customItem(
                {
                    ToggleButton(
                        playing, { playing = it }, Modifier.weight(2f).animateWidth(sources[1]).height(height),
                        shapes = ToggleButtonDefaults.shapesFor(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[1],
                    ) {
                        Sym(
                            if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, Modifier.size(40.dp),
                            if (playing) "Pause" else "Play",
                        )
                    }
                },
                { menu -> DropdownMenuItem({ Text("Play") }, { playing = !playing; menu.dismiss() }) },
            )
            customItem(
                {
                    FilledTonalButton(
                        next, ButtonDefaults.shapesFor(height), Modifier.weight(1f).animateWidth(sources[2]).height(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[2],
                    ) { Sym(R.drawable.sym_skip_next_fill, Modifier.size(32.dp), "Next") }
                },
                { menu -> DropdownMenuItem({ Text("Next") }, { next(); menu.dismiss() }) },
            )
        }
    }
}

data class Track(val title: String, val artist: String, val album: String, val seconds: Int)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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
