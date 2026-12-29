// TwoRowsTopAppBar, from the Top app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.topappbar.tworowstopappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun TwoRowsTopAppBarExample() {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    UnderBar(behavior, {
        TwoRowsTopAppBar(
            title = { expanded ->
                if (expanded) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Face(0, 88.dp, MaterialShapes.Cookie9Sided.toShape())
                        Text(first(0), style = MaterialTheme.typography.displayMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Face(0, 36.dp)
                        Line(first(0))
                    }
                }
            },
            navigationIcon = { BackButton() },
            actions = {
                Act(R.drawable.sym_edit, "Edit")
                MarkButton(R.drawable.sym_star, R.drawable.sym_star_fill, "Favorite")
                MoreButton("Share", "Block", "Delete")
            },
            collapsedHeight = 64.dp, expandedHeight = 192.dp, scrollBehavior = behavior,
        )
    }) { inner ->
        Rows(inner) {
            items(ContactRows) { (icon, value, type) -> ListItem(leadingContent = { Sym(icon) }, supportingContent = { Text(type) }) { Line(value) } }
        }
    }
}

@Composable
private fun UnderBar(behavior: TopAppBarScrollBehavior, bar: @Composable () -> Unit, body: @Composable (PaddingValues) -> Unit) =
    Scaffold(Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection), topBar = bar) { body(it) }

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
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}

@Composable
private fun MoreButton(vararg items: String) {
    var open by remember { mutableStateOf(false) }
    Box {
        Act(R.drawable.sym_more_vert, "More") { open = true }
        DropdownMenu(open, { open = false }) { items.forEach { DropdownMenuItem({ Text(it) }, { open = false }) } }
    }
}

@Composable
private fun Rows(inner: PaddingValues, content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = inner, content = content)

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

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
