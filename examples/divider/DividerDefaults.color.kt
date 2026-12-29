// DividerDefaults.color, from the Divider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.divider.dividerdefaultscolor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DividerDefaultsColorExample() {
    val c = MaterialTheme.colorScheme
    Row(Modifier.height(96.dp), Arrangement.spacedBy(24.dp)) {
        listOf(DividerDefaults.color, c.outline, c.primary, c.tertiary, c.error).forEachIndexed { i, color ->
            VerticalDivider(thickness = (i * 2).coerceAtLeast(1).dp, color = color)
        }
    }
}
