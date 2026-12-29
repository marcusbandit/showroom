// SecondaryTabRow, from the Tab page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tab.secondarytabrow

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun SecondaryTabRowExample() {
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    Column {
        SecondaryTabRow(pager.targetPage) {
            listOf("All", "Missed", "Voicemail").forEachIndexed { i, label ->
                Tab(
                    pager.targetPage == i, { scope.launch { pager.animateScrollToPage(i) } }, text = { Line(label) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Pages(pager, 296.dp) { page ->
            when (page) {
                0 -> CallRows(Rings)
                1 -> CallRows(Rings.filter { it.kind == "Missed" })
                else -> Column {
                    listOf(3 to "0:32", 8 to "1:05").forEach { (who, length) ->
                        ListItem(
                            leadingContent = { Face(who) }, supportingContent = { Text(length) },
                            trailingContent = { MarkButton(R.drawable.sym_play_arrow_fill, R.drawable.sym_pause_fill, "Play") },
                        ) { Line(first(who)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun Pages(pager: PagerState, height: Dp, page: @Composable (Int) -> Unit) =
    HorizontalPager(pager, Modifier.fillMaxWidth().height(height * LocalDensity.current.fontScale.coerceAtLeast(1f)), verticalAlignment = Alignment.Top) { page(it) }

@Composable
private fun CallRows(calls: List<Ring>) = Column {
    calls.forEach {
        val missed = it.kind == "Missed"
        val icon = if (missed) R.drawable.sym_call_missed else if (it.kind == "Outgoing") R.drawable.sym_call_made else R.drawable.sym_call_received
        ListItem(
            leadingContent = { Face(it.who) },
            trailingContent = { Text(it.time) },
            supportingContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Sym(icon, Modifier.size(16.dp), tint = if (missed) MaterialTheme.colorScheme.error else LocalContentColor.current)
                    Line(it.kind)
                }
            },
        ) { Line(first(it.who)) }
    }
}

private class Ring(val who: Int, val kind: String, val time: String)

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

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private fun first(index: Int) = Sample.people[index.mod(Sample.people.size)].name.substringBefore(' ')

data class Person(val name: String, val note: String)

@Composable
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}

private val Rings = listOf(Ring(4, "Missed", "14:20"), Ring(1, "Outgoing", "11:05"), Ring(6, "Incoming", "09:48"), Ring(2, "Missed", "Yesterday"))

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
