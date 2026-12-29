// isError, from the Password field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.passwordfield.iserror

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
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
fun IsErrorExample() {
    val state = rememberTextFieldState(Secret.take(5))
    var shown by remember { mutableStateOf(false) }
    val short = state.text.length in 1..7
    Fields {
        SecureTextField(
            state, Modifier.fillMaxWidth(), label = { Text("Password") }, isError = short,
            trailingIcon = { Reveal(shown) { shown = it } }, textObfuscationMode = obfuscation(shown),
            supportingText = { Text(if (short) "Use at least 8 characters" else "") },
            shape = TextFieldDefaults.roundedShape, colors = TextFieldDefaults.tonalColors(),
        )
    }
}

@Composable
private fun Fields(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Stack(modifier.widthIn(max = 420.dp).fillMaxWidth(), content = content)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun Reveal(shown: Boolean, onChange: (Boolean) -> Unit) =
    IconToggleButton(shown, onChange, shapes = IconButtonDefaults.toggleableShapes(), colors = IconButtonDefaults.iconToggleButtonColors()) {
        Sym(if (shown) R.drawable.sym_visibility_off else R.drawable.sym_visibility, description = if (shown) "Hide" else "Show")
    }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private fun obfuscation(shown: Boolean) = if (shown) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped

private const val Secret = "cedarsmoke"
