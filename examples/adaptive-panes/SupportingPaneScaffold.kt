// SupportingPaneScaffold, from the Adaptive panes page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// Needs adaptive, adaptive-layout and adaptive-navigation of androidx.compose.material3.adaptive, at 1.4.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3AdaptiveApi::class)

package examples.adaptivepanes.supportingpanescaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldScope
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SupportingPaneScaffoldExample() {
    var below by remember { mutableIntStateOf(0) }
    OverChoices(listOf("Beside", "Below"), below, { below = it }) {
        SupportingPaneScaffold(
            directive = if (below == 1) Stacked else TwoPanes,
            value = ThreePaneScaffoldValue(Shown, if (below == 1) PaneAdaptedValue.Reflowed(SupportingPaneScaffoldRole.Main) else Shown, Gone),
            mainPane = { AnimatedPane { NotesPage() } },
            supportingPane = { AnimatedPane { CommentList() } },
            paneExpansionDragHandle = { Handle(it) },
            paneExpansionState = rememberPaneExpansionState(anchors = Stops, initialAnchoredIndex = 2),
        )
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
private fun NotesPage() = Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(8.dp)) {
    Text("Meeting notes", style = MaterialTheme.typography.headlineSmall)
    Notes.forEach { (title, text) ->
        Text(title, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium)
        Text(text)
    }
}

@Composable
private fun CommentList() = LazyColumn(
    Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    items(Comments) { (who, text) ->
        Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainer) {
            Column(Modifier.padding(12.dp), Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Face(who, 24.dp)
                    Text(first(who), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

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
private fun ThreePaneScaffoldScope.Handle(state: PaneExpansionState) {
    val touch = remember { MutableInteractionSource() }
    VerticalDragHandle(Modifier.paneExpansionDraggable(state, 48.dp, touch), interactionSource = touch)
}

val LocalNavBar = compositionLocalOf { 0.dp }

private val TwoPanes = PaneScaffoldDirective(
    maxHorizontalPartitions = 2, horizontalPartitionSpacerSize = 24.dp,
    maxVerticalPartitions = 1, verticalPartitionSpacerSize = 0.dp,
    defaultPanePreferredWidth = 140.dp, excludedBounds = emptyList(),
)

private val Stacked = TwoPanes.copy(maxHorizontalPartitions = 1, maxVerticalPartitions = 2, verticalPartitionSpacerSize = 0.dp, defaultPanePreferredHeight = 260.dp)

private val Shown = PaneAdaptedValue.Expanded

private val Gone = PaneAdaptedValue.Hidden

private val Stops = listOf(0.3f, 0.42f, 0.55f, 0.7f).map { PaneExpansionAnchor.Proportion(it) }

private val Notes = listOf(
    "Budget" to "The budget for next year is approved. Travel costs stay the same.",
    "Office" to "The move to the third floor starts on January 11. Desks are assigned the week before.",
    "Hiring" to "Two positions are open. Interviews start on January 18.",
    "Next meeting" to "January 8 at 10:00, same room.",
)

private val Comments = listOf(
    2 to "Is the date for the move final?", 5 to "Yes, it was confirmed today.", 7 to "Can we add parking to the next meeting?",
    1 to "Added.", 3 to "I can join the interviews.", 9 to "I will book the room.",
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
