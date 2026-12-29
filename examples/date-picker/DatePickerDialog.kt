// DatePickerDialog, from the Date picker page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.datepicker.datepickerdialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.marcusrosado.showroom.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DatePickerDialogExample() {
    var date by remember { mutableStateOf(LocalDate.now()) }
    var open by remember { mutableStateOf(false) }
    OpenButton(MediumDate.format(date), R.drawable.sym_event) { open = true }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDate = date)
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { Ok(state.selectedDateMillis != null) { state.getSelectedDate()?.let { date = it }; open = false } },
            dismissButton = { Cancel { open = false } },
        ) { DatePicker(state, Modifier.verticalScroll(rememberScrollState())) }
    }
}

@Composable
private fun OpenButton(text: String, icon: Int, onClick: () -> Unit) {
    val height = ButtonDefaults.MediumContainerHeight
    FilledTonalButton(
        onClick, ButtonDefaults.shapesFor(height), Modifier.heightIn(min = height),
        contentPadding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true),
    ) {
        Sym(icon, Modifier.size(ButtonDefaults.iconSizeFor(height)))
        Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
        Text(text, style = ButtonDefaults.textStyleFor(height))
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Ok(enabled: Boolean = true, onClick: () -> Unit) =
    TextButton(onClick, shapes = ButtonDefaults.shapes(), enabled = enabled) { Text("OK") }

@Composable
private fun Cancel(onClick: () -> Unit) = TextButton(onClick, shapes = ButtonDefaults.shapes()) { Text(Sample.asks[0].dismiss) }

data class Ask(val title: String, val text: String, val confirm: String, val dismiss: String)

private val MediumDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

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
