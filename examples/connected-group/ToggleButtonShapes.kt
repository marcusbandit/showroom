// ToggleButtonShapes, from the Connected group page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.connectedgroup.togglebuttonshapes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ToggleButtonShapesExample() {
    Stack {
        repeat(2) { kind ->
            var on by remember { mutableIntStateOf(2) }
            ConnectedRow {
                repeat(3) { i ->
                    val checked = on shr i and 1 == 1
                    val change: (Boolean) -> Unit = { on = on xor (1 shl i) }
                    val label: @Composable RowScope.() -> Unit = { Text(Sample.filters[i], maxLines = 1) }
                    val padding = PaddingValues(horizontal = 8.dp)
                    if (kind == 0) {
                        OutlinedToggleButton(checked, change, Modifier.weight(1f), shapes = connectedShapes(i, 3), contentPadding = padding, content = label)
                    } else {
                        ElevatedToggleButton(checked, change, Modifier.weight(1f), shapes = connectedShapes(i, 3), contentPadding = padding, content = label)
                    }
                }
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

@Composable
private fun ConnectedRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.widthIn(max = 480.dp).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    content = content,
)

@Composable
private fun connectedShapes(i: Int, count: Int): ToggleButtonShapes = when (i) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

object Sample {
    val filters: List<String> = listOf(
        "Unread",
        "Starred",
        "Today",
        "This week",
        "With photos",
        "Nearby",
        "Open now",
        "Free"
    )
}
