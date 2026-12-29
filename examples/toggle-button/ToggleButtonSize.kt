// ToggleButtonSize, from the Toggle button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.togglebutton.togglebuttonsize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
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
fun ToggleButtonSizeExample() {
    Stack {
        var on by remember { mutableIntStateOf(0) }
        listOf(
            ToggleButtonSize.ExtraSmall, ToggleButtonSize.Small, ToggleButtonSize.Medium,
            ToggleButtonSize.Large, ToggleButtonSize.ExtraLarge,
        ).forEachIndexed { i, size ->
            val checked = on shr i and 1 == 1
            ToggleButton(checked, { on = on xor (1 shl i) }, buttonSize = size) { Text("Pin") }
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
