// VerticalFloatingToolbar, from the Floating toolbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.floatingtoolbar.verticalfloatingtoolbar

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun VerticalFloatingToolbarExample() {
    Row(
        Modifier.height(272.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var plain by remember { mutableStateOf(true) }
        VerticalFloatingToolbar(
            expanded = plain,
            leadingContent = { BarMark(0, false) },
            trailingContent = { BarMark(1, false); BarMark(2, false) },
            expandedShadowElevation = 3.dp,
            collapsedShadowElevation = 3.dp,
        ) { Unfolder(plain, Modifier.height(64.dp)) { plain = !plain } }
        listOf(false, true).forEach { vibrant ->
            var open by remember { mutableStateOf(true) }
            VerticalFloatingToolbar(
                expanded = open,
                floatingActionButton = { BarFab(vibrant, if (open) R.drawable.sym_close else R.drawable.sym_edit, if (open) "Collapse" else "Expand") { open = !open } },
                colors = barColors(vibrant),
                floatingActionButtonPosition = if (vibrant) FloatingToolbarVerticalFabPosition.Top else FloatingToolbarVerticalFabPosition.Bottom,
            ) { BarMarks(vibrant) }
        }
    }
}

@Composable
private fun BarMark(i: Int, vibrant: Boolean) {
    var on by remember { mutableStateOf(false) }
    BarToggle(Marks[i], on, vibrant) { on = it }
}

@Composable
private fun BarToggle(act: Act, on: Boolean, vibrant: Boolean, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    FilledIconToggleButton(
        checked = on,
        onCheckedChange = onChange,
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = LocalContentColor.current,
            checkedContainerColor = if (vibrant) c.surfaceContainer else c.secondaryContainer,
            checkedContentColor = if (vibrant) c.onSurface else c.onSecondaryContainer,
        ),
    ) { Sym(if (on) act.fill else act.icon, description = act.label) }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Unfolder(open: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val turn = animateFloatAsState(if (open) 45f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    FilledIconButton(onClick, IconButtonDefaults.shapes(), modifier) {
        Sym(R.drawable.sym_add, Modifier.graphicsLayer { rotationZ = turn.value }, if (open) "Collapse" else "Expand")
    }
}

@Composable
private fun BarFab(vibrant: Boolean, icon: Int, description: String, onClick: () -> Unit) {
    if (vibrant) FloatingToolbarDefaults.VibrantFloatingActionButton(onClick) { Sym(icon, description = description) }
    else FloatingToolbarDefaults.StandardFloatingActionButton(onClick) { Sym(icon, description = description) }
}

@Composable
private fun barColors(vibrant: Boolean) =
    if (vibrant) FloatingToolbarDefaults.vibrantFloatingToolbarColors() else FloatingToolbarDefaults.standardFloatingToolbarColors()

@Composable
private fun BarMarks(vibrant: Boolean, count: Int = 3) {
    var on by remember { mutableIntStateOf(1) }
    repeat(count) { i -> BarToggle(Marks[i], on shr i and 1 == 1, vibrant) { on = on xor (1 shl i) } }
}

private val Marks = listOf(
    Act("Favorite", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
    Act("Bookmark", R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Act("Star", R.drawable.sym_star, R.drawable.sym_star_fill),
    Act("Notifications", R.drawable.sym_notifications, R.drawable.sym_notifications_fill),
    Act("Light", R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill),
)
