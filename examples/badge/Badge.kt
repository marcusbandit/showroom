// Badge, from the Badge page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.badge.badge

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay

@Composable
fun BadgeExample() {
    Flow(gap = 24.dp) {
        listOf(null, 3, 24, 1000).forEachIndexed { i, count ->
            var shown by remember { mutableStateOf(true) }
            // A tap pops the badge out, and it comes back by itself.
            LaunchedEffect(shown) { if (!shown) { delay(600); shown = true } }
            // Not an icon button: its shape would cut off the wide badges.
            Box(Modifier.size(56.dp).quietClick { shown = false }, contentAlignment = Alignment.Center) {
                BadgedBox({ LiveBadge(if (shown) count else 0) }) { Sym(Places[i].icon, description = Places[i].label) }
            }
        }
    }
}

@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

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

private class Place(val label: String, val icon: Int, val fill: Int)

private val Places = listOf(
    Place("Home", R.drawable.sym_home, R.drawable.sym_home_fill),
    Place("Inbox", R.drawable.sym_inbox, R.drawable.sym_inbox_fill),
    Place("Calendar", R.drawable.sym_calendar_month, R.drawable.sym_calendar_month_fill),
    Place("Music", R.drawable.sym_music_note, R.drawable.sym_music_note_fill),
)
