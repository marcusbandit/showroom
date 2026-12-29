// action, from the Tooltip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tooltip.action

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun ActionExample() {
    val c = MaterialTheme.colorScheme
    Flow {
        RichHint(3, R.drawable.sym_my_location, action = true, caret = true)
        RichHint(
            4, R.drawable.sym_restart_alt, action = true, caret = true,
            colors = TooltipDefaults.richTooltipColors(
                containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer,
                titleContentColor = c.onTertiaryContainer, actionContentColor = c.tertiary,
            ),
        )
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
private fun RichHint(ask: Int, icon: Int, action: Boolean, caret: Boolean, colors: RichTooltipColors = TooltipDefaults.richTooltipColors()) {
    val state = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    val words = Sample.asks[ask]
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            RichTooltip(
                title = { Text(words.title) },
                action = if (action) {
                    { TextButton({ state.dismiss() }, ButtonDefaults.shapes()) { Text(words.confirm) } }
                } else null,
                caretShape = if (caret) TooltipDefaults.caretShape() else null,
                colors = colors,
            ) { Text(words.text) }
        },
        state = state,
        // It stays until it is answered, so the back gesture has to close it and not the page.
        focusable = true,
        hasAction = action,
    ) {
        FilledTonalIconButton({ scope.launch { state.show() } }, IconButtonDefaults.shapes()) { Sym(icon, description = words.title) }
    }
}

data class Ask(val title: String, val text: String, val confirm: String, val dismiss: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

object Sample {
    val asks: List<Ask> = listOf(
        Ask(
            "Delete message?",
            "This message will be permanently removed.",
            "Delete",
            "Cancel"
        ),
        Ask(
            "Sign out?",
            "You will need to sign in again to sync your account.",
            "Sign out",
            "Stay signed in"
        ),
        Ask(
            "Discard draft?",
            "Your unsent changes will be lost.",
            "Discard",
            "Keep editing"
        ),
        Ask(
            "Allow location access?",
            "Used to show local weather and nearby places.",
            "Allow",
            "Not now"
        ),
        Ask(
            "Reset settings?",
            "All settings will return to their default values.",
            "Reset",
            "Cancel"
        )
    )
}
