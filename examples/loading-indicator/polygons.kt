// polygons, from the Loading indicator page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.loadingindicator.polygons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PolygonsExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 24.dp) {
        LoadingIndicator(Modifier.size(96.dp), c.tertiary, Garden)
        LoadingIndicator(Modifier.size(96.dp), c.error, Sweets)
        ContainedLoadingIndicator(Modifier.size(96.dp), c.secondaryContainer, c.onSecondaryContainer, polygons = Pixels)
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

private val Garden by lazy {
    listOf(MaterialShapes.Flower, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Clover8Leaf, MaterialShapes.Puffy)
}

private val Sweets by lazy {
    listOf(MaterialShapes.Heart, MaterialShapes.Cookie7Sided, MaterialShapes.Bun, MaterialShapes.Cookie12Sided, MaterialShapes.Gem)
}

private val Pixels by lazy {
    listOf(MaterialShapes.PixelCircle, MaterialShapes.PixelTriangle, MaterialShapes.Diamond, MaterialShapes.Square)
}
