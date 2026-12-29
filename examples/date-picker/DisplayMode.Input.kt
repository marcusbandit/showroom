// DisplayMode.Input, from the Date picker page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.datepicker.displaymodeinput

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun DisplayModeInputExample() {
    val state = rememberDatePickerState(initialSelectedDate = LocalDate.now(), yearRange = Years, initialDisplayMode = DisplayMode.Input)
    Fit(360.dp) { DatePicker(state, Modifier.widthIn(max = 480.dp), colors = dateColors(), focusRequester = null) }
}

@Composable
private fun Fit(width: Dp, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Shrink((maxWidth / width).coerceAtMost(1f), content)
    }
}

@Composable
private fun Shrink(scale: Float, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density * scale, d.fontScale), content = content)
}

@Composable
private fun dateColors(ground: Color = MaterialTheme.colorScheme.surfaceContainerHigh) = DatePickerDefaults.colors(containerColor = ground)

private val Years = LocalDate.now().year.let { it - 8..it + 9 }
