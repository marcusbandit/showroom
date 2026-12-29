// MenuAnchorPosition.End, from the Menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.menu.menuanchorpositionend

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun MenuAnchorPositionEndExample() {
    Cascade()
}

@Composable
private fun Cascade() {
    var tab by remember { mutableIntStateOf(1) }
    Opener(Sample.tabs[tab]) { open, close ->
        var inner by remember { mutableStateOf(false) }
        val closeAll = { inner = false; close() }
        DropdownMenuPopup(open, closeAll) {
            DropdownMenuGroup(MenuDefaults.groupShapes()) {
                listOf(3, 2, 4).forEachIndexed { i, m ->
                    val leads = m == 2
                    Box {
                        DropdownMenuItem(
                            onClick = { if (leads) inner = true else closeAll() },
                            text = { Text(Sample.menu[m]) },
                            shape = MenuDefaults.itemShape(i, 3).shape,
                            leadingIcon = { MenuIcon(MenuIcons[m]) },
                            trailingContent = if (leads) { { Sym(R.drawable.sym_arrow_right, Modifier.size(MenuDefaults.TrailingIconSize)) } } else null,
                        )
                        if (leads) {
                            DropdownMenuPopup(
                                inner, { inner = false },
                                popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(MenuAnchorPosition.End),
                            ) { PickGroup(Sample.tabs.take(4), tab, vibrant = false) { tab = it; closeAll() } }
                        }
                    }
                }
            }
        }
    }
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
private fun MenuIcon(id: Int) = Sym(id, Modifier.size(MenuDefaults.LeadingIconSize))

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

private val MenuIcons = listOf(
    R.drawable.sym_mark_email_unread, R.drawable.sym_notifications_off, R.drawable.sym_drive_file_move, R.drawable.sym_edit,
    R.drawable.sym_content_copy, R.drawable.sym_file_export, R.drawable.sym_sort, R.drawable.sym_select_all,
    R.drawable.sym_settings, R.drawable.sym_report,
)

object Sample {
    val tabs: List<String> = listOf(
        "Home",
        "Inbox",
        "Calendar",
        "Music",
        "Saved",
        "Notes"
    )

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
