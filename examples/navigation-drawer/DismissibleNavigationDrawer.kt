// DismissibleNavigationDrawer, from the Navigation drawer page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.navigationdrawer.dismissiblenavigationdrawer

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
fun DismissibleNavigationDrawerExample() {
    MiniScreen(480.dp) {
        var at by remember { mutableIntStateOf(2) }
        val state = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        DismissibleNavigationDrawer(
            drawerContent = {
                DismissibleDrawerSheet(state, Modifier.width(240.dp), drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    DrawerItems(at) { at = it }
                }
            },
            drawerState = state,
        ) { MailScreen(at) { scope.launch { if (state.isOpen) state.close() else state.open() } } }
    }
}

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

@Composable
private fun ColumnScope.DrawerItems(at: Int, count: Int = MailSpots.size, photo: Int? = null, onPick: (Int) -> Unit) {
    if (photo != null) {
        Row(Modifier.padding(28.dp, 20.dp, 16.dp, 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Face(photo, 48.dp)
            Text(first(photo), style = MaterialTheme.typography.titleMediumEmphasized)
        }
    } else {
        Spacer(Modifier.height(12.dp))
    }
    MailSpots.take(count).forEachIndexed { i, spot ->
        NavigationDrawerItem(
            { Line(spot.label) }, at == i, { onPick(i) },
            Modifier.padding(NavigationDrawerItemDefaults.ItemPadding), { SpotIcon(spot, at == i) },
            badge = if (spot.news > 0) ({ Text("${spot.news}") }) else null,
        )
    }
}

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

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
private fun SpotIcon(spot: Spot, selected: Boolean, badge: Boolean = false) {
    var seen by remember { mutableStateOf(false) }
    if (selected && !seen) LaunchedEffect(Unit) { seen = true }
    BadgedBox({
        if (badge && spot.news != 0) AnimatedVisibility(!seen, enter = scaleIn(), exit = scaleOut()) {
            if (spot.news > 0) Badge { Text("${spot.news}") } else Badge()
        }
    }) { Sym(if (selected) spot.fill else spot.icon) }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun MailScreen(at: Int, onMenu: () -> Unit) =
    Scaffold(topBar = { TopAppBar({ Line(MailSpots[at].label) }, navigationIcon = { MenuButton(onMenu) }) }) { inner -> MailPage(at, Modifier.padding(inner)) }

@Composable
private fun MenuButton(onMenu: () -> Unit) = Act(R.drawable.sym_menu, "Menu", onClick = onMenu)

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun MailPage(at: Int, modifier: Modifier = Modifier, scroll: Boolean = false) = Turn(at, modifier) { folder ->
    BoxWithConstraints {
        val roomy = maxWidth >= 260.dp
        val fits = ((maxHeight - LocalNavBar.current) / (72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))).toInt()
        val mail = Folders[folder].let { if (scroll) it else it.take(fits) }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = LocalNavBar.current), userScrollEnabled = scroll) {
            items(mail) {
                ListItem(
                    leadingContent = if (roomy) ({ if (it.from == null) Face(it.who) else Unknown() }) else null,
                    trailingContent = if (roomy) ({ Text(it.time) }) else null,
                    supportingContent = { Line(it.subject) },
                ) { Line(it.from ?: first(it.who)) }
            }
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

private class Letter(val who: Int, val subject: String, val time: String, val text: String = "", val from: String? = null)

@Composable
private fun Unknown() = Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape), Alignment.Center) {
    Sym(R.drawable.sym_person_fill, tint = MaterialTheme.colorScheme.onSurfaceVariant)
}

val LocalNavBar = compositionLocalOf { 0.dp }

private val MailSpots = listOf(
    Spot("Inbox", R.drawable.sym_inbox, R.drawable.sym_inbox_fill, 24),
    Spot("Starred", R.drawable.sym_star, R.drawable.sym_star_fill),
    Spot("Sent", R.drawable.sym_send, R.drawable.sym_send_fill),
    Spot("Drafts", R.drawable.sym_draft, R.drawable.sym_draft_fill, 2),
    Spot("Spam", R.drawable.sym_report, R.drawable.sym_report_fill),
    Spot("Trash", R.drawable.sym_delete, R.drawable.sym_delete_fill),
)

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

private val Folders = listOf(
    Inbox,
    listOf(Letter(4, "Updated schedule", "Yesterday"), Letter(8, "Flight times", "Dec 18"), Letter(11, "Keys to the office", "Dec 14")),
    listOf(
        Letter(3, "Re: Lunch on Thursday?", "09:12"), Letter(0, "Agenda for Thursday", "Yesterday"),
        Letter(9, "Re: Delivery address", "Dec 17"), Letter(7, "Travel costs", "Dec 11"),
    ),
    listOf(Letter(5, "Re: Contract, final version", "Yesterday"), Letter(10, "Questions about the lease", "Dec 12")),
    listOf(
        Letter(-1, "You have won a prize", "Dec 22", from = "Rewards"), Letter(-1, "Your account will be closed", "Dec 19", from = "Account support"),
        Letter(-1, "Cheap loans today", "Dec 16", from = "Loan office"),
    ),
    listOf(Letter(6, "Old parking permit", "Dec 10"), Letter(12, "Office closed on Monday", "Dec 4")),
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
