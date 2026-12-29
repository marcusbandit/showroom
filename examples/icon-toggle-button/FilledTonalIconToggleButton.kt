// FilledTonalIconToggleButton, from the Icon toggle button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.icontogglebutton.filledtonalicontogglebutton

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

@Composable
fun FilledTonalIconToggleButtonExample() {
    ToggleTrio { on, change, shapes, enabled, mark ->
        FilledTonalIconToggleButton(on, change, shapes, enabled = enabled) { Sym(if (on) mark.fill else mark.icon, description = mark.label) }
    }
}

@Composable
private fun ToggleTrio(toggle: @Composable (Boolean, (Boolean) -> Unit, IconToggleButtonShapes, Boolean, Act) -> Unit) = Flow {
    repeat(4) { i ->
        var on by remember { mutableStateOf(i % 2 == 0) }
        toggle(on, { on = it }, if (i == 1 || i == 2) squareToggleShapes() else IconButtonDefaults.toggleableShapes(), i < 3, Marks[i])
    }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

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
private fun squareToggleShapes() = with(IconButtonDefaults) {
    toggleableShapes(smallSquareShape, smallPressedShape, smallSelectedSquareShape)
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Marks = listOf(
    Act("Favorite", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
    Act("Bookmark", R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Act("Star", R.drawable.sym_star, R.drawable.sym_star_fill),
    Act("Notifications", R.drawable.sym_notifications, R.drawable.sym_notifications_fill),
    Act("Light", R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill),
)
