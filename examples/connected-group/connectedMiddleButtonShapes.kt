// connectedMiddleButtonShapes, from the Connected group page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.connectedgroup.connectedmiddlebuttonshapes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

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
