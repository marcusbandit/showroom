// CheckableDropdownMenuItem, from the Menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.menu.checkabledropdownmenuitem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
fun CheckableDropdownMenuItemExample() {
    val on = remember { mutableStateListOf(true, false, true, false, false) }
    val names = Sample.filters.take(on.size)
    Opener(names.filterIndexed { i, _ -> on[i] }.take(2).joinToString().ifEmpty { "Filter" }) { open, close ->
        DropdownMenuPopup(open, close) {
            DropdownMenuGroup(MenuDefaults.groupShapes()) {
                names.forEachIndexed { i, name ->
                    CheckableDropdownMenuItem(
                        checked = on[i],
                        onCheckedChange = { on[i] = it },
                        text = { Text(name) },
                        shapes = MenuDefaults.itemShape(i, names.size),
                        leadingIcon = { MenuIcon((FilterIcons + R.drawable.sym_photo_camera)[i]) },
                        checkedLeadingIcon = { MenuIcon(R.drawable.sym_check) },
                    )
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

private val FilterIcons = listOf(R.drawable.sym_mail, R.drawable.sym_star, R.drawable.sym_today, R.drawable.sym_date_range)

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
}
