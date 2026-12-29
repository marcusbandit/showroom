// isError, from the Text field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.textfield.iserror

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun IsErrorExample() {
    Fields {
        val email = rememberTextFieldState("robin.example.com")
        val phone = rememberTextFieldState("555 01")
        Checked(email, "Email", "Enter a valid email address", KeyboardType.Email, outlined = false) { '@' in it }
        Checked(phone, "Phone", "Enter numbers only", KeyboardType.Text, outlined = true) { t -> t.all { it.isDigit() || it == ' ' } }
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
private fun Checked(state: TextFieldState, label: String, error: String, type: KeyboardType, outlined: Boolean, ok: (CharSequence) -> Boolean) {
    val wrong = state.text.isNotEmpty() && !ok(state.text)
    val name: @Composable TextFieldLabelScope.() -> Unit = { Text(label) }
    val line: @Composable () -> Unit = { Text(if (wrong) error else "") }
    val motion = MaterialTheme.motionScheme
    val mark: @Composable () -> Unit = {
        AnimatedContent(
            if (state.text.isEmpty()) 0 else if (wrong) 1 else 2,
            transitionSpec = { scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "mark",
        ) {
            when (it) {
                1 -> Sym(R.drawable.sym_error_fill)
                2 -> Sym(R.drawable.sym_check_circle_fill, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
    val keys = KeyboardOptions(keyboardType = type)
    if (outlined) {
        OutlinedTextField(state, Modifier.fillMaxWidth(), label = name, isError = wrong, supportingText = line, trailingIcon = mark, lineLimits = One, keyboardOptions = keys)
    } else {
        TextField(state, Modifier.fillMaxWidth(), label = name, isError = wrong, supportingText = line, trailingIcon = mark, lineLimits = One, keyboardOptions = keys)
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val One = TextFieldLineLimits.SingleLine
