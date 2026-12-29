// AppBarWithSearch, from the Search page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.search.appbarwithsearch

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun AppBarWithSearchExample() {
    val behavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    val state = rememberContainedSearchBarState()
    val colors = SearchBarDefaults.appBarWithSearchColors(searchBarColors = SearchBarDefaults.containedColors(state))
    var who by remember { mutableIntStateOf(5) }
    Searching(state, colors.searchBarColors) { field, results ->
        Column(Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection)) {
            AppBarWithSearch(
                state, field,
                navigationIcon = { BackButton() },
                actions = { IconButton({ who++ }) { PersonPhoto(who, Modifier.size(32.dp).clip(CircleShape), 0.8f, "Account") } },
                colors = colors,
                scrollBehavior = behavior,
            )
            Inbox()
        }
        ExpandedFullScreenContainedSearchBar(state, field, colors = colors.searchBarColors) { results(Modifier.imePadding()) }
    }
}

@Composable
private fun Searching(
    state: SearchBarState,
    colors: SearchBarColors = SearchBarDefaults.colors(),
    content: @Composable (field: @Composable () -> Unit, results: @Composable (Modifier) -> Unit) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val query = rememberTextFieldState()
    val pick: (SearchHit) -> Unit = { hit ->
        query.setTextAndPlaceCursorAtEnd(hit.title)
        scope.launch { state.animateToCollapsed() }
    }
    val field: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = query,
            searchBarState = state,
            onSearch = {
                if (it.isBlank()) scope.launch { state.animateToCollapsed() } else find(it).firstOrNull()?.let(pick)
            },
            placeholder = { Text("Search") },
            leadingIcon = {
                if (state.currentValue == SearchBarValue.Expanded) {
                    IconButton({ scope.launch { state.animateToCollapsed() } }) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                } else {
                    Sym(R.drawable.sym_search)
                }
            },
            trailingIcon = { Clear(query) },
            colors = colors.inputFieldColors,
        )
    }
    content(field) { modifier -> Hits(query.text.toString(), modifier, pick) }
}

private class SearchHit(val title: String, val note: String?, val icon: Int, val person: Int = -1)

private fun find(query: String): List<SearchHit> {
    val q = query.trim()
    if (q.isEmpty()) return Recent
    return Findable.filter { it.title.contains(q, ignoreCase = true) || it.note?.contains(q, ignoreCase = true) == true }
        .sortedBy { !it.title.startsWith(q, ignoreCase = true) }
}

data class Person(val name: String, val note: String)

data class Place(val name: String, val area: String)

data class Track(val title: String, val artist: String, val album: String, val seconds: Int)

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Clear(state: TextFieldState) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        state.text.isNotEmpty(),
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) { IconButton({ state.clearText() }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_cancel, description = "Clear") } }
}

@Composable
private fun Hits(query: String, modifier: Modifier = Modifier, onPick: (SearchHit) -> Unit) {
    val hits = remember(query) { find(query) }
    if (hits.isEmpty()) {
        Box(modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Sym(R.drawable.sym_search_off, Modifier.size(72.dp), description = "Nothing found", tint = MaterialTheme.colorScheme.outlineVariant)
        }
        return
    }
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        itemsIndexed(hits) { i, hit ->
            SegmentedListItem(
                onClick = { onPick(hit) },
                shapes = ListItemDefaults.segmentedShapes(i, hits.size),
                leadingContent = {
                    if (hit.person >= 0) Portrait(hit.person, 40.dp) else Box(Modifier.size(40.dp), Alignment.Center) { Sym(hit.icon) }
                },
                supportingContent = hit.note?.let { { Text(markMatch(it, query), maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            ) { Text(markMatch(hit.title, query), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun Portrait(index: Int, size: Dp) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = 0.8f)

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
internal fun markMatch(text: String, query: String): AnnotatedString {
    val q = query.trim()
    val at = if (q.isEmpty()) -1 else text.indexOf(q, ignoreCase = true)
    val color = MaterialTheme.colorScheme.primary
    return remember(text, q, color) {
        buildAnnotatedString {
            append(text)
            if (at >= 0) addStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold), at, at + q.length)
        }
    }
}

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
private fun Inbox(modifier: Modifier = Modifier, top: Dp = 0.dp) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(top = top, bottom = 16.dp)) {
        items(Sample.mails + Sample.mails) { MailRow(it) }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
internal fun MailRow(mail: Mail, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) = ListItem(
    modifier,
    leadingContent = {
        val person = Sample.people.indexOfFirst { it.name == mail.from }
        if (person >= 0) {
            PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
        } else {
            Surface(Modifier.size(48.dp), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                Sym(R.drawable.sym_mail, Modifier.padding(12.dp))
            }
        }
    },
    supportingContent = { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    trailingContent = trailing,
) { Text(mail.from, maxLines = 1, overflow = TextOverflow.Ellipsis) }

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

private val Findable: List<SearchHit> =
    Sample.people.mapIndexed { i, p -> SearchHit(p.name, p.note, R.drawable.sym_person, i) } +
        Sample.searches.map { SearchHit(it, null, R.drawable.sym_search) } +
        Sample.places.map { SearchHit(it.name, it.area, R.drawable.sym_location_on) } +
        Sample.tracks.map { SearchHit(it.title, it.artist, R.drawable.sym_music_note) } +
        Sample.mails.map { SearchHit(it.subject, it.from, R.drawable.sym_mail) }

private val Recent: List<SearchHit> =
    Findable.take(3) + Sample.searches.take(4).map { SearchHit(it, null, R.drawable.sym_history) }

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

    val mails: List<Mail> = listOf(
        Mail(
            "Emma",
            "Meeting moved to 14:00",
            "We pushed the weekly call back by an hour today.",
            "16:40"
        ),
        Mail(
            "Payroll",
            "Statement for November",
            "Your monthly pay statement is ready to view in your account.",
            "14:15"
        ),
        Mail(
            "Clara",
            "Photos from Tuesday",
            "I added the pictures from the site visit to the shared folder.",
            "11:30"
        ),
        Mail(
            "IT",
            "Password changed",
            "Your account password was updated from a new browser.",
            "09:05"
        ),
        Mail(
            "Hannah",
            "Lunch tomorrow",
            "Let me know if noon works to grab lunch near the office.",
            "Yesterday"
        ),
        Mail(
            "Calendar",
            "Appointment reminder",
            "Your dentist appointment is scheduled for Thursday at 10:00.",
            "Yesterday"
        ),
        Mail(
            "Julia",
            "Office event photos",
            "Here are the photos from last week if you want to save them.",
            "Dec 21"
        ),
        Mail(
            "Billing",
            "Invoice for November",
            "Your November invoice is attached and due on the first of the month.",
            "Dec 20"
        ),
        Mail(
            "Nina",
            "Updated schedule",
            "I sent over the revised dates for next month.",
            "Dec 19"
        ),
        Mail(
            "Support",
            "Ticket closed",
            "Your request has been marked as resolved.",
            "Dec 17"
        )
    )

    val tracks: List<Track> = listOf(
        Track("Sunday", "Eric", "North", 214),
        Track("Drive", "Vera", "Transit", 186),
        Track("Home", "Nolan", "Rooms", 248),
        Track("October", "Tessa", "Months", 195),
        Track("Morning", "Jude", "Hours", 162),
        Track("Coast", "Joel", "Maps", 279),
        Track("Two days", "Adam", "Later", 231),
        Track("Station", "Maya", "Lines", 304)
    )

    val places: List<Place> = listOf(
        Place("Tokyo", "Japan"),
        Place("Lisbon", "Portugal"),
        Place("Lima", "Peru"),
        Place("Reykjavik", "Iceland"),
        Place("Amman", "Jordan"),
        Place("Oslo", "Norway"),
        Place("Casablanca", "Morocco"),
        Place("Athens", "Greece"),
        Place("Mexico City", "Mexico"),
        Place("Brussels", "Belgium")
    )

    val searches: List<String> = listOf(
        "Weather tomorrow",
        "Flights to Oslo",
        "Train schedule",
        "Post office hours",
        "Currency converter",
        "Grocery store nearby",
        "Passport renewal",
        "Local news",
        "Parking near station",
        "Time in Tokyo"
    )
}
