// MenuDefaults.itemVibrantColors, from the Menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.menu.menudefaultsitemvibrantcolors

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun MenuDefaultsItemVibrantColorsExample() {
    var last by remember { mutableIntStateOf(4) }
    Opener(Sample.menu[last]) { open, close -> ActionGroups(open, close, vibrant = true) { last = it } }
}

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
private fun ActionGroups(open: Boolean, close: () -> Unit, vibrant: Boolean, onPick: (Int) -> Unit) {
    val groups = listOf(listOf(0, 1), listOf(3, 4, 5), listOf(7, 8))
    DropdownMenuPopup(open, close) {
        groups.forEachIndexed { g, items ->
            DropdownMenuGroup(
                MenuDefaults.groupShape(g, groups.size),
                containerColor = if (vibrant) MenuDefaults.groupVibrantContainerColor else MenuDefaults.groupStandardContainerColor,
            ) {
                items.forEachIndexed { i, m ->
                    DropdownMenuItem(
                        onClick = { onPick(m); close() },
                        text = { Text(Sample.menu[m]) },
                        shape = MenuDefaults.itemShape(i, items.size).shape,
                        leadingIcon = { MenuIcon(MenuIcons[m]) },
                        trailingContent = Shortcuts[m]?.let { { MenuDefaults.DropdownMenuItemTrailingLabel { Text(it) } } },
                        colors = if (vibrant) MenuDefaults.itemVibrantColors() else MenuDefaults.itemColors(),
                    )
                }
            }
            if (g < groups.lastIndex) Spacer(Modifier.height(MenuDefaults.GroupSpacing))
        }
    }
}

@Composable
private fun MenuIcon(id: Int) = Sym(id, Modifier.size(MenuDefaults.LeadingIconSize))

private val MenuIcons = listOf(
    R.drawable.sym_mark_email_unread, R.drawable.sym_notifications_off, R.drawable.sym_drive_file_move, R.drawable.sym_edit,
    R.drawable.sym_content_copy, R.drawable.sym_file_export, R.drawable.sym_sort, R.drawable.sym_select_all,
    R.drawable.sym_settings, R.drawable.sym_report,
)

private val Shortcuts = mapOf(0 to "Ctrl U", 3 to "F2", 4 to "Ctrl D", 5 to "Ctrl E", 7 to "Ctrl A", 8 to "Ctrl ,")

object Sample {
    val menu: List<String> = listOf(
        "Mark unread",
        "Mute",
        "Move to",
        "Rename",
        "Duplicate",
        "Export",
        "Sort by",
        "Select all",
        "Settings",
        "Report"
    )
}
