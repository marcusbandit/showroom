// RoundedPolygon.toShape, from the Shape masks page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapemasks.roundedpolygontoshape

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun RoundedPolygonToShapeExample() {
    Flow(gap = 16.dp) {
        var liked by remember { mutableStateOf(false) }
        FilledIconToggleButton(liked, { liked = it }, Modifier.size(80.dp), shape = MaterialShapes.Cookie9Sided.toShape()) {
            Sym(if (liked) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, Modifier.size(32.dp), "Favorite")
        }
        FilledTonalIconButton({}, Modifier.size(80.dp), shape = MaterialShapes.Clover4Leaf.toShape()) {
            Sym(R.drawable.sym_edit, Modifier.size(32.dp), "Edit")
        }
        FloatingActionButton({}, Modifier.size(80.dp), shape = MaterialShapes.Sunny.toShape()) {
            Sym(R.drawable.sym_add, Modifier.size(32.dp), "Add")
        }
        Surface(
            Modifier.size(80.dp), shape = MaterialShapes.Pentagon.toShape(), color = MaterialTheme.colorScheme.tertiary,
        ) { Box(contentAlignment = Alignment.Center) { Text("5", style = MaterialTheme.typography.headlineLargeEmphasized) } }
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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
