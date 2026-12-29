// IconButtonDefaults.shapes, from the Icon button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.iconbutton.iconbuttondefaultsshapes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun IconButtonDefaultsShapesExample() {
    val round = CornerSize(50)
    val tight = CornerSize(8.dp)
    val leaf = RoundedCornerShape(round, tight, round, tight)
    val otherLeaf = RoundedCornerShape(tight, round, tight, round)
    val drop = RoundedCornerShape(round, round, tight, round)
    val otherDrop = RoundedCornerShape(tight, round, round, round)
    val size = Modifier.size(80.dp)
    Flow {
        FilledIconButton({}, IconButtonDefaults.shapes(leaf, otherLeaf), size) { Sym(R.drawable.sym_potted_plant, Modifier.size(32.dp), "Plant") }
        FilledTonalIconButton({}, IconButtonDefaults.shapes(drop, otherDrop), size) { Sym(R.drawable.sym_location_on, Modifier.size(32.dp), "Place") }
        OutlinedIconButton({}, IconButtonDefaults.shapes(RoundedCornerShape(12.dp), CircleShape), size) { Sym(R.drawable.sym_mic, Modifier.size(32.dp), "Voice") }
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
