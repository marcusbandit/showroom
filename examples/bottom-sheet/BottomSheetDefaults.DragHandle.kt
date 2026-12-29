// BottomSheetDefaults.DragHandle, from the Bottom sheet page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.bottomsheet.bottomsheetdefaultsdraghandle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun BottomSheetDefaultsDragHandleExample() {
    Handles()
}

@Composable
private fun Handles() {
    var style by remember { mutableIntStateOf(0) }
    val names = listOf("Bar", "Wide", "Photo", "None")
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Choices(names, style, Modifier.padding(8.dp, 16.dp)) { style = it }
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            val state = rememberBottomSheetState(SheetValue.PartiallyExpanded, setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded))
            BottomSheetScaffold(
                scaffoldState = rememberBottomSheetScaffoldState(state),
                sheetPeekHeight = 148.dp + LocalNavBar.current,
                sheetContainerColor = c.surfaceContainerHigh,
                sheetDragHandle = when (style) {
                    0 -> ({ BottomSheetDefaults.DragHandle() })
                    1 -> ({ BottomSheetDefaults.DragHandle(width = 96.dp, height = 8.dp, color = c.primary) })
                    2 -> ({ Box(Modifier.padding(vertical = 12.dp)) { Avatar(12, 48.dp, MaterialShapes.Cookie9Sided.toShape()) } })
                    else -> null
                },
                sheetContent = {
                    Column(Modifier.padding(top = if (style == 3) 16.dp else 0.dp, bottom = 8.dp + LocalNavBar.current)) {
                        repeat(3) { i ->
                            ListItem(colors = ListItemDefaults.colors(containerColor = Color.Transparent), leadingContent = { Avatar(i + 12) }) { Text(name(i + 12)) }
                        }
                    }
                },
            ) { PersonPhoto(12, Modifier.fillMaxSize(), zoom = 0.1f) }
        }
    }
}

@Composable
private fun Choices(names: List<String>, picked: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) = Row(
    modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
) {
    names.forEachIndexed { i, label ->
        ToggleButton(
            checked = picked == i,
            onCheckedChange = { onPick(i) },
            modifier = Modifier.weight(1f),
            shapes = when (i) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            },
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) { Text(label, maxLines = 1, softWrap = false) }
    }
}

@Composable
private fun Avatar(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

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

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

data class Person(val name: String, val note: String)

val LocalNavBar = compositionLocalOf { 0.dp }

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
