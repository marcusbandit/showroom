// TriStateCheckbox, from the Checkbox page of Showroom: https://github.com/marcusbandit/showroom

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.checkbox.tristatecheckbox

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

@Composable
fun TriStateCheckboxExample() {
    val picked = remember { mutableStateListOf(true, false, true, false) }
    val all = when {
        picked.all { it } -> ToggleableState.On
        picked.none { it } -> ToggleableState.Off
        else -> ToggleableState.Indeterminate
    }
    val flip = { val to = all != ToggleableState.On; picked.indices.forEach { picked[it] = to } }
    Stack(ColumnWidth, gap = 0.dp) {
        Choice("Select all", Modifier.triStateToggleable(all, role = Role.Checkbox) { flip() }) {
            TriStateCheckbox(all, null)
        }
        picked.forEachIndexed { i, on ->
            Box(Modifier.padding(start = 32.dp)) {
                Choice(Sample.interests[i], Modifier.toggleable(on, role = Role.Checkbox) { picked[i] = it }) { Checkbox(on, null) }
            }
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
    val interests: List<String> = listOf(
        "Music",
        "Sports",
        "Travel",
        "News",
        "Food",
        "Science",
        "Film",
        "Books"
    )
}
