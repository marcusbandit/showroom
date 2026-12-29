// SwitchDefaults.colors, from the Switch page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.switch.switchdefaultscolors

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SwitchDefaultsColorsExample() {
    val c = MaterialTheme.colorScheme
    Flow(gap = 24.dp) {
        listOf(
            Triple(c.tertiary, c.onTertiary, c.tertiary),
            Triple(c.error, c.onError, c.error),
            Triple(c.primaryContainer, c.onPrimaryContainer, c.primaryContainer),
        ).forEach { (track, thumb, icon) ->
            var on by remember { mutableStateOf(true) }
            Switch(
                on, { on = it },
                thumbContent = { ThumbIcon(on) },
                colors = SwitchDefaults.colors(checkedTrackColor = track, checkedThumbColor = thumb, checkedIconColor = icon),
            )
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
private fun ThumbIcon(on: Boolean) =
    Sym(if (on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize))

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
