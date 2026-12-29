// extraLargeContainerSize, from the Icon button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.iconbutton.extralargecontainersize

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.material3.IconButtonDefaults.IconButtonWidthOption
import androidx.compose.runtime.Composable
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
fun ExtraLargeContainerSizeExample() {
    SizeStage(IconSizes[4])
}

@Composable
private fun SizeStage(size: IconSize) = Stack {
    Flow {
        Widths.forEach { width ->
            FilledIconButton(
                {}, IconButtonDefaults.shapes(size.round, size.pressed),
                Modifier.minimumInteractiveComponentSize().size(size.box(width)),
            ) { Sym(R.drawable.sym_edit, Modifier.size(size.icon), "Edit") }
        }
    }
    Flow {
        Widths.forEach { width ->
            FilledTonalIconButton(
                {}, IconButtonDefaults.shapes(size.square, size.pressed),
                Modifier.minimumInteractiveComponentSize().size(size.box(width)),
            ) { Sym(R.drawable.sym_photo_camera, Modifier.size(size.icon), "Camera") }
        }
    }
}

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
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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

private val Widths = listOf(IconButtonWidthOption.Narrow, IconButtonWidthOption.Uniform, IconButtonWidthOption.Wide)
