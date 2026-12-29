// ripple(color), from the Ripple page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.ripple.ripplecolor

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RippleColorExample() {
    val c = MaterialTheme.colorScheme
    Flow {
        listOf(c.primary, c.tertiary, c.error, c.secondary).forEach { color ->
            Pool(RoundedCornerShape(28.dp), c.surfaceContainerHighest, ripple(color = color))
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
