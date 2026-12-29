// DialogProperties, from the Dialog page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dialog.dialogproperties

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.marcusrosado.showroom.R

@Composable
fun DialogPropertiesExample() {
    Flow {
        var sort by remember { mutableIntStateOf(0) }
        val sent = remember { mutableStateListOf<Int>() }
        Opener(Sample.filters[sort], R.drawable.sym_sort) { close -> RadioDialog(sort, { sort = it }, close) }
        Opener(if (sent.isEmpty()) "Share" else "${"Share"} ${sent.size}", R.drawable.sym_group) { close -> PeopleDialog(sent, close) }
        Opener("Full screen", R.drawable.sym_fullscreen) { PageDialog(it) }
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
private fun RadioDialog(picked: Int, onPick: (Int) -> Unit, close: () -> Unit) {
    var now by remember { mutableIntStateOf(picked) }
    AlertDialog(
        onDismissRequest = close,
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp),
        properties = FullWidth,
        title = { Text("Sort by") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                Sample.filters.take(5).forEachIndexed { i, filter ->
                    SegmentedListItem(
                        selected = now == i,
                        onClick = { now = i },
                        shapes = ListItemDefaults.segmentedShapes(i, 5),
                        leadingContent = { RadioButton(now == i, null) },
                    ) { Text(filter) }
                }
            }
        },
        dismissButton = { TextButton(close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
        confirmButton = { Button({ onPick(now); close() }, shapes = ButtonDefaults.shapes()) { Text("Save") } },
    )
}

@Composable
private fun PeopleDialog(picked: MutableList<Int>, close: () -> Unit) {
    val now = remember { mutableStateListOf<Int>().apply { addAll(picked) } }
    BasicAlertDialog(close, Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp), FullWidth) {
        Surface(shape = AlertDialogDefaults.shape, color = AlertDialogDefaults.containerColor, tonalElevation = AlertDialogDefaults.TonalElevation) {
            Column(Modifier.padding(vertical = 24.dp)) {
                Text("Share", Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.headlineSmall)
                LazyColumn(Modifier.weight(1f, fill = false).padding(vertical = 16.dp)) {
                    items(Sample.people.size) { i ->
                        ListItem(
                            checked = i in now,
                            onCheckedChange = { if (it) now.add(i) else now.remove(i) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = { FlipAvatar(i, i in now) },
                            supportingContent = { Text(note(i)) },
                            contentPadding = PaddingValues(24.dp, 8.dp),
                        ) { Text(name(i)) }
                    }
                }
                Row(Modifier.align(Alignment.End).padding(horizontal = 24.dp), Arrangement.spacedBy(8.dp)) {
                    TextButton(close, shapes = ButtonDefaults.shapes()) { Text("Cancel") }
                    Button({ picked.clear(); picked.addAll(now); close() }, enabled = now.isNotEmpty(), shapes = ButtonDefaults.shapes()) { Text("Send") }
                }
            }
        }
    }
}

data class Person(val name: String, val note: String)

@Composable
private fun FlipAvatar(index: Int, picked: Boolean, size: Dp = 48.dp) {
    val turn by animateFloatAsState(if (picked) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    val back by remember { derivedStateOf { turn > 90f } }
    Box(Modifier.size(size).graphicsLayer { rotationY = turn; cameraDistance = 12f * density }) {
        if (back) {
            Surface(Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }, CircleShape, MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) { Sym(R.drawable.sym_check) }
            }
        } else {
            Avatar(index, size)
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

private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

@Composable
private fun PageDialog(close: () -> Unit) = BasicAlertDialog(
    close, Modifier.fillMaxSize(), DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
) {
    val saved = remember { mutableStateListOf<Int>() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mute") },
                navigationIcon = { IconButton(close) { Sym(R.drawable.sym_close, description = "Close") } },
                actions = { TextButton(close, shapes = ButtonDefaults.shapes()) { Text("Save") } },
            )
        },
    ) { inner ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = inner) {
            items(Sample.people.size) { i ->
                ListItem(
                    checked = i in saved,
                    onCheckedChange = { if (it) saved.add(i) else saved.remove(i) },
                    leadingContent = { Avatar(i) },
                    trailingContent = { Switch(i in saved, null) },
                ) { Text(name(i)) }
            }
        }
    }
}

private val FullWidth = DialogProperties(usePlatformDefaultWidth = false)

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
