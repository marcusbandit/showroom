// toShape, from the Ripple page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.ripple.toshape

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ToShapeExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 16.dp) {
        listOf(
            MaterialShapes.Cookie9Sided to c.primary, MaterialShapes.Clover4Leaf to c.tertiaryContainer,
            MaterialShapes.Sunny to c.secondary, MaterialShapes.Heart to c.error,
        ).forEach { (shape, color) ->
            Box(Modifier.size(128.dp).clip(shape.toShape()).background(color).clickable(null, ripple(color = contentColorFor(color))) {})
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
