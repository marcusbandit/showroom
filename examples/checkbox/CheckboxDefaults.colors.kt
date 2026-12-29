// CheckboxDefaults.colors, from the Checkbox page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.checkbox.checkboxdefaultscolors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CheckboxDefaultsColorsExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 20.dp) {
        listOf(c.error to c.onError, c.tertiary to c.onTertiary, c.secondary to c.onSecondary).forEach { (box, mark) ->
            val colors = CheckboxDefaults.colors(checkedColor = box, uncheckedColor = box, checkmarkColor = mark)
            Row {
                repeat(2) { i ->
                    var on by remember { mutableStateOf(i == 0) }
                    Checkbox(on, { on = it }, colors = colors)
                }
            }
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
