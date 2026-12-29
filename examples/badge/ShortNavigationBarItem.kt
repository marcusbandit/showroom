// ShortNavigationBarItem, from the Badge page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.badge.shortnavigationbaritem

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.marcusrosado.showroom.R

@Composable
fun ShortNavigationBarItemExample() {
    var here by remember { mutableIntStateOf(0) }
    val counts = remember { mutableStateListOf(0, 12, 1, 3) }
    ShortNavigationBar {
        Places.forEachIndexed { i, place ->
            ShortNavigationBarItem(
                selected = here == i,
                onClick = {
                    if (here != i) {
                        counts[here] = counts[here] + 1 + i
                        here = i
                        counts[i] = 0
                    }
                },
                icon = { BadgedBox({ LiveBadge(counts[i]) }) { Sym(if (here == i) place.fill else place.icon) } },
                label = { Text(place.label, maxLines = 1) },
            )
        }
    }
}

private class Place(val label: String, val icon: Int, val fill: Int)

@Composable
private fun LiveBadge(count: Int?, modifier: Modifier = Modifier, color: Color = BadgeDefaults.containerColor) {
    val motion = MaterialTheme.motionScheme
    // On its way out it keeps showing what it had.
    val last = remember { arrayOf(count) }
    if (count != 0) last[0] = count
    val shown = last[0]
    AnimatedVisibility(
        visible = count != 0,
        modifier = modifier,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        if (shown == null) {
            Badge(containerColor = color)
        } else {
            Badge(containerColor = color) {
                AnimatedContent(
                    shown,
                    transitionSpec = {
                        val up = if (targetState > initialState) 1 else -1
                        (slideInVertically(motion.fastSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.fastSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "count",
                ) { Text(if (it > 999) "999+" else "$it") }
            }
        }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Places = listOf(
    Place("Home", R.drawable.sym_home, R.drawable.sym_home_fill),
    Place("Inbox", R.drawable.sym_inbox, R.drawable.sym_inbox_fill),
    Place("Calendar", R.drawable.sym_calendar_month, R.drawable.sym_calendar_month_fill),
    Place("Music", R.drawable.sym_music_note, R.drawable.sym_music_note_fill),
)
