// sharedElement, from the Container transform page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.containertransform.sharedelement

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SharedElementExample() {
    PlayerGrows()
}

@Composable
private fun PlayerGrows() {
    var open by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val track = Sample.tracks[0]
    val spec = BoundsTransform { _, _ -> motion.defaultSpatialSpec() }
    SharedTransitionLayout(Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        AnimatedContent(
            open,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false) { _, _ -> motion.defaultSpatialSpec() })
            },
            label = "player",
        ) { big ->
            val picture = Modifier.sharedElement(
                rememberSharedContentState("cover"), this, spec,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(24.dp)),
            ).clip(RoundedCornerShape(if (big) 28.dp else 16.dp))
            val card = Modifier.sharedBounds(
                rememberSharedContentState("card"), this, boundsTransform = spec,
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(36.dp)),
            )
            val title = Modifier.sharedBounds(rememberSharedContentState("title"), this, boundsTransform = spec)
            Surface(
                { open = !open }, card.fillMaxWidth(), shape = RoundedCornerShape(if (big) 40.dp else 28.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                if (big) {
                    Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                        PersonPhoto(12, picture.fillMaxWidth().aspectRatio(1.1f))
                        Text(track.title, title, style = MaterialTheme.typography.headlineSmallEmphasized)
                        Text(track.artist, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Row(Modifier.padding(12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        PersonPhoto(12, picture.size(56.dp))
                        Text(track.title, title, style = MaterialTheme.typography.titleMediumEmphasized)
                    }
                }
            }
        }
    }
}

data class Track(val title: String, val artist: String, val album: String, val seconds: Int)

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
