// ListItemDefaults.segmentedColors, from the List page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.list.listitemdefaultssegmentedcolors

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ListItemDefaultsSegmentedColorsExample() {
    Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        val c = MaterialTheme.colorScheme
        val colors = ListItemDefaults.segmentedColors(
            selectedContainerColor = c.tertiaryContainer, selectedContentColor = c.onTertiaryContainer,
            selectedOverlineContentColor = c.onTertiaryContainer, selectedSupportingContentColor = c.onTertiaryContainer,
        )
        Sample.alarms.take(4).forEachIndexed { i, alarm ->
            var on by remember { mutableStateOf(i % 2 == 0) }
            SegmentedListItem(
                checked = on,
                onCheckedChange = { on = it },
                shapes = ListItemDefaults.segmentedShapes(i, 4),
                colors = colors,
                overlineContent = { Text(alarm.label) },
                supportingContent = { Text(alarm.days) },
                trailingContent = {
                    Switch(on, null, thumbContent = { Sym(if (on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize)) })
                },
            ) { Text(alarm.time, style = MaterialTheme.typography.headlineMedium) }
        }
    }
}

data class Alarm(val time: String, val label: String, val days: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

object Sample {
    val alarms: List<Alarm> = listOf(
        Alarm("06:30", "Gym", "Mon, Wed, Fri"),
        Alarm("07:15", "Work", "Weekdays"),
        Alarm("08:45", "Weekend", "Sat, Sun"),
        Alarm("13:00", "Lunch", "Every day"),
        Alarm("22:15", "Bedtime", "Sun to Thu")
    )
}
