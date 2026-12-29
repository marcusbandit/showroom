// Modifier.floatingToolbarVerticalNestedScroll, from the Floating toolbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.floatingtoolbar.modifierfloatingtoolbarverticalnestedscroll

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ModifierFloatingToolbarVerticalNestedScrollExample() {
    var open by remember { mutableStateOf(true) }
    val follow = with(FloatingToolbarDefaults) {
        Modifier.floatingToolbarVerticalNestedScroll(open, onExpand = { open = true }, onCollapse = { open = false })
    }
    Box(Modifier.fillMaxSize().then(follow)) {
        People()
        VerticalFloatingToolbar(
            expanded = open,
            floatingActionButton = { BarFab(false, if (open) R.drawable.sym_close else R.drawable.sym_edit, if (open) "Collapse" else "Expand") { open = !open } },
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(FloatingToolbarDefaults.ScreenOffset),
        ) { BarMarks(false) }
    }
}

@Composable
private fun People(state: LazyListState = rememberLazyListState(), scrolls: Boolean = true) {
    LazyColumn(Modifier.fillMaxSize(), state, contentPadding = PaddingValues(bottom = 104.dp), userScrollEnabled = scrolls) {
        items(Sample.people.size) { i ->
            ListItem(
                leadingContent = { PersonPhoto(i, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f) },
                supportingContent = { Text(Sample.people[i].note) },
            ) { Text(Sample.people[i].name) }
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

data class Person(val name: String, val note: String)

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
private fun BarFab(vibrant: Boolean, icon: Int, description: String, onClick: () -> Unit) {
    if (vibrant) FloatingToolbarDefaults.VibrantFloatingActionButton(onClick) { Sym(icon, description = description) }
    else FloatingToolbarDefaults.StandardFloatingActionButton(onClick) { Sym(icon, description = description) }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun BarMarks(vibrant: Boolean, count: Int = 3) {
    var on by remember { mutableIntStateOf(1) }
    repeat(count) { i -> BarToggle(Marks[i], on shr i and 1 == 1, vibrant) { on = on xor (1 shl i) } }
}

@Composable
private fun BarToggle(act: Act, on: Boolean, vibrant: Boolean, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    FilledIconToggleButton(
        checked = on,
        onCheckedChange = onChange,
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = LocalContentColor.current,
            checkedContainerColor = if (vibrant) c.surfaceContainer else c.secondaryContainer,
            checkedContentColor = if (vibrant) c.onSurface else c.onSecondaryContainer,
        ),
    ) { Sym(if (on) act.fill else act.icon, description = act.label) }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

private val Marks = listOf(
    Act("Favorite", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
    Act("Bookmark", R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Act("Star", R.drawable.sym_star, R.drawable.sym_star_fill),
    Act("Notifications", R.drawable.sym_notifications, R.drawable.sym_notifications_fill),
    Act("Light", R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill),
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
