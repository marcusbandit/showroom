// FilterChipDefaults.filterChipColors, from the Chip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.chip.filterchipdefaultsfilterchipcolors

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun FilterChipDefaultsFilterChipColorsExample() {
    Flow(gap = 8.dp) {
        repeat(3) { i ->
            var on by remember { mutableStateOf(i == 0) }
            FilterChip(on, { on = !on }, { Text(Sample.filters[i + 5]) })
        }
        var at by remember { mutableIntStateOf(0) }
        var open by remember { mutableStateOf(false) }
        Box {
            FilterChip(true, { open = true }, { Text(Sample.interests[at]) }, trailingIcon = {
                Sym(R.drawable.sym_arrow_drop_down, Modifier.size(FilterChipDefaults.IconSize))
            })
            PickMenu(open, { open = false }, Sample.interests.take(4), at) { at = it }
        }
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

@Composable
private fun PickMenu(open: Boolean, close: () -> Unit, names: List<String>, at: Int, vibrant: Boolean = false, onPick: (Int) -> Unit) {
    DropdownMenuPopup(open, close) { PickGroup(names, at, vibrant, Modifier, MenuDefaults.groupShapes(), onPick) }
}

@Composable
private fun PickGroup(
    names: List<String>, at: Int, vibrant: Boolean, modifier: Modifier = Modifier,
    shapes: MenuGroupShapes = MenuDefaults.groupShapes(), onPick: (Int) -> Unit,
) {
    DropdownMenuGroup(
        shapes, modifier,
        containerColor = if (vibrant) MenuDefaults.groupVibrantContainerColor else MenuDefaults.groupStandardContainerColor,
    ) {
        names.forEachIndexed { i, name ->
            SelectableDropdownMenuItem(
                selected = i == at,
                onClick = { onPick(i) },
                text = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shapes = MenuDefaults.itemShape(i, names.size),
                selectedLeadingIcon = { MenuIcon(R.drawable.sym_check) },
                colors = if (vibrant) MenuDefaults.selectableItemVibrantColors() else MenuDefaults.selectableItemColors(),
            )
        }
    }
}

@Composable
private fun MenuIcon(id: Int) = Sym(id, Modifier.size(MenuDefaults.LeadingIconSize))

object Sample {
    val filters: List<String> = listOf(
        "Unread",
        "Starred",
        "Today",
        "This week",
        "With photos",
        "Nearby",
        "Open now",
        "Free"
    )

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
