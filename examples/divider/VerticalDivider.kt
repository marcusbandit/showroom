// VerticalDivider, from the Divider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.divider.verticaldivider

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun VerticalDividerExample() {
    Row(Modifier.height(IntrinsicSize.Min).widthIn(max = 480.dp), verticalAlignment = Alignment.CenterVertically) {
        Sample.alarms.take(3).forEachIndexed { i, alarm ->
            if (i > 0) VerticalDivider(Modifier.padding(vertical = 4.dp))
            Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(alarm.time, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1)
                Text(alarm.label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
        }
    }
}

data class Alarm(val time: String, val label: String, val days: String)

object Sample {
    val alarms: List<Alarm> = listOf(
        Alarm("06:30", "Gym", "Mon, Wed, Fri"),
        Alarm("07:15", "Work", "Weekdays"),
        Alarm("08:45", "Weekend", "Sat, Sun"),
        Alarm("13:00", "Lunch", "Every day"),
        Alarm("22:15", "Bedtime", "Sun to Thu")
    )
}
