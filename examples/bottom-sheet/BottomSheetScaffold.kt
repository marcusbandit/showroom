// BottomSheetScaffold, from the Bottom sheet page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.bottomsheet.bottomsheetscaffold

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun BottomSheetScaffoldExample() {
    Player()
}

@Composable
private fun Player() {
    var track by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    val scaffold = rememberBottomSheetScaffoldState()
    BottomSheetScaffold(
        scaffoldState = scaffold,
        sheetPeekHeight = 128.dp + LocalNavBar.current,
        sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        sheetContent = {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = { Avatar(track, 56.dp, MaterialTheme.shapes.large) },
                supportingContent = { Text(Sample.tracks[track].artist) },
                trailingContent = {
                    FilledIconToggleButton(playing, { playing = it }, shapes = IconButtonDefaults.toggleableShapes()) {
                        Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (playing) "Pause" else "Play")
                    }
                },
            ) { Text(Sample.tracks[track].title, style = MaterialTheme.typography.titleMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            LazyColumn(Modifier.height(320.dp + LocalNavBar.current), contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 16.dp + LocalNavBar.current), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                itemsIndexed(Sample.tracks) { i, t ->
                    SegmentedListItem(
                        selected = i == track,
                        onClick = { track = i; playing = true },
                        shapes = ListItemDefaults.segmentedShapes(i, Sample.tracks.size),
                        supportingContent = { Text(t.album) },
                        trailingContent = { Text("%d:%02d".format(t.seconds / 60, t.seconds % 60)) },
                    ) { Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        },
    ) {
        LazyVerticalGrid(
            GridCells.Adaptive(132.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 140.dp + LocalNavBar.current),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Sample.tracks.size) { i ->
                val corner by animateDpAsState(if (i == track) 48.dp else 20.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "corner")
                PersonPhoto(
                    i, Modifier.aspectRatio(1f).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))).clickable { track = i; playing = true },
                    zoom = 0.3f, contentDescription = Sample.tracks[i].title,
                )
            }
        }
    }
}

data class Track(val title: String, val artist: String, val album: String, val seconds: Int)

@Composable
private fun Avatar(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

val LocalNavBar = compositionLocalOf { 0.dp }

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
