// NavigationDrawerItemDefaults.colors, from the Navigation drawer page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.navigationdrawer.navigationdraweritemdefaultscolors

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun NavigationDrawerItemDefaultsColorsExample() {
    var at by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 320.dp), Arrangement.spacedBy(4.dp)) {
        MailSpots.take(4).forEachIndexed { i, spot ->
            val corner by animateDpAsState(if (at == i) 28.dp else 12.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
            NavigationDrawerItem(
                { Text(spot.label) }, at == i, { at = i }, icon = { SpotIcon(spot, at == i) },
                badge = if (spot.news > 0) ({ Text("${spot.news}") }) else null,
                shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = c.primary, selectedIconColor = c.onPrimary, selectedTextColor = c.onPrimary, selectedBadgeColor = c.onPrimary,
                    unselectedContainerColor = c.surfaceContainerHigh,
                ),
            )
        }
    }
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

private val MailSpots = listOf(
    Spot("Inbox", R.drawable.sym_inbox, R.drawable.sym_inbox_fill, 24),
    Spot("Starred", R.drawable.sym_star, R.drawable.sym_star_fill),
    Spot("Sent", R.drawable.sym_send, R.drawable.sym_send_fill),
    Spot("Drafts", R.drawable.sym_draft, R.drawable.sym_draft_fill, 2),
    Spot("Spam", R.drawable.sym_report, R.drawable.sym_report_fill),
    Spot("Trash", R.drawable.sym_delete, R.drawable.sym_delete_fill),
)
