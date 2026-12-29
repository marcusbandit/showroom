// interactiveScrollbar, from the Scrollbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollbar.interactivescrollbar

import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun InteractiveScrollbarExample() {
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val bar = state.scrollIndicatorState
    LazyColumn(
        Modifier.fillMaxSize().then(
            if (bar == null) Modifier else Modifier.interactiveScrollbar(
                bar, Orientation.Vertical,
                onThumbDrag = { state.dispatchRawDelta(bar.distanceTo(it)) },
                onTrackPress = { scope.launch { state.animateScrollBy(bar.distanceTo(it)) } },
                isFadeEnabled = false,
            ),
        ),
        state, contentPadding = PaddingValues(end = 12.dp),
    ) {
        items(Sample.people.size * 3) { i ->
            ListItem(leadingContent = { Avatar(i) }, supportingContent = { Text(note(i)) }) { Text(name(i)) }
        }
        item { UnderBar() }
    }
}

data class Person(val name: String, val note: String)

private fun ScrollIndicatorState.distanceTo(fraction: Float) = fraction * (contentSize - viewportSize).coerceAtLeast(0) - scrollOffset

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
private fun UnderBar() = Spacer(Modifier.navigationBarsPadding())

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
