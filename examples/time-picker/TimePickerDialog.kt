// TimePickerDialog, from the Time picker page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.timepicker.timepickerdialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun TimePickerDialogExample() {
    var time by remember { mutableStateOf(LocalTime.of(7, 15)) }
    var open by remember { mutableStateOf(false) }
    OpenButton(ShortTime.format(time), R.drawable.sym_alarm) { open = true }
    if (open) {
        val state = rememberTimePickerState(time.hour, time.minute)
        var mode by remember { mutableStateOf(TimePickerDisplayMode.Picker) }
        TimePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { Ok { time = LocalTime.of(state.hour, state.minute); open = false } },
            title = { TimePickerDialogDefaults.Title(mode) },
            modeToggleButton = {
                TimePickerDialogDefaults.DisplayModeToggle(
                    { mode = if (mode == TimePickerDisplayMode.Picker) TimePickerDisplayMode.Input else TimePickerDisplayMode.Picker }, mode,
                )
            },
            dismissButton = { Cancel { open = false } },
        ) { if (mode == TimePickerDisplayMode.Picker) TimePicker(state) else TimeInput(state) }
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

private val ShortTime: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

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
