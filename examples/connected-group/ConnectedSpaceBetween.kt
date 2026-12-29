// ConnectedSpaceBetween, from the Connected group page of Showroom: https://github.com/marcusbandit/showroom
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.connectedgroup.connectedspacebetween

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.max

@Composable
fun ConnectedSpaceBetweenExample() {
    Stack { Heights.forEach { ConnectedWays(it) } }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun ConnectedWays(height: Dp, modifier: Modifier = Modifier, count: Int = Ways.size, beat: Int? = null) {
    var picked by remember { mutableIntStateOf(1) }
    val current = if (beat == null) picked else beat % count
    ConnectedRow(modifier) {
        Ways.take(count).forEachIndexed { i, way ->
            ToggleButton(
                checked = i == current,
                onCheckedChange = { picked = i },
                modifier = Modifier.weight(1f).height(height).semantics { role = Role.RadioButton },
                shapes = connectedShapes(i, count),
                contentPadding = PaddingValues(0.dp),
            ) { Sym(if (i == current) way.fill else way.icon, Modifier.size(ButtonDefaults.iconSizeFor(height)), way.label) }
        }
    }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

@Composable
private fun ConnectedRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.widthIn(max = 480.dp).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    content = content,
)

internal class Role(val name: String, val color: Color, val on: Color, val onName: String)

@Composable
private fun connectedShapes(i: Int, count: Int): ToggleButtonShapes = when (i) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Ways = listOf(
    Act("Walk", R.drawable.sym_directions_walk),
    Act("Bike", R.drawable.sym_directions_bike),
    Act("Train", R.drawable.sym_train, R.drawable.sym_train_fill),
    Act("Car", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill),
)

private val Heights: List<Dp>
    get() = listOf(
        ButtonDefaults.ExtraSmallContainerHeight, ButtonDefaults.MinHeight, ButtonDefaults.MediumContainerHeight,
        ButtonDefaults.LargeContainerHeight, ButtonDefaults.ExtraLargeContainerHeight,
    )
