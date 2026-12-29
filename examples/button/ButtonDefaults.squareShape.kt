// ButtonDefaults.squareShape, from the Button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.button.buttondefaultssquareshape

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ButtonDefaultsSquareShapeExample() {
    Flow {
        Sizes.take(3).forEach { (_, height) ->
            Button(
                onClick = {},
                shapes = ButtonDefaults.shapes(ButtonDefaults.squareShape, ButtonDefaults.pressedShape),
                modifier = Modifier.heightIn(min = height),
                contentPadding = ButtonDefaults.contentPaddingFor(height),
            ) { Text("Share", style = ButtonDefaults.textStyleFor(height)) }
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

private val Sizes: List<Pair<String, Dp>>
    @Composable get() = listOf(
        "XS" to ButtonDefaults.ExtraSmallContainerHeight,
        "S" to ButtonDefaults.MinHeight,
        "M" to ButtonDefaults.MediumContainerHeight,
        "L" to ButtonDefaults.LargeContainerHeight,
        "XL" to ButtonDefaults.ExtraLargeContainerHeight,
    )
