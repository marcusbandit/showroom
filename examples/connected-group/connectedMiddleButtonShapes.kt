// connectedMiddleButtonShapes, from the Connected group page of Showroom: https://github.com/marcusbandit/showroom

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.connectedgroup.connectedmiddlebuttonshapes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun ConnectedMiddleButtonShapesExample() {
    var picked by remember { mutableIntStateOf(0) }
    ConnectedRow {
        repeat(3) { i ->
            ToggleButton(
                checked = picked == i,
                onCheckedChange = { picked = i },
                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                shapes = connectedShapes(i, 3),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { Text(Sample.tabs[i], maxLines = 1) }
        }
    }
}

@Composable
private fun ConnectedRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.widthIn(max = 480.dp).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    content = content,
)

internal class Role(val name: String, val color: Color, val on: Color, val onName: String)

@Composable
private fun connectedShapes(i: Int, count: Int): ToggleButtonShapes = when (i) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

object Sample {
    val tabs: List<String> = listOf(
        "Home",
        "Inbox",
        "Calendar",
        "Music",
        "Saved",
        "Notes"
    )
}
