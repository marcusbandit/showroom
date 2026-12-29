// ModalBottomSheet, from the Bottom sheet page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.bottomsheet.modalbottomsheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

@Composable
fun ModalBottomSheetExample() {
    Flow {
        SheetOpener("Partial", R.drawable.sym_share, setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)) { close ->
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ShareSheet(close)
                Column { repeat(6) { i -> ListItem(onClick = close, leadingContent = { Avatar(i + 5) }, supportingContent = { Text(note(i + 5)) }, colors = ListItemDefaults.colors(containerColor = Color.Transparent)) { Text(name(i + 5)) } } }
            }
        }
        SheetOpener("Full", R.drawable.sym_expand_content, setOf(SheetValue.Hidden, SheetValue.Expanded)) { close ->
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                items(Sample.people.size) { i ->
                    SegmentedListItem(
                        onClick = close, shapes = ListItemDefaults.segmentedShapes(i, Sample.people.size),
                        leadingContent = { Avatar(i, 48.dp) }, supportingContent = { Text(note(i)) },
                    ) { Text(name(i)) }
                }
            }
        }
    }
}

data class Person(val name: String, val note: String)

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
private fun SheetOpener(label: String, icon: Int, values: Set<SheetValue>, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) = Opener(label, icon) { gone ->
    val state = rememberBottomSheetState(SheetValue.Hidden, values)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(gone, sheetState = state) {
        content { scope.launch { state.hide() }.invokeOnCompletion { if (!state.isVisible) gone() } }
    }
}

@Composable
private fun Opener(label: String, icon: Int, dialog: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    FilledTonalButton({ open = true }, shapes = ButtonDefaults.shapes()) {
        Sym(icon, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(label)
    }
    if (open) dialog { open = false }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun ShareSheet(onPick: () -> Unit) {
    LazyRow(contentPadding = PaddingValues(16.dp, 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Sample.people.size) { i ->
            Column(
                Modifier.width(80.dp).clip(MaterialTheme.shapes.large).clickable(onClick = onPick).padding(vertical = 8.dp),
                Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally,
            ) {
                Avatar(i, 64.dp)
                Text(name(i).substringBefore(' '), maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        ShareIcons.forEachIndexed { i, (icon, label) ->
            SegmentedListItem(onPick, ListItemDefaults.segmentedShapes(i, ShareIcons.size), leadingContent = { Sym(icon) }) { Text(label) }
        }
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

private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

private val ShareIcons = listOf(
    R.drawable.sym_link to "Copy", R.drawable.sym_download to "Download", R.drawable.sym_print to "Print",
    R.drawable.sym_edit to "Edit", R.drawable.sym_bookmark to "Save", R.drawable.sym_archive to "Archive",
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
