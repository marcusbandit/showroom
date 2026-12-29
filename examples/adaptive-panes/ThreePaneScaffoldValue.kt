// ThreePaneScaffoldValue, from the Adaptive panes page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// Needs adaptive, adaptive-layout and adaptive-navigation of androidx.compose.material3.adaptive, at 1.4.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3AdaptiveApi::class)

package examples.adaptivepanes.threepanescaffoldvalue

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ThreePaneScaffoldValueExample() {
    var at by remember { mutableIntStateOf(4) }
    var view by remember { mutableIntStateOf(1) }
    var entered by remember { mutableStateOf(false) }
    val value = when (view) {
        0 -> ThreePaneScaffoldValue(Gone, Shown, Gone)
        1 -> ThreePaneScaffoldValue(Shown, Shown, Gone)
        2 -> ThreePaneScaffoldValue(Shown, Gone, Gone)
        else -> ThreePaneScaffoldValue(Shown, Gone, Shown)
    }
    // Only a message opened from the list alone has a list to go back to.
    BackHandler(entered) { entered = false; view = 0 }
    OverChoices(listOf("List", "Both", "Detail", "Extra"), view, { view = it; entered = false }) {
        BoxWithConstraints {
            ListDetailPaneScaffold(
                directive = TwoPanes.copy(defaultPanePreferredWidth = maxWidth * 0.42f),
                value = value,
                listPane = { AnimatedPane { MailList(at) { at = it; if (view == 0) { view = 2; entered = true } } } },
                detailPane = { AnimatedPane { Message(at) } },
                extraPane = { AnimatedPane { Sender(at) } },
            )
        }
    }
}

@Composable
private fun OverChoices(labels: List<String>, picked: Int, onPick: (Int) -> Unit, content: @Composable BoxScope.() -> Unit) = Column(
    Modifier.fillMaxSize().padding(bottom = LocalNavBar.current), horizontalAlignment = Alignment.CenterHorizontally,
) {
    CompositionLocalProvider(LocalNavBar provides 0.dp) { Box(Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true, content = content) }
    Choices(labels, picked, onPick = onPick)
}

@Composable
private fun Choices(labels: List<String>, picked: Int, modifier: Modifier = Modifier, perRow: Int = labels.size, onPick: (Int) -> Unit) = Column(
    modifier.widthIn(max = 520.dp).fillMaxWidth().padding(12.dp),
) {
    labels.withIndex().chunked(perRow).forEach { line ->
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            line.forEachIndexed { place, (i, label) ->
                ToggleButton(
                    checked = picked == i,
                    onCheckedChange = { onPick(i) },
                    modifier = Modifier.weight(1f),
                    shapes = when (place) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        line.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) { Line(label) }
            }
        }
    }
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun MailList(at: Int, onPick: (Int) -> Unit) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val roomy = maxWidth >= 220.dp
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 8.dp, top = 12.dp, end = 4.dp, bottom = 12.dp + LocalNavBar.current),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        items(Inbox.size) { i ->
            SegmentedListItem(
                selected = at == i, onClick = { onPick(i) }, shapes = ListItemDefaults.segmentedShapes(i, Inbox.size),
                leadingContent = if (roomy) ({ Face(Inbox[i].who) }) else null, supportingContent = { Line(Inbox[i].subject) },
                contentPadding = PaddingValues(12.dp, 8.dp),
                colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) { Line(first(Inbox[i].who)) }
        }
    }
}

private class Letter(val who: Int, val subject: String, val time: String, val text: String = "", val from: String? = null)

@Composable
private fun Face(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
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

private fun first(index: Int) = Sample.people[index.mod(Sample.people.size)].name.substringBefore(' ')

data class Person(val name: String, val note: String)

@Composable
private fun Message(at: Int) = Turn(at) { i ->
    val mail = Inbox[i]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp, 16.dp, 16.dp, 16.dp + LocalNavBar.current), Arrangement.spacedBy(16.dp)) {
        Text(mail.subject, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Face(mail.who)
            Column {
                Line(first(mail.who), weight = FontWeight.Medium)
                Text(mail.time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
        }
        Text(mail.text)
        Flow(gap = 8.dp, align = Alignment.Start) {
            FilledTonalButton({}, shapes = ButtonDefaults.shapes()) { Text("Reply", maxLines = 1) }
            OutlinedButton({}, shapes = ButtonDefaults.shapes()) { Text("Forward", maxLines = 1) }
        }
    }
}

@Composable
private fun Turn(at: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        at, modifier.fillMaxSize(), label = "page",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.96f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { content(it) }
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
private fun Sender(at: Int) = Turn(at) { i ->
    val who = Inbox[i].who
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 16.dp + LocalNavBar.current), horizontalAlignment = Alignment.CenterHorizontally) {
        Face(who, 88.dp)
        Text(first(who), Modifier.padding(16.dp, 12.dp), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        ContactRows.filterIndexed { row, _ -> row in setOf(0, 2, 4) }.forEach { (icon, value, type) ->
            ListItem(leadingContent = { Sym(icon) }, supportingContent = { Text(type) }) { Text(value) }
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        listOf(i, i + 3, i + 5).map { Inbox[it.mod(Inbox.size)] }.forEach { ListItem(supportingContent = { Text(it.time) }) { Text(it.subject) } }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

val LocalNavBar = compositionLocalOf { 0.dp }

private val Inbox = listOf(
    Letter(0, "Meeting moved to 3 pm", "16:40", "The meeting on Thursday is moved to 3 pm. The room is the same."),
    Letter(1, "Invoice for November", "14:15", "The invoice for November is attached. Payment is due on January 15."),
    Letter(2, "Photos from Saturday", "11:30", "I uploaded the photos from Saturday to the shared folder."),
    Letter(3, "Lunch on Thursday?", "09:05", "Are you free for lunch on Thursday? I can do any time after 12."),
    Letter(4, "Updated schedule", "Yesterday", "The schedule for January is updated. Your shifts have not changed."),
    Letter(5, "Contract, final version", "Yesterday", "This is the final version of the contract. Please sign it by Friday."),
    Letter(6, "Parking permit", "Dec 21", "Your parking permit is renewed. The new one is valid until December 2027."),
    Letter(7, "Budget for next year", "Dec 20", "The budget is approved. I will send the details after the holidays."),
    Letter(8, "Flight times", "Dec 18", "We leave at 10:20 and land at 12:45. Check-in opens the day before."),
    Letter(9, "Delivery address", "Dec 17", "Can you confirm the delivery address? The package goes out tomorrow."),
    Letter(10, "Notes from Monday", "Dec 15", "The notes from Monday are attached. Let me know if anything is missing."),
    Letter(11, "Keys to the office", "Dec 14", "The spare keys are at the front desk. Sign for them when you pick them up."),
)

private val ContactRows = listOf(
    Triple(R.drawable.sym_call, "555 0142", "Mobile"),
    Triple(R.drawable.sym_call, "555 0187", "Work"),
    Triple(R.drawable.sym_mail, "name@example.com", "Home"),
    Triple(R.drawable.sym_mail, "name@work.example.com", "Work"),
    Triple(R.drawable.sym_location_on, "12 Example Street", "Home"),
    Triple(R.drawable.sym_location_on, "200 Example Road", "Work"),
    Triple(R.drawable.sym_cake, "March 14", "Birthday"),
    Triple(R.drawable.sym_group, "Family", "Group"),
    Triple(R.drawable.sym_music_note, "Default", "Ringtone"),
)

private val TwoPanes = PaneScaffoldDirective(
    maxHorizontalPartitions = 2, horizontalPartitionSpacerSize = 24.dp,
    maxVerticalPartitions = 1, verticalPartitionSpacerSize = 0.dp,
    defaultPanePreferredWidth = 140.dp, excludedBounds = emptyList(),
)

private val Shown = PaneAdaptedValue.Expanded

private val Gone = PaneAdaptedValue.Hidden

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
