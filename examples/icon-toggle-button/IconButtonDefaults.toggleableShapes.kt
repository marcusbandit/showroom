// IconButtonDefaults.toggleableShapes, from the Icon toggle button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.icontogglebutton.iconbuttondefaultstoggleableshapes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.material3.IconButtonDefaults.IconButtonWidthOption
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun IconButtonDefaultsToggleableShapesExample() {
    Stack {
        IconSizes.forEachIndexed { i, size ->
            Flow {
                var round by remember { mutableStateOf(i % 2 == 0) }
                var square by remember { mutableStateOf(i % 2 == 1) }
                val box = Modifier.minimumInteractiveComponentSize().size(size.box(IconButtonWidthOption.Narrow))
                val mark = Marks[i]
                FilledIconToggleButton(
                    round, { round = it }, IconButtonDefaults.toggleableShapes(size.round, size.pressed, size.checkedRound), box,
                ) { Sym(if (round) mark.fill else mark.icon, Modifier.size(size.icon), mark.label) }
                FilledTonalIconToggleButton(
                    square, { square = it }, IconButtonDefaults.toggleableShapes(size.square, size.pressed, size.checkedSquare), box,
                ) { Sym(if (square) mark.fill else mark.icon, Modifier.size(size.icon), mark.label) }
            }
        }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private class IconSize(
    val box: (IconButtonWidthOption) -> DpSize,
    val icon: Dp,
    val round: Shape,
    val square: Shape,
    val pressed: Shape,
    val checkedRound: Shape,
    val checkedSquare: Shape,
)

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

private class Act(val label: String, val icon: Int, val fill: Int = icon)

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

private val IconSizes: List<IconSize>
    @Composable get() = with(IconButtonDefaults) {
        listOf(
            IconSize(
                { extraSmallContainerSize(it) }, extraSmallIconSize, extraSmallRoundShape, extraSmallSquareShape,
                extraSmallPressedShape, extraSmallSelectedRoundShape, extraSmallSelectedSquareShape,
            ),
            IconSize(
                { smallContainerSize(it) }, smallIconSize, smallRoundShape, smallSquareShape,
                smallPressedShape, smallSelectedRoundShape, smallSelectedSquareShape,
            ),
            IconSize(
                { mediumContainerSize(it) }, mediumIconSize, mediumRoundShape, mediumSquareShape,
                mediumPressedShape, mediumSelectedRoundShape, mediumSelectedSquareShape,
            ),
            IconSize(
                { largeContainerSize(it) }, largeIconSize, largeRoundShape, largeSquareShape,
                largePressedShape, largeSelectedRoundShape, largeSelectedSquareShape,
            ),
            IconSize(
                { extraLargeContainerSize(it) }, extraLargeIconSize, extraLargeRoundShape, extraLargeSquareShape,
                extraLargePressedShape, extraLargeSelectedRoundShape, extraLargeSelectedSquareShape,
            ),
        )
    }
