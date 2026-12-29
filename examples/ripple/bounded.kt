// bounded, from the Ripple page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.ripple.bounded

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun BoundedExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 32.dp) {
        Pool(CircleShape, Color.Transparent, ripple(bounded = false), false) { Sym(R.drawable.sym_favorite, Modifier.size(40.dp), "Favorite", c.primary) }
        Pool(CircleShape, Color.Transparent, ripple(bounded = false, radius = 36.dp), false) { Sym(R.drawable.sym_star, Modifier.size(40.dp), "Star", c.tertiary) }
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
private fun Pool(
    shape: Shape, color: Color, indication: IndicationNodeFactory, clip: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        Modifier.size(136.dp, 112.dp).then(if (clip) Modifier.clip(shape) else Modifier).background(color, shape)
            .clickable(null, indication) {},
        Alignment.Center, content = content,
    )
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
