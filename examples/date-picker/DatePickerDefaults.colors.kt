// DatePickerDefaults.colors, from the Date picker page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.datepicker.datepickerdefaultscolors

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun DatePickerDefaultsColorsExample() {
    val c = MaterialTheme.colorScheme
    val state = rememberDatePickerState(initialSelectedDate = day(14), yearRange = Years)
    Fit(360.dp) {
        DatePicker(
            state, Modifier.fillMaxWidth(), title = null, focusRequester = null,
            colors = DatePickerDefaults.colors(
                containerColor = c.tertiaryContainer,
                headlineContentColor = c.onTertiaryContainer,
                weekdayContentColor = c.onTertiaryContainer,
                subheadContentColor = c.onTertiaryContainer,
                navigationContentColor = c.onTertiaryContainer,
                yearContentColor = c.onTertiaryContainer,
                currentYearContentColor = c.onTertiaryContainer,
                selectedYearContainerColor = c.tertiary,
                selectedYearContentColor = c.onTertiary,
                dayContentColor = c.onTertiaryContainer,
                selectedDayContainerColor = c.tertiary,
                selectedDayContentColor = c.onTertiary,
                todayContentColor = c.onTertiaryContainer,
                todayDateBorderColor = c.tertiary,
                dividerColor = c.tertiary,
            ),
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

private val Years = LocalDate.now().year.let { it - 8..it + 9 }
