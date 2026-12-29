// SegmentedListItem, from the Switch page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.switch.segmentedlistitem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
fun SegmentedListItemExample() {
    val alarms = Sample.alarms
    Stack(ColumnWidth, gap = ListItemDefaults.SegmentedGap) {
        alarms.forEachIndexed { i, alarm ->
            var on by remember { mutableStateOf(i % 2 == 0) }
            SegmentedListItem(
                checked = on,
                onCheckedChange = { on = it },
                shapes = ListItemDefaults.segmentedShapes(i, alarms.size),
                supportingContent = { Text(alarm.label) },
                trailingContent = { Switch(on, null, thumbContent = if (on) { { ThumbIcon(true) } } else null) },
            ) { Text(alarm.time, style = MaterialTheme.typography.headlineSmallEmphasized) }
        }
    }
}

data class Alarm(val time: String, val label: String, val days: String)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun ThumbIcon(on: Boolean) =
    Sym(if (on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize))

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

object Sample {
    val alarms: List<Alarm> = listOf(
        Alarm("06:30", "Gym", "Mon, Wed, Fri"),
        Alarm("07:15", "Work", "Weekdays"),
        Alarm("08:45", "Weekend", "Sat, Sun"),
        Alarm("13:00", "Lunch", "Every day"),
        Alarm("22:15", "Bedtime", "Sun to Thu")
    )
}
