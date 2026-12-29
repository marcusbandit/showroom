// connectedLeadingButtonShape, from the Connected group page of Showroom: https://github.com/marcusbandit/showroom
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.connectedgroup.connectedleadingbuttonshape

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.max

@Composable
fun ConnectedLeadingButtonShapeExample() {
    var picked by remember { mutableIntStateOf(0) }
    ConnectedRow {
        Marks.take(2).forEachIndexed { i, mark ->
            val checked = picked == i
            ToggleButton(
                checked = checked,
                onCheckedChange = { picked = i },
                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                icon = { Sym(if (checked) mark.fill else mark.icon) },
                shapes = connectedShapes(i, 2),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { Text(mark.label, maxLines = 1) }
        }
    }
}

@Composable
private fun ConnectedRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.widthIn(max = 480.dp).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    content = content,
)

private class Act(val label: String, val icon: Int, val fill: Int = icon)

internal class Role(val name: String, val color: Color, val on: Color, val onName: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun connectedShapes(i: Int, count: Int): ToggleButtonShapes = when (i) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

private val Marks = listOf(
    Act("Favorite", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
    Act("Bookmark", R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Act("Star", R.drawable.sym_star, R.drawable.sym_star_fill),
    Act("Notifications", R.drawable.sym_notifications, R.drawable.sym_notifications_fill),
    Act("Light", R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill),
)
