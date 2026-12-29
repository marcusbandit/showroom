// DisplayMode.Input, from the Date range picker page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.daterangepicker.displaymodeinput

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
    val state = rememberDateRangePickerState(day(8), day(17), initialDisplayMode = DisplayMode.Input)
    Fit(360.dp) {
        // No way over to the calendar from here: its months scroll up and down.
        DateRangePicker(
            state, Modifier.widthIn(max = 480.dp).padding(vertical = 16.dp), colors = dateColors(), showModeToggle = false, focusRequester = null,
        )
    }
}

private fun day(n: Int): LocalDate = LocalDate.now().withDayOfMonth(n)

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
