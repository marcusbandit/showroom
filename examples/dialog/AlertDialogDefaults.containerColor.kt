// AlertDialogDefaults.containerColor, from the Dialog page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dialog.alertdialogdefaultscontainercolor

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun AlertDialogDefaultsContainerColorExample() {
    Flow {
        Opener(Sample.asks[3].confirm, R.drawable.sym_location_on) { close ->
            val c = MaterialTheme.colorScheme
            AlertDialog(
                onDismissRequest = close,
                confirmButton = { Button(close, shapes = ButtonDefaults.shapes(), colors = ButtonDefaults.buttonColors(c.tertiary, c.onTertiary)) { Text(Sample.asks[3].confirm) } },
                dismissButton = { TextButton(close, shapes = ButtonDefaults.shapes(), colors = ButtonDefaults.textButtonColors(contentColor = c.onTertiaryContainer)) { Text(Sample.asks[3].dismiss) } },
                icon = { Sym(R.drawable.sym_location_on_fill, Modifier.size(40.dp)) },
                title = { Text(Sample.asks[3].title, textAlign = TextAlign.Center) },
                text = { Text(Sample.asks[3].text, textAlign = TextAlign.Center) },
                shape = RoundedCornerShape(topStart = 72.dp, topEnd = 24.dp, bottomEnd = 72.dp, bottomStart = 24.dp),
                containerColor = c.tertiaryContainer,
                iconContentColor = c.onTertiaryContainer,
                titleContentColor = c.onTertiaryContainer,
                textContentColor = c.onTertiaryContainer,
            )
        }
    }
}

data class Ask(val title: String, val text: String, val confirm: String, val dismiss: String)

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
private fun Opener(label: String, icon: Int, dialog: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    FilledTonalButton({ open = true }, shapes = ButtonDefaults.shapes()) {
        Sym(icon, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(label)
    }
    if (open) dialog { open = false }
}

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
