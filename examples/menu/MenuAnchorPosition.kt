// MenuAnchorPosition, from the Menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.menu.menuanchorposition

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun MenuAnchorPositionExample() {
    Flow {
        listOf(
            "Above" to MenuAnchorPosition.Above, "Below" to MenuAnchorPosition.Below,
            "Start" to MenuAnchorPosition.Start, "End" to MenuAnchorPosition.End,
        ).forEach { (name, position) ->
            var at by remember { mutableIntStateOf(0) }
            Opener(name) { open, close ->
                DropdownMenuPopup(open, close, popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(position)) {
                    PickGroup(Sample.actions.take(3), at, vibrant = false) { at = it; close() }
                }
            }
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
private fun Opener(label: String, menu: @Composable (open: Boolean, close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilledTonalButton({ open = true }, shapes = ButtonDefaults.shapes()) {
            Text(label)
            Spacer(Modifier.width(8.dp))
            val turn by animateFloatAsState(if (open) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "turn")
            Sym(R.drawable.sym_keyboard_arrow_down, Modifier.size(20.dp).graphicsLayer { rotationZ = turn })
        }
        menu(open) { open = false }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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
