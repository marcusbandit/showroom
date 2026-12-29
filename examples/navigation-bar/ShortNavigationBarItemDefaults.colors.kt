// ShortNavigationBarItemDefaults.colors, from the Navigation bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.navigationbar.shortnavigationbaritemdefaultscolors

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ShortNavigationBarItemDefaultsColorsExample() {
    var at by remember { mutableIntStateOf(1) }
    val c = MaterialTheme.colorScheme
    Column {
        Turn(at, Modifier.height(160.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(listOf("07:00", "16:24", "05:00", "00:00.0", "22:30")[it], color = c.tertiary, style = MaterialTheme.typography.displayLarge, maxLines = 1)
            }
        }
        ShortNavigationBar(containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer) {
            ClockSpots.forEachIndexed { i, spot ->
                ShortNavigationBarItem(
                    at == i, { at = i }, { SpotIcon(spot, at == i) }, null, Modifier.semantics { contentDescription = spot.label },
                    colors = ShortNavigationBarItemDefaults.colors(
                        selectedIconColor = c.onTertiary, selectedIndicatorColor = c.tertiary, unselectedIconColor = c.onTertiaryContainer,
                    ),
                )
            }
        }
    }
}

@Composable
private fun Turn(at: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        at, modifier.fillMaxSize(), label = "page",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.96f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { content(it) }
}

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

@Composable
private fun SpotIcon(spot: Spot, selected: Boolean, badge: Boolean = false) {
    var seen by remember { mutableStateOf(false) }
    if (selected && !seen) LaunchedEffect(Unit) { seen = true }
    BadgedBox({
        if (badge && spot.news != 0) AnimatedVisibility(!seen, enter = scaleIn(), exit = scaleOut()) {
            if (spot.news > 0) Badge { Text("${spot.news}") } else Badge()
        }
    }) { Sym(if (selected) spot.fill else spot.icon) }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val ClockSpots = listOf(
    Spot("Alarm", R.drawable.sym_alarm, R.drawable.sym_alarm_fill),
    Spot("Clock", R.drawable.sym_schedule, R.drawable.sym_schedule_fill),
    Spot("Timer", R.drawable.sym_hourglass_empty, R.drawable.sym_hourglass_full_fill),
    Spot("Stopwatch", R.drawable.sym_timer, R.drawable.sym_timer_fill),
    Spot("Bedtime", R.drawable.sym_bedtime, R.drawable.sym_bedtime_fill),
)
