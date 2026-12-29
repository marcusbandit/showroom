// ElevatedAssistChip, from the Chip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.chip.elevatedassistchip

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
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
fun ElevatedAssistChipExample() {
    Flow(gap = 8.dp) {
        repeat(3) { i ->
            var done by remember { mutableStateOf(false) }
            ElevatedAssistChip({ done = !done }, { Text(Sample.actions[i + 3]) }, leadingIcon = {
                Sym(if (done) R.drawable.sym_check else ActionIcons[i + 3], Modifier.size(AssistChipDefaults.IconSize))
            })
        }
        ElevatedAssistChip({}, { Text("Share") }, enabled = false)
    }
}

@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val ActionIcons = listOf(
    R.drawable.sym_save, R.drawable.sym_share, R.drawable.sym_send, R.drawable.sym_reply, R.drawable.sym_archive, R.drawable.sym_download,
)

object Sample {
    val actions: List<String> = listOf(
        "Save",
        "Share",
        "Send",
        "Reply",
        "Archive",
        "Download",
        "Edit",
        "Copy",
        "Print",
        "Schedule",
        "Pin",
        "Add note"
    )
}
