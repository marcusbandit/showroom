// FloatingActionButtonDefaults.shape, from the FAB page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.fab.floatingactionbuttondefaultsshape

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun FloatingActionButtonDefaultsShapeExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 16.dp) {
        FloatingActionButton({}, shape = CircleShape) { Sym(R.drawable.sym_add, description = "Add") }
        MediumFloatingActionButton({}, shape = MaterialShapes.Cookie9Sided.toShape(), containerColor = c.tertiaryContainer) {
            Sym(R.drawable.sym_photo_camera, Modifier.size(28.dp), "Camera")
        }
        MediumFloatingActionButton({}, shape = MaterialShapes.Clover4Leaf.toShape(), containerColor = c.secondaryContainer) {
            Sym(R.drawable.sym_music_note, Modifier.size(28.dp), "Music")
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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
