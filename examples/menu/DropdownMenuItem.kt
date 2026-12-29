// DropdownMenuItem, from the Menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.menu.dropdownmenuitem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun DropdownMenuItemExample() {
    EveryItem()
}

@Composable
private fun EveryItem() {
    var who by remember { mutableIntStateOf(0) }
    var mute by remember { mutableStateOf(true) }
    var far by remember { mutableStateOf(false) }
    Opener(Sample.people[who].name) { open, close ->
        DropdownMenuPopup(open, close) {
            DropdownMenuGroup(MenuDefaults.groupShape(0, 2)) {
                MenuDefaults.DropdownMenuGroupLabel { Text("People") }
                HorizontalDivider(Modifier.padding(MenuDefaults.HorizontalDividerPadding))
                repeat(3) { i ->
                    DropdownMenuItem(
                        onClick = { who = i; close() },
                        text = { Text(Sample.people[i].name) },
                        shape = MenuDefaults.itemShape(i, 3).shape,
                        leadingIcon = { Face(i, 32.dp) },
                        supportingText = { Text(Sample.people[i].note) },
                        trailingContent = if (i == who) { { Sym(R.drawable.sym_star_fill, Modifier.size(MenuDefaults.TrailingIconSize)) } } else null,
                    )
                }
            }
            Spacer(Modifier.height(MenuDefaults.GroupSpacing))
            DropdownMenuGroup(MenuDefaults.groupShape(1, 2)) {
                CheckableDropdownMenuItem(
                    checked = mute,
                    onCheckedChange = { mute = it },
                    text = { Text("Mute") },
                    shapes = MenuDefaults.itemShape(0, 3),
                    leadingIcon = { MenuIcon(R.drawable.sym_notifications) },
                    checkedLeadingIcon = { MenuIcon(R.drawable.sym_notifications_off_fill) },
                )
                SelectableDropdownMenuItem(
                    selected = far,
                    onClick = { far = !far },
                    text = { Text("Nearby") },
                    shapes = MenuDefaults.itemShape(1, 3),
                    leadingIcon = { MenuIcon(R.drawable.sym_near_me) },
                    selectedLeadingIcon = { MenuIcon(R.drawable.sym_near_me_fill) },
                )
                CheckableDropdownMenuItem(
                    checked = true, onCheckedChange = {}, enabled = false,
                    text = { Text("Report") },
                    shapes = MenuDefaults.itemShape(2, 3),
                    leadingIcon = { MenuIcon(MenuIcons[9]) },
                )
            }
        }
    }
}

data class Person(val name: String, val note: String)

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
private fun Face(index: Int, size: Dp, zoom: Float = 0.8f) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = zoom)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun MenuIcon(id: Int) = Sym(id, Modifier.size(MenuDefaults.LeadingIconSize))

private val MenuIcons = listOf(
    R.drawable.sym_mark_email_unread, R.drawable.sym_notifications_off, R.drawable.sym_drive_file_move, R.drawable.sym_edit,
    R.drawable.sym_content_copy, R.drawable.sym_file_export, R.drawable.sym_sort, R.drawable.sym_select_all,
    R.drawable.sym_settings, R.drawable.sym_report,
)

object Sample {
    val people: List<Person> = listOf(
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )
}
