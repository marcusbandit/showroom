// Checkbox, from the Checkbox page of Showroom: https://github.com/marcusbandit/showroom

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.checkbox.checkbox

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

@Composable
fun CheckboxExample() {
    Stack(ColumnWidth, gap = 0.dp) {
        Sample.tasks.take(4).forEachIndexed { i, task ->
            var done by remember { mutableStateOf(i == 1) }
            Choice(task, Modifier.toggleable(done, role = Role.Checkbox) { done = it }, dim = done) { Checkbox(done, null) }
        }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun Choice(text: String, modifier: Modifier, dim: Boolean = false, control: @Composable () -> Unit) {
    val color by animateColorAsState(
        if (dim) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "text",
    )
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).then(modifier).heightIn(min = 52.dp).padding(horizontal = 12.dp),
        Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
    ) {
        control()
        Text(text, Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodyLarge)
    }
}

internal class Role(val name: String, val color: Color, val on: Color, val onName: String)

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

object Sample {
    val tasks: List<String> = listOf(
        "Buy groceries",
        "Pay rent",
        "Call the dentist",
        "Send invoice",
        "Pick up laundry",
        "Book flight",
        "Renew passport",
        "Pay electric bill",
        "Reply to email",
        "Schedule car service"
    )
}
