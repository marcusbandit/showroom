// OutlinedIconButton, from the Icon button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.iconbutton.outlinediconbutton

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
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
fun OutlinedIconButtonExample() {
    Flow {
        OutlinedIconButton({}, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_share, description = "Share") }
        OutlinedIconButton(
            {}, squareShapes(),
            colors = IconButtonDefaults.outlinedIconButtonVibrantColors(), border = IconButtonDefaults.outlinedIconButtonVibrantBorder(true),
        ) { Sym(R.drawable.sym_share, description = "Share") }
        OutlinedIconButton({}, IconButtonDefaults.shapes(), enabled = false) { Sym(R.drawable.sym_share, description = "Share") }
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

@Composable
private fun squareShapes() = IconButtonDefaults.shapes(IconButtonDefaults.smallSquareShape, IconButtonDefaults.smallPressedShape)
