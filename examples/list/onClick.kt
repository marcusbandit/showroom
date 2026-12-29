// onClick, from the List page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.list.onclick

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun OnClickExample() {
    OpeningList()
}

@Composable
private fun OpeningList() {
    var open by remember { mutableIntStateOf(1) }
    Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        repeat(4) { i ->
            val isOpen = open == i
            val turn by animateFloatAsState(if (isOpen) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "turn")
            SegmentedListItem(
                onClick = { open = if (isOpen) -1 else i },
                shapes = ListItemDefaults.segmentedShapes(i, 4),
                verticalAlignment = Alignment.Top,
                leadingContent = { Avatar(i + 9, 48.dp, MaterialTheme.shapes.large) },
                trailingContent = { Sym(R.drawable.sym_expand_more, Modifier.graphicsLayer { rotationZ = turn }) },
                supportingContent = {
                    Column {
                        Text(note(i + 9))
                        AnimatedVisibility(
                            isOpen,
                            enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                            exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                        ) {
                            Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
                                listOf(R.drawable.sym_call to "Call", R.drawable.sym_chat_bubble to "Message", R.drawable.sym_videocam to "Video").forEach { (icon, label) ->
                                    FilledTonalIconButton({}, shapes = IconButtonDefaults.shapes()) { Sym(icon, description = label) }
                                }
                            }
                        }
                    }
                },
            ) { Text(name(i + 9), style = MaterialTheme.typography.titleMedium) }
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

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

data class Person(val name: String, val note: String)

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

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
