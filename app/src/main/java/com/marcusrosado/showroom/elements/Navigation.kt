package com.marcusrosado.showroom.elements

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateBounds
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldScope
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.LocalNavBar
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.keepsTouch
import java.util.Locale
import kotlinx.coroutines.launch

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

private val PhotoSpots = listOf(
    Spot("Photos", R.drawable.sym_photo_library, R.drawable.sym_photo_library_fill),
    Spot("Search", R.drawable.sym_search, R.drawable.sym_search),
    Spot("Albums", R.drawable.sym_photo_album, R.drawable.sym_photo_album_fill),
    Spot("Favorites", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
)

private val MailSpots = listOf(
    Spot("Inbox", R.drawable.sym_inbox, R.drawable.sym_inbox_fill, 24),
    Spot("Starred", R.drawable.sym_star, R.drawable.sym_star_fill),
    Spot("Sent", R.drawable.sym_send, R.drawable.sym_send_fill),
    Spot("Drafts", R.drawable.sym_draft, R.drawable.sym_draft_fill, 2),
    Spot("Spam", R.drawable.sym_report, R.drawable.sym_report_fill),
    Spot("Trash", R.drawable.sym_delete, R.drawable.sym_delete_fill),
)

private val ChatSpots = listOf(
    Spot("Chats", R.drawable.sym_chat_bubble, R.drawable.sym_chat_bubble_fill, 3),
    Spot("Calls", R.drawable.sym_call, R.drawable.sym_call_fill, -1),
    Spot("People", R.drawable.sym_person, R.drawable.sym_person_fill),
)

private val ClockSpots = listOf(
    Spot("Alarm", R.drawable.sym_alarm, R.drawable.sym_alarm_fill),
    Spot("Clock", R.drawable.sym_schedule, R.drawable.sym_schedule_fill),
    Spot("Timer", R.drawable.sym_hourglass_empty, R.drawable.sym_hourglass_full_fill),
    Spot("Stopwatch", R.drawable.sym_timer, R.drawable.sym_timer_fill),
    Spot("Bedtime", R.drawable.sym_bedtime, R.drawable.sym_bedtime_fill),
)

/** The first five folders, which is as many as a bar holds. */
private val MailBarSpots = MailSpots.take(5)

/** Filled when it is the current place, with a badge until it has been visited. */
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
private fun Face(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

private fun first(index: Int) = Sample.people[index.mod(Sample.people.size)].name.substringBefore(' ')

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

/** Draws a whole piece of screen smaller, for tiles it would not fit in. */
@Composable
private fun Small(width: Dp, height: Dp, by: Float, content: @Composable BoxScope.() -> Unit) = Box(
    Modifier.requiredSize(width, height).graphicsLayer {
        scaleX = by
        scaleY = by
        shape = RoundedCornerShape(28.dp)
        clip = true
    }.background(MaterialTheme.colorScheme.surface),
    content = content,
)

/** One row of a list, small enough for a tile. */
@Composable
private fun SmallRow(index: Int, text: String) = Row(
    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
) {
    Face(index, 32.dp)
    Column {
        Text(first(index), style = MaterialTheme.typography.labelLarge, maxLines = 1)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The screen of the place you are in, which fades over when that changes. */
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

/** Connected choices that share the width of the page, on two lines when [perRow] says so. */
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
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun MoreButton(vararg items: String) {
    var open by remember { mutableStateOf(false) }
    Box {
        Act(R.drawable.sym_more_vert, "More") { open = true }
        DropdownMenu(open, { open = false }) { items.forEach { DropdownMenuItem({ Text(it) }, { open = false }) } }
    }
}

// Photos app

/** Columns at least [min] wide, but never fewer than [count] unless they would be too small to see. */
private class AtLeast(private val count: Int, private val min: Dp) : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        fun fits(size: Dp) = (availableSize + spacing) / (size.roundToPx() + spacing)
        val n = fits(min).coerceAtLeast(count).coerceAtMost(fits(48.dp)).coerceAtLeast(1)
        val room = availableSize - spacing * (n - 1)
        return List(n) { room / n + if (it < room % n) 1 else 0 }
    }
}

private val Thumbs = AtLeast(3, 112.dp)
private val Covers = AtLeast(2, 160.dp)

private class Album(val name: String, val cover: Int, val count: Int)

private val Albums = listOf(
    Album("Camera", 4, 412), Album("Family", 9, 138), Album("Friends", 2, 96),
    Album("Birthday", 7, 41), Album("Work", 12, 24), Album("Summer 2026", 14, 203),
)

@Composable
private fun PhotoGrid(added: Int, scroll: Boolean, inner: PaddingValues = PaddingValues()) {
    val days = listOf("Today" to List(added) { 1000 + added - it } + (0..5), "Yesterday" to (6..11).toList(), "Sunday" to (12..26).toList())
    LazyVerticalGrid(
        Thumbs, Modifier.fillMaxSize(), contentPadding = inner, userScrollEnabled = scroll,
        horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        days.forEach { (day, photos) ->
            item(day, { GridItemSpan(maxLineSpan) }) { Line(day, Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp), FontWeight.Medium) }
            items(photos, key = { it }) { PersonPhoto(it, Modifier.animateItem().aspectRatio(1f), contentDescription = first(it)) }
        }
    }
}

@Composable
private fun PhotoSearch(scroll: Boolean) = Column {
    val query = rememberTextFieldState()
    val found = Sample.people.indices.filter { first(it).contains(query.text.trim(), ignoreCase = true) }
    TextField(
        query, Modifier.fillMaxWidth().padding(12.dp), placeholder = { Text("Search") }, leadingIcon = { Sym(R.drawable.sym_search) },
        lineLimits = TextFieldLineLimits.SingleLine, shape = TextFieldDefaults.roundedShape, colors = TextFieldDefaults.tonalColors(),
    )
    if (found.isEmpty()) Text("No results", Modifier.padding(28.dp, 12.dp))
    LazyVerticalGrid(
        Thumbs, Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 12.dp + LocalNavBar.current), userScrollEnabled = scroll,
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(found, key = { it }) {
            Column(Modifier.animateItem(), horizontalAlignment = Alignment.CenterHorizontally) {
                PersonPhoto(it, Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape), zoom = 0.75f)
                Line(first(it), Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun AlbumGrid(scroll: Boolean) = LazyVerticalGrid(
    Covers, Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 12.dp + LocalNavBar.current), userScrollEnabled = scroll,
    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
) {
    items(Albums) {
        Column {
            PersonPhoto(it.cover, Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.large))
            Line(it.name, Modifier.padding(start = 4.dp, top = 8.dp), FontWeight.Medium)
            Text("${it.count}", Modifier.padding(start = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FavoriteGrid(scroll: Boolean) = LazyVerticalGrid(
    Covers, Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 12.dp + LocalNavBar.current), userScrollEnabled = scroll,
    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    items(listOf(3, 10, 1, 13, 6, 8, 15, 5)) {
        PersonPhoto(it, Modifier.fillMaxWidth().aspectRatio(0.75f).clip(MaterialTheme.shapes.extraLarge), contentDescription = first(it))
    }
}

/** The four places of a photos app. */
@Composable
private fun PhotosPage(
    at: Int, modifier: Modifier = Modifier, added: Int = 0, scroll: Boolean = false,
    photos: @Composable () -> Unit = { PhotoGrid(added, scroll, PaddingValues(bottom = LocalNavBar.current)) },
) = Turn(at, modifier) {
    when (it) {
        0 -> photos()
        1 -> PhotoSearch(scroll)
        2 -> AlbumGrid(scroll)
        else -> FavoriteGrid(scroll)
    }
}

// Mail app

private class Letter(val who: Int, val subject: String, val time: String, val text: String = "", val from: String? = null)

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

/** The picture of a sender who has none. */
@Composable
private fun Unknown() = Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape), Alignment.Center) {
    Sym(R.drawable.sym_person_fill, tint = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** The mail in one folder. As much of it as fits, unless it may [scroll]. */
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

// Chats, calls and people

private val Messages = listOf("See you at 6", "Thanks", "I sent the file", "Call me later")

private class Ring(val who: Int, val kind: String, val time: String)

private val Rings = listOf(Ring(4, "Missed", "14:20"), Ring(1, "Outgoing", "11:05"), Ring(6, "Incoming", "09:48"), Ring(2, "Missed", "Yesterday"))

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

@Composable
private fun ChatsPage(at: Int) = when (at) {
    0 -> Column {
        Messages.forEachIndexed { i, text ->
            ListItem(
                leadingContent = { Face(i) }, supportingContent = { Line(text) }, trailingContent = { Text(Inbox[i].time) },
            ) { Line(first(i), weight = if (i < 2) FontWeight.Bold else null) }
        }
    }
    1 -> CallRows(Rings)
    else -> Column {
        repeat(4) { i -> ListItem(leadingContent = { Face(i + 7) }, trailingContent = { Act(R.drawable.sym_call, "Call") }) { Line(first(i + 7)) } }
    }
}

// Files and settings

private class Doc(val name: String, val megabytes: Double) {
    val size = if (megabytes >= 1000) "%.1f GB".format(Locale.ROOT, megabytes / 1000) else "%.1f MB".format(Locale.ROOT, megabytes)
}

private class FileKind(val label: String, val icon: Int, val files: List<Doc>)

private val Kinds = listOf(
    FileKind("Images", R.drawable.sym_image, listOf(Doc("IMG_2041.jpg", 3.2), Doc("IMG_2038.jpg", 2.9), Doc("Scan 14.png", 1.1))),
    FileKind("Videos", R.drawable.sym_movie, listOf(Doc("VID_0312.mp4", 1240.0), Doc("VID_0309.mp4", 310.5), Doc("Screen recording.mp4", 48.2))),
    FileKind("Audio", R.drawable.sym_music_note, listOf(Doc("Recording 7.m4a", 12.4), Doc("Recording 6.m4a", 8.1), Doc("Voicemail.m4a", 0.9))),
    FileKind("Documents", R.drawable.sym_description, listOf(Doc("Contract.pdf", 0.8), Doc("Invoice November.pdf", 0.2), Doc("Budget.xlsx", 0.4))),
    FileKind("Archives", R.drawable.sym_folder_zip, emptyList()),
    FileKind("Apps", R.drawable.sym_android, listOf(Doc("calculator.apk", 6.3), Doc("notes.apk", 14.7), Doc("camera.apk", 38.0))),
)

private val Files = Kinds.flatMap { kind -> kind.files.map { kind to it } }

@Composable
private fun FileRow(icon: Int, file: Doc, modifier: Modifier = Modifier) =
    ListItem(modifier, leadingContent = { Sym(icon) }, supportingContent = { Text(file.size) }) { Line(file.name) }

private val Settings = listOf(
    Triple(R.drawable.sym_wifi, "Network", "Wi-Fi on"),
    Triple(R.drawable.sym_bluetooth, "Connected devices", "Bluetooth on"),
    Triple(R.drawable.sym_apps, "Apps", "48 installed"),
    Triple(R.drawable.sym_notifications, "Notifications", "On"),
    Triple(R.drawable.sym_battery_android_full, "Battery", "82%"),
    Triple(R.drawable.sym_storage, "Storage", "66% used"),
    Triple(R.drawable.sym_volume_up, "Sound", "Volume 60%"),
    Triple(R.drawable.sym_light_mode, "Display", "Dark theme off"),
    Triple(R.drawable.sym_lock, "Security", "Screen lock on"),
    Triple(R.drawable.sym_location_on, "Location", "On"),
    Triple(R.drawable.sym_person, "Accounts", "2 accounts"),
    Triple(R.drawable.sym_language, "Language", "English"),
    Triple(R.drawable.sym_info, "About phone", "Android 17"),
)

private val Usage = listOf(
    Triple(R.drawable.sym_image, "Photos", "31 GB"), Triple(R.drawable.sym_apps, "Apps", "24 GB"),
    Triple(R.drawable.sym_movie, "Videos", "13 GB"), Triple(R.drawable.sym_android, "System", "11 GB"),
    Triple(R.drawable.sym_music_note, "Audio", "4 GB"), Triple(R.drawable.sym_description, "Documents", "1 GB"),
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

// Top app bar

/** A screen with one bar over it. */
@Composable
private fun UnderBar(behavior: TopAppBarScrollBehavior, bar: @Composable () -> Unit, body: @Composable (PaddingValues) -> Unit) =
    Scaffold(Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection), topBar = bar) { body(it) }

@Composable
private fun Rows(inner: PaddingValues, content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = inner, content = content)

private val TopBars = element(
    name = "Top app bar",
    icon = R.drawable.sym_toolbar,
    wide = true,
    keywords = "header toolbar title collapsing large medium center",
    tile = {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
        LaunchedEffect(on) {
            val s = behavior.state
            // Before the bar has been measured the limit is a placeholder of about minus infinity.
            if (s.heightOffsetLimit < -10_000f) return@LaunchedEffect
            s.contentOffset = if (on) -200f else 0f
            animate(s.heightOffset, if (on) s.heightOffsetLimit else 0f, animationSpec = motion) { v, _ -> s.heightOffset = v }
        }
        Column(Modifier.fillMaxSize()) {
            MediumFlexibleTopAppBar(
                title = { Line("Inbox") },
                navigationIcon = { IconButton({}) { Sym(R.drawable.sym_menu) } },
                actions = { IconButton({}) { Sym(R.drawable.sym_search) } },
                scrollBehavior = behavior,
            )
            Column(Modifier.fillMaxWidth().weight(1f).clipToBounds()) { repeat(2) { SmallRow(it, Inbox[it].subject) } }
        }
    },
) {
    screen("TopAppBar", "enterAlwaysScrollBehavior", ownBar = true) {
        val behavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        UnderBar(behavior, {
            TopAppBar(
                title = { Line("Photos") }, subtitle = { Line("412 items") }, navigationIcon = { BackButton() },
                actions = { Act(R.drawable.sym_search, "Search"); MoreButton("Select", "Sort by", "Settings") }, scrollBehavior = behavior,
            )
        }) { PhotoGrid(0, scroll = true, it) }
    }
    screen("CenterAlignedTopAppBar", "pinnedScrollBehavior", ownBar = true) {
        val behavior = TopAppBarDefaults.pinnedScrollBehavior()
        UnderBar(behavior, {
            CenterAlignedTopAppBar(
                title = { Line("Settings") }, navigationIcon = { BackButton() }, actions = { Act(R.drawable.sym_search, "Search") }, scrollBehavior = behavior,
            )
        }) { inner ->
            Rows(inner) {
                items(Settings) { (icon, title, value) -> ListItem(leadingContent = { Sym(icon) }, supportingContent = { Text(value) }) { Line(title) } }
            }
        }
    }
    extraScreen("MediumTopAppBar", "exitUntilCollapsedScrollBehavior", ownBar = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, {
            MediumTopAppBar(
                title = { Line("Storage") }, navigationIcon = { BackButton() }, actions = { MoreButton("Refresh", "Clear cache") }, scrollBehavior = behavior,
            )
        }) { inner ->
            Rows(inner) {
                item {
                    Column(Modifier.padding(16.dp, 8.dp, 16.dp, 16.dp), Arrangement.spacedBy(12.dp)) {
                        Text("84 GB of 128 GB used", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator({ 84f / 128f }, Modifier.fillMaxWidth())
                    }
                }
                items(Usage) { (icon, title, size) -> ListItem(leadingContent = { Sym(icon) }, trailingContent = { Text(size) }) { Line(title) } }
                item { Text("Large files", Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp), style = MaterialTheme.typography.titleMedium) }
                items(Files.sortedByDescending { it.second.megabytes }.take(6)) { (kind, file) -> FileRow(kind.icon, file) }
            }
        }
    }
    extraScreen("LargeTopAppBar", "exitUntilCollapsedScrollBehavior", ownBar = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, {
            LargeTopAppBar(
                title = { Line("Contacts") }, navigationIcon = { BackButton() },
                actions = { Act(R.drawable.sym_search, "Search"); Act(R.drawable.sym_person_add, "Add contact") }, scrollBehavior = behavior,
            )
        }) { inner ->
            Rows(inner) { items(Sample.people.indices.sortedBy { first(it) }) { ListItem(leadingContent = { Face(it) }) { Line(first(it)) } } }
        }
    }
    screen("MediumFlexibleTopAppBar", "titleHorizontalAlignment", ownBar = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        var bySize by remember { mutableStateOf(false) }
        val files = if (bySize) Files.sortedByDescending { it.second.megabytes } else Files.sortedBy { it.second.name.lowercase() }
        UnderBar(behavior, {
            MediumFlexibleTopAppBar(
                title = { Line("Downloads") }, subtitle = { Line("${Files.size} files") }, navigationIcon = { BackButton() },
                actions = { Act(R.drawable.sym_sort, if (bySize) "Sort by name" else "Sort by size") { bySize = !bySize } },
                titleHorizontalAlignment = Alignment.CenterHorizontally, scrollBehavior = behavior,
            )
        }) { inner ->
            Rows(inner) { items(files, key = { it.second.name }) { (kind, file) -> FileRow(kind.icon, file, Modifier.animateItem()) } }
        }
    }
    screen("LargeFlexibleTopAppBar", "topAppBarColors", ownBar = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        val unread = remember { mutableStateListOf(0, 1, 3) }
        val c = MaterialTheme.colorScheme
        val ink = lerp(c.onPrimaryContainer, c.onPrimary, behavior.state.collapsedFraction.coerceIn(0f, 1f))
        UnderBar(behavior, {
            LargeFlexibleTopAppBar(
                title = { Line("Inbox") }, subtitle = { Line("${unread.size} unread") }, navigationIcon = { BackButton() },
                actions = { Act(R.drawable.sym_search, "Search"); MoreButton("Select", "Sort by", "Settings") }, scrollBehavior = behavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.primaryContainer, scrolledContainerColor = c.primary,
                    navigationIconContentColor = ink,
                    titleContentColor = ink,
                    subtitleContentColor = ink,
                    actionIconContentColor = ink,
                ),
            )
        }) { inner ->
            Rows(inner) {
                items(Inbox.size) { i ->
                    val weight = if (i in unread) FontWeight.Bold else null
                    ListItem(
                        onClick = { if (!unread.remove(i)) unread.add(i) },
                        leadingContent = { Face(Inbox[i].who) }, trailingContent = { Text(Inbox[i].time) },
                        supportingContent = { Line(Inbox[i].subject, weight = weight) },
                    ) { Line(first(Inbox[i].who), weight = weight) }
                }
            }
        }
    }
    extraScreen("TwoRowsTopAppBar", ownBar = true) {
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
}

// Bottom app bar

private val Shopping = listOf(
    "Milk", "Eggs", "Bread", "Butter", "Cheese", "Rice", "Pasta", "Tomatoes", "Onions", "Potatoes",
    "Carrots", "Apples", "Bananas", "Coffee", "Sugar", "Flour", "Olive oil", "Soap", "Toothpaste", "Paper towels",
)

private val BottomBars = element(
    name = "Bottom app bar",
    icon = R.drawable.sym_bottom_app_bar,
    wide = true,
    keywords = "toolbar footer actions docked",
    tile = {
        Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            Row(Modifier.fillMaxSize().padding(16.dp, 12.dp, 16.dp, 92.dp), Arrangement.spacedBy(8.dp)) {
                repeat(5) { PersonPhoto(it + 5, Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.medium), zoom = 0.5f) }
            }
            BottomAppBar(
                actions = {
                    IconButton({}) { Sym(R.drawable.sym_share) }
                    IconToggleButton(on, {}) { Sym(if (on) R.drawable.sym_favorite_fill else R.drawable.sym_favorite) }
                    IconButton({}) { Sym(R.drawable.sym_delete) }
                },
                floatingActionButton = { FloatingActionButton({}, elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()) { Sym(R.drawable.sym_edit) } },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    },
) {
    screen("BottomAppBar", "exitAlwaysScrollBehavior", ownBar = true) {
        val behavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
        var at by remember { mutableIntStateOf(0) }
        val name = "IMG_${2041 + at}.jpg"
        Scaffold(
            Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection),
            topBar = { TopAppBar({ Line(name) }, navigationIcon = { BackButton() }) },
            bottomBar = {
                BottomAppBar(
                    actions = {
                        Act(R.drawable.sym_share, "Share")
                        key(at) { MarkButton(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite") }
                        Act(R.drawable.sym_delete, "Delete") { at++ }
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            {}, containerColor = BottomAppBarDefaults.bottomAppBarFabColor,
                            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                        ) { Sym(R.drawable.sym_edit, description = "Edit") }
                    },
                    scrollBehavior = behavior,
                )
            },
        ) { inner ->
            Rows(inner) {
                item { PersonPhoto(at, Modifier.fillMaxWidth().height(420.dp), contentDescription = first(at)) }
                item { ListItem(leadingContent = { Face(at) }) { Line(first(at)) } }
                item { ListItem(leadingContent = { Sym(R.drawable.sym_calendar_month) }, supportingContent = { Text("14:32") }) { Line("December 20, 2026") } }
                item { ListItem(leadingContent = { Sym(R.drawable.sym_image) }, supportingContent = { Text("3.2 MB, 4080 x 3072") }) { Line(name) } }
                item { ListItem(leadingContent = { Sym(R.drawable.sym_photo_camera) }, supportingContent = { Text("ISO 64, 6.9 mm") }) { Line("f/1.9, 1/120 s") } }
                item { ListItem(leadingContent = { Sym(R.drawable.sym_photo_album) }, supportingContent = { Text("138 items") }) { Line("Family") } }
                item {
                    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                        (1..3).forEach { i ->
                            PersonPhoto(
                                at + i, Modifier.weight(1f).height(120.dp).clip(MaterialTheme.shapes.large).clickable { at += i }, contentDescription = first(at + i),
                            )
                        }
                    }
                }
            }
        }
    }
    screen("FlexibleBottomAppBar", "exitAlwaysScrollBehavior", ownBar = true) {
        val behavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
        var left by remember { mutableStateOf(Shopping) }
        var done by remember { mutableStateOf(setOf("Eggs", "Coffee")) }
        var removed by remember { mutableStateOf(emptyList<String>()) }
        Scaffold(
            Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection),
            topBar = { TopAppBar({ Line("Shopping list") }, navigationIcon = { BackButton() }) },
            bottomBar = {
                FlexibleBottomAppBar(scrollBehavior = behavior) {
                    MarkButton(R.drawable.sym_push_pin, R.drawable.sym_push_pin_fill, "Pin")
                    Act(R.drawable.sym_share, "Share")
                    FilledIconButton(
                        { done = if (done.containsAll(left)) emptySet() else left.toSet() }, IconButtonDefaults.shapes(),
                        Modifier.size(IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
                    ) { Sym(R.drawable.sym_done_all, description = "Check all") }
                    Act(R.drawable.sym_undo, "Undo", enabled = removed.isNotEmpty()) { left = Shopping.filter { it in left || it in removed }; removed = emptyList() }
                    Act(R.drawable.sym_delete_sweep, "Delete checked", enabled = left.any { it in done }) { removed = left.filter { it in done }; left = left - removed.toSet() }
                }
            },
        ) { inner ->
            Rows(inner) {
                items(left, key = { it }) { thing ->
                    val checked = thing in done
                    ListItem(
                        checked = checked, onCheckedChange = { done = if (it) done + thing else done - thing }, modifier = Modifier.animateItem(),
                        leadingContent = { Checkbox(checked, null) },
                    ) { Text(thing, textDecoration = if (checked) TextDecoration.LineThrough else null) }
                }
            }
        }
    }
    extra("BottomAppBarDefaults.FlexibleHorizontalArrangement", "FlexibleFixedHorizontalArrangement", "FlexibleBottomAppBar", bleed = true) {
        var way by remember { mutableIntStateOf(0) }
        val ways = listOf(
            "Between" to BottomAppBarDefaults.FlexibleHorizontalArrangement, "Around" to Arrangement.SpaceAround,
            "Evenly" to Arrangement.SpaceEvenly, "Fixed" to BottomAppBarDefaults.FlexibleFixedHorizontalArrangement,
        )
        val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Choices(ways.map { it.first }, way) { way = it }
            LookaheadScope {
                val c = MaterialTheme.colorScheme
                val slide = Modifier.animateBounds(this, boundsTransform = { _, _ -> motion })
                FlexibleBottomAppBar(
                    containerColor = c.secondaryContainer, contentColor = c.onSecondaryContainer,
                    horizontalArrangement = ways[way].second, windowInsets = WindowInsets(0),
                ) {
                    Act(R.drawable.sym_share, "Share", slide)
                    Act(R.drawable.sym_edit, "Edit", slide)
                    MarkButton(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite", slide)
                    Act(R.drawable.sym_delete, "Delete", slide)
                }
            }
        }
    }
}

// App bar row

private val Styles = listOf(
    R.drawable.sym_format_bold to "Bold", R.drawable.sym_format_italic to "Italic", R.drawable.sym_format_underlined to "Underline",
    R.drawable.sym_strikethrough_s to "Strikethrough", R.drawable.sym_format_ink_highlighter to "Highlight",
)

@Composable
private fun rememberStyles() = remember { mutableStateListOf(true, false, false, false, false) }

private fun AppBarScope.styles(on: MutableList<Boolean>) {
    Styles.forEachIndexed { i, (icon, label) -> toggleableItem(on[i], { on[i] = it }, { Sym(icon) }, label) }
    clickableItem({ on.indices.forEach { on[it] = false } }, { Sym(R.drawable.sym_format_clear) }, "Clear formatting", enabled = on.any { it })
}

/** The line of text that the actions change. */
@Composable
private fun Styled(on: List<Boolean>, style: TextStyle = MaterialTheme.typography.titleLarge) {
    val c = MaterialTheme.colorScheme
    Text(
        "Meeting at 3 pm",
        style = style.copy(
            fontWeight = if (on[0]) FontWeight.Bold else FontWeight.Normal,
            fontStyle = if (on[1]) FontStyle.Italic else FontStyle.Normal,
            textDecoration = TextDecoration.combine(listOfNotNull(TextDecoration.Underline.takeIf { on[2] }, TextDecoration.LineThrough.takeIf { on[3] })),
            background = if (on[4]) c.tertiaryContainer else Color.Unspecified,
            color = if (on[4]) c.onTertiaryContainer else c.onSurface,
        ),
        maxLines = 1,
    )
}

private val BarRows = element(
    name = "App bar row",
    icon = R.drawable.sym_more_horiz,
    keywords = "overflow menu actions adaptive column",
    tile = {
        val styles = rememberStyles()
        val width by animateDpAsState(if (on) 104.dp else 152.dp, MaterialTheme.motionScheme.slowSpatialSpec(), label = "width")
        Stack(gap = 12.dp) {
            Styled(styles, MaterialTheme.typography.titleMedium)
            Surface(Modifier.width(width), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                AppBarRow(Modifier.padding(4.dp)) { styles(styles) }
            }
        }
    },
) {
    specimen("AppBarRow", "clickableItem", "toggleableItem") {
        val styles = rememberStyles()
        Stack {
            Styled(styles)
            BoxWithConstraints(Modifier.fillMaxWidth(), Alignment.CenterStart) {
                val most = minOf(maxWidth - 48.dp, 320.dp)
                val density = LocalDensity.current
                var width by remember(most) { mutableStateOf(most * 0.7f) }
                val touch = remember { MutableInteractionSource() }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.width(width), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                        AppBarRow(Modifier.padding(8.dp)) { styles(styles) }
                    }
                    Box(
                        Modifier.size(48.dp, 64.dp).keepsTouch().draggable(
                            rememberDraggableState { by -> width = (width + with(density) { by.toDp() }).coerceIn(112.dp, most) },
                            Orientation.Horizontal, interactionSource = touch,
                        ),
                        Alignment.Center,
                    ) { VerticalDragHandle(interactionSource = touch) }
                }
            }
        }
    }
    extra("maxItemCount", "AppBarRow") {
        val styles = rememberStyles()
        var most by remember { mutableIntStateOf(1) }
        Stack {
            Styled(styles)
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.tertiaryContainer) {
                AppBarRow(Modifier.padding(8.dp), maxItemCount = most + 2) { styles(styles) }
            }
            Choices(listOf("2", "3", "4", "5"), most) { most = it }
        }
    }
    extra("AppBarOverflowIndicator", "AppBarMenuState", "AppBarRow") {
        val styles = rememberStyles()
        Stack {
            Styled(styles)
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                AppBarRow(
                    Modifier.padding(8.dp), maxItemCount = 4,
                    overflowIndicator = {
                        AppBarOverflowIndicator(it, shape = MaterialShapes.Cookie9Sided.toShape(), colors = IconButtonDefaults.filledIconButtonColors())
                    },
                ) { styles(styles) }
            }
        }
    }
    specimen("AppBarColumn", "AppBarColumnScope") {
        val styles = rememberStyles()
        var tall by remember { mutableIntStateOf(1) }
        val height by animateDpAsState(listOf(112.dp, 208.dp, 304.dp)[tall], MaterialTheme.motionScheme.defaultSpatialSpec(), label = "height")
        Stack {
            Row(Modifier.height(312.dp), Arrangement.spacedBy(24.dp)) {
                Surface(Modifier.width(64.dp).height(height), CircleShape, MaterialTheme.colorScheme.primaryContainer) {
                    AppBarColumn(Modifier.padding(8.dp)) { styles(styles) }
                }
                Box(Modifier.padding(top = 16.dp)) { Styled(styles) }
            }
            Choices(listOf("Short", "Medium", "Tall"), tall) { tall = it }
        }
    }
}

// Tab

private class Section(val name: String, vararg val stories: String)

private val News = listOf(
    Section("Top stories", "Parliament passes next year's budget", "Storm expected on the west coast", "Train fares to rise in January"),
    Section("World", "Leaders meet for climate talks", "Border crossing reopens after repairs", "Two countries sign trade agreement"),
    Section("Business", "Central bank keeps rate unchanged", "Oil price falls for third week", "Retail sales up 2 percent"),
    Section("Technology", "New chip plant to open in 2028", "Browser update fixes security flaw", "Phone sales fall for second year"),
    Section("Sports", "Home team wins 2 to 1", "Marathon route announced", "Coach to leave after the season"),
    Section("Science", "Probe enters orbit around Mars", "Study links sleep to memory", "New species of frog found"),
    Section("Health", "Flu season starts early", "Hospitals to hire 500 nurses", "Shorter wait for eye tests"),
)

/** One page per tab, moved by the tabs or by a sideways drag. */
@Composable
private fun Pages(pager: PagerState, height: Dp, page: @Composable (Int) -> Unit) =
    HorizontalPager(pager, Modifier.fillMaxWidth().height(height * LocalDensity.current.fontScale.coerceAtLeast(1f)), verticalAlignment = Alignment.Top) { page(it) }

private class Way(val label: String, val icon: Int, val fill: Int, val time: String, val distance: String)

private val Ways = listOf(
    Way("Drive", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill, "24 min", "18 km"),
    Way("Transit", R.drawable.sym_train, R.drawable.sym_train_fill, "31 min", "1 change"),
    Way("Bike", R.drawable.sym_directions_bike, R.drawable.sym_directions_bike, "58 min", "16 km"),
    Way("Walk", R.drawable.sym_directions_walk, R.drawable.sym_directions_walk, "3 h 10 min", "15 km"),
)

private val Tabs = element(
    name = "Tab",
    icon = R.drawable.sym_tabs,
    wide = true,
    keywords = "tabs pager indicator swipe",
    tile = {
        val at = beat % 3
        Column(Modifier.fillMaxSize()) {
            PrimaryTabRow(at, containerColor = Color.Transparent) {
                repeat(3) { i -> Tab(at == i, {}, text = { Text(ChatSpots[i].label, maxLines = 1) }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            AnimatedContent(
                at, Modifier.weight(1f).clipToBounds(), label = "page",
                transitionSpec = { slideInHorizontally { if (targetState > initialState) it else -it } togetherWith slideOutHorizontally { if (targetState > initialState) -it else it } },
            ) { page ->
                Column(Modifier.fillMaxSize().padding(top = 6.dp)) {
                    repeat(2) { i ->
                        when (page) {
                            0 -> SmallRow(i, Messages[i])
                            1 -> SmallRow(Rings[i].who, "${Rings[i].kind}, ${Rings[i].time}")
                            else -> SmallRow(i + 7, "555 01${42 + i}")
                        }
                    }
                }
            }
        }
    },
) {
    specimen("PrimaryTabRow", "Tab", bleed = true) {
        val pager = rememberPagerState { 3 }
        val scope = rememberCoroutineScope()
        Column {
            PrimaryTabRow(pager.targetPage) {
                repeat(3) { i ->
                    val selected = pager.targetPage == i
                    Tab(
                        selected, { scope.launch { pager.animateScrollToPage(i) } },
                        text = { Line(ChatSpots[i].label) }, icon = { SpotIcon(ChatSpots[i], selected, badge = true) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pages(pager, 296.dp) { ChatsPage(it) }
        }
    }
    specimen("SecondaryTabRow", "Tab", bleed = true) {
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
    specimen("LeadingIconTab", "SecondaryTabRow", bleed = true) {
        var at by remember { mutableIntStateOf(0) }
        val shown = listOf(0, 2)
        Column {
            SecondaryTabRow(at) {
                shown.forEachIndexed { i, spot ->
                    LeadingIconTab(
                        at == i, { at = i }, { Text(PhotoSpots[spot].label, maxLines = 1) }, { SpotIcon(PhotoSpots[spot], at == i) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            PhotosPage(shown[at], Modifier.height(280.dp))
        }
    }
    specimen("PrimaryScrollableTabRow", "HorizontalPager", bleed = true) {
        val pager = rememberPagerState { News.size }
        val scope = rememberCoroutineScope()
        Column {
            PrimaryScrollableTabRow(pager.targetPage, edgePadding = 12.dp) {
                News.forEachIndexed { i, section ->
                    Tab(
                        pager.targetPage == i, { scope.launch { pager.animateScrollToPage(i) } }, text = { Text(section.name, maxLines = 1) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pages(pager, 276.dp) { page ->
                Column {
                    News[page].stories.forEachIndexed { i, story ->
                        ListItem(overlineContent = { Text("${page + i * 2 + 1} h ago") }) { Text(story, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
    }
    extra("SecondaryScrollableTabRow", bleed = true) {
        var at by remember { mutableIntStateOf(1) }
        Column {
            SecondaryScrollableTabRow(at, edgePadding = 12.dp) {
                Kinds.forEachIndexed { i, kind ->
                    Tab(
                        at == i, { at = i }, enabled = kind.files.isNotEmpty(), text = { Text(kind.label, maxLines = 1) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Turn(at, Modifier.height(224.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))) { i ->
                Column { Kinds[i].files.forEach { FileRow(Kinds[i].icon, it) } }
            }
        }
    }
    extra("tabIndicatorOffset", "TabRowDefaults.PrimaryIndicator", "PrimaryTabRow") {
        var at by remember { mutableIntStateOf(0) }
        val c = MaterialTheme.colorScheme
        Stack {
            PrimaryTabRow(
                at, Modifier.widthIn(max = 440.dp).clip(CircleShape), containerColor = c.surfaceContainerHighest, divider = {},
                indicator = {
                    Box(Modifier.tabIndicatorOffset(at).fillMaxHeight().padding(4.dp).zIndex(-1f).background(c.primary, CircleShape))
                },
            ) {
                Ways.forEachIndexed { i, way ->
                    Tab(at == i, { at = i }, Modifier.clip(CircleShape), selectedContentColor = c.onPrimary, unselectedContentColor = c.onSurfaceVariant) {
                        Box(Modifier.height(56.dp), Alignment.Center) { Sym(if (at == i) way.fill else way.icon, description = way.label) }
                    }
                }
            }
            Text(Ways[at].time, style = MaterialTheme.typography.headlineMediumEmphasized)
            Text(Ways[at].distance, color = c.onSurfaceVariant)
        }
    }
}

val BarElements = listOf(TopBars, BottomBars, BarRows, Tabs)

// Navigation bar

private val NavBars = element(
    name = "Navigation bar",
    icon = R.drawable.sym_bottom_navigation,
    wide = true,
    keywords = "bottom navigation tabs destinations badge",
    tile = {
        val at = beat % 4
        Column(Modifier.fillMaxSize()) {
            Turn(at, Modifier.weight(1f)) { page ->
                Row(Modifier.fillMaxSize().padding(12.dp), Arrangement.spacedBy(if (page == 0) 3.dp else 8.dp), Alignment.CenterVertically) {
                    when (page) {
                        0 -> repeat(5) { PersonPhoto(it, Modifier.weight(1f).fillMaxHeight(), zoom = 0.3f) }
                        1 -> repeat(5) { Box(Modifier.weight(1f), Alignment.Center) { Face(it, 48.dp) } }
                        2 -> Albums.take(2).forEach {
                            PersonPhoto(it.cover, Modifier.size(56.dp).clip(MaterialTheme.shapes.large), zoom = 0.3f)
                            Line(it.name, Modifier.weight(1f))
                        }
                        else -> listOf(3, 10, 1).forEach { PersonPhoto(it, Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.large), zoom = 0.3f) }
                    }
                }
            }
            ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                PhotoSpots.forEachIndexed { i, spot -> ShortNavigationBarItem(at == i, {}, { Sym(if (at == i) spot.fill else spot.icon) }, { Text(spot.label, maxLines = 1) }) }
            }
        }
    },
) {
    specimen("ShortNavigationBar", "ShortNavigationBarItem", "NavigationItemIconPosition.Top", bleed = true) {
        MiniScreen(480.dp) {
            var at by remember { mutableIntStateOf(0) }
            Scaffold(bottomBar = {
                ShortNavigationBar {
                    PhotoSpots.forEachIndexed { i, spot -> ShortNavigationBarItem(at == i, { at = i }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }) }
                }
            }) { inner -> PhotosPage(at, Modifier.padding(inner)) }
        }
    }
    specimen("NavigationItemIconPosition.Start", "ShortNavigationBarArrangement.Centered", "ShortNavigationBar", bleed = true) {
        MiniScreen(364.dp) {
            var at by remember { mutableIntStateOf(0) }
            Scaffold(bottomBar = {
                ShortNavigationBar(arrangement = ShortNavigationBarArrangement.Centered) {
                    ChatSpots.forEachIndexed { i, spot ->
                        ShortNavigationBarItem(
                            at == i, { at = i }, { SpotIcon(spot, at == i, badge = true) }, { Text(spot.label, maxLines = 1) },
                            iconPosition = NavigationItemIconPosition.Start,
                        )
                    }
                }
            }) { inner -> Turn(at, Modifier.padding(inner)) { ChatsPage(it) } }
        }
    }
    extra("ShortNavigationBarItemDefaults.colors", "ShortNavigationBar", bleed = true) {
        var at by remember { mutableIntStateOf(1) }
        val c = MaterialTheme.colorScheme
        Column {
            Turn(at, Modifier.height(160.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(listOf("07:00", "16:24", "05:00", "00:00.0", "22:30")[it], color = c.tertiary, style = MaterialTheme.typography.displayLarge, maxLines = 1)
                }
            }
            ShortNavigationBar(containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer) {
                ClockSpots.forEachIndexed { i, spot ->
                    ShortNavigationBarItem(
                        at == i, { at = i }, { SpotIcon(spot, at == i) }, null, Modifier.semantics { contentDescription = spot.label },
                        colors = ShortNavigationBarItemDefaults.colors(
                            selectedIconColor = c.onTertiary, selectedIndicatorColor = c.tertiary, unselectedIconColor = c.onTertiaryContainer,
                        ),
                    )
                }
            }
        }
    }
    extra("NavigationBar", "NavigationBarItem", "alwaysShowLabel", bleed = true) {
        var at by remember { mutableIntStateOf(1) }
        var some by remember { mutableIntStateOf(0) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Choices(listOf("All labels", "Selected label"), some) { some = it }
            MiniScreen(392.dp) {
                Scaffold(bottomBar = {
                    NavigationBar {
                        MailSpots.take(4).forEachIndexed { i, spot ->
                            NavigationBarItem(
                                at == i, { at = i }, { SpotIcon(spot, at == i, badge = i == 0) },
                                label = { Text(spot.label, maxLines = 1) }, alwaysShowLabel = some == 0,
                            )
                        }
                    }
                }) { inner -> MailPage(at, Modifier.padding(inner)) }
            }
        }
    }
}

// Navigation rail

@Composable
private fun RailHeader(expanded: Boolean, onToggle: () -> Unit, onUpload: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    IconButton(onToggle, IconButtonDefaults.shapes(), Modifier.padding(start = 24.dp)) {
        Sym(if (expanded) R.drawable.sym_menu_open else R.drawable.sym_menu, description = if (expanded) "Collapse" else "Expand")
    }
    ExtendedFloatingActionButton(
        text = { Text("Upload", maxLines = 1) }, icon = { Sym(R.drawable.sym_upload, description = "Upload") },
        onClick = onUpload, modifier = Modifier.padding(start = 20.dp), expanded = expanded,
    )
}

private val RailPadding = PaddingValues(top = 16.dp, bottom = 12.dp)

@Composable
private fun MenuButton(onMenu: () -> Unit) = Act(R.drawable.sym_menu, "Menu", onClick = onMenu)

private val Rails = element(
    name = "Navigation rail",
    icon = R.drawable.sym_side_navigation,
    keywords = "side bar destinations tablet expand collapse",
    tile = {
        val state = rememberWideNavigationRailState()
        LaunchedEffect(on) { if (on) state.expand() else state.collapse() }
        Small(272.dp, 220.dp, 0.6f) {
            Row {
                val at = beat / 2 % 3
                WideNavigationRail(
                    state = state, contentPadding = PaddingValues(vertical = 8.dp),
                    colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    PhotoSpots.filterIndexed { i, _ -> i != 1 }.forEachIndexed { i, spot ->
                        WideNavigationRailItem(at == i, {}, { Sym(if (at == i) spot.fill else spot.icon) }, { Text(spot.label, maxLines = 1) }, on)
                    }
                }
                PhotosPage(if (at == 0) 0 else at + 1, Modifier.weight(1f))
            }
        }
    },
) {
    specimen("WideNavigationRail", "WideNavigationRailItem", "rememberWideNavigationRailState", bleed = true) {
        MiniScreen(520.dp) {
            var at by remember { mutableIntStateOf(0) }
            var added by remember { mutableIntStateOf(0) }
            val state = rememberWideNavigationRailState()
            val scope = rememberCoroutineScope()
            val open = state.targetValue == WideNavigationRailValue.Expanded
            Row {
                WideNavigationRail(
                    state = state, contentPadding = RailPadding,
                    header = { RailHeader(open, { scope.launch { state.toggle() } }) { added++; at = 0 } },
                ) {
                    PhotoSpots.forEachIndexed { i, spot ->
                        WideNavigationRailItem(at == i, { at = i }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }, open)
                    }
                }
                PhotosPage(at, Modifier.weight(1f), added)
            }
        }
    }
    screen("ModalWideNavigationRail", "ModalWideNavigationRailProperties") {
        var at by remember { mutableIntStateOf(2) }
        var added by remember { mutableIntStateOf(0) }
        val state = rememberWideNavigationRailState()
        val scope = rememberCoroutineScope()
        val open = state.targetValue == WideNavigationRailValue.Expanded
        Row(Modifier.fillMaxSize()) {
            ModalWideNavigationRail(
                state = state, contentPadding = RailPadding,
                header = { RailHeader(open, { scope.launch { state.toggle() } }) { added++; at = 0; scope.launch { state.collapse() } } },
            ) {
                PhotoSpots.forEachIndexed { i, spot ->
                    WideNavigationRailItem(at == i, { at = i; scope.launch { state.collapse() } }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }, open)
                }
            }
            PhotosPage(at, Modifier.weight(1f), added, scroll = true)
        }
    }
    extraScreen("hideOnCollapse", "ModalWideNavigationRail", ownBar = true) {
        var at by remember { mutableIntStateOf(0) }
        val state = rememberWideNavigationRailState()
        val scope = rememberCoroutineScope()
        ModalWideNavigationRail(state = state, hideOnCollapse = true) {
            MailSpots.forEachIndexed { i, spot ->
                WideNavigationRailItem(
                    at == i, { at = i; scope.launch { state.collapse() } }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }, true,
                )
            }
        }
        Scaffold(topBar = {
            TopAppBar({ Line(MailSpots[at].label) }, navigationIcon = { Row { BackButton(); MenuButton { scope.launch { state.expand() } } } })
        }) { inner -> MailPage(at, Modifier.padding(inner), scroll = true) }
    }
    extra("NavigationRail", "NavigationRailItem", bleed = true) {
        MiniScreen(440.dp) {
            var at by remember { mutableIntStateOf(1) }
            Row {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    header = { FloatingActionButton({ at = 3 }, Modifier.padding(vertical = 8.dp)) { Sym(R.drawable.sym_edit, description = "Compose") } },
                ) {
                    MailSpots.take(4).forEachIndexed { i, spot ->
                        NavigationRailItem(at == i, { at = i }, { SpotIcon(spot, at == i, badge = i == 0) }, label = { Text(spot.label, maxLines = 1) })
                    }
                }
                MailPage(at, Modifier.weight(1f))
            }
        }
    }
}

// Navigation drawer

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

@Composable
private fun MailScreen(at: Int, onMenu: () -> Unit) =
    Scaffold(topBar = { TopAppBar({ Line(MailSpots[at].label) }, navigationIcon = { MenuButton(onMenu) }) }) { inner -> MailPage(at, Modifier.padding(inner)) }

private val Drawers = element(
    name = "Navigation drawer",
    icon = R.drawable.sym_left_panel_open,
    keywords = "side menu hamburger sheet",
    tile = {
        val open by animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "open")
        Small(272.dp, 212.dp, 0.62f) {
            val at = beat / 2 % 3
            MailPage(at)
            Scrim(null, onClick = null, alpha = { open })
            ModalDrawerSheet(
                Modifier.width(208.dp).graphicsLayer { translationX = (open - 1f).coerceAtMost(0f) * size.width },
            ) { DrawerItems(at, 3) {} }
        }
    },
) {
    specimen("ModalNavigationDrawer", "ModalDrawerSheet", "NavigationDrawerItem", bleed = true) {
        MiniScreen(520.dp) {
            var at by remember { mutableIntStateOf(0) }
            val state = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            ModalNavigationDrawer(
                drawerContent = {
                    ModalDrawerSheet(state, Modifier.width(280.dp)) { DrawerItems(at, photo = 0) { at = it; scope.launch { state.close() } } }
                },
                drawerState = state,
            ) { MailScreen(at) { scope.launch { state.open() } } }
        }
    }
    specimen("DismissibleNavigationDrawer", "DismissibleDrawerSheet", bleed = true) {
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
    specimen("PermanentNavigationDrawer", "PermanentDrawerSheet", bleed = true) {
        MiniScreen(440.dp) {
            var at by remember { mutableIntStateOf(0) }
            PermanentNavigationDrawer({
                PermanentDrawerSheet(Modifier.width(184.dp), drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer) { DrawerItems(at) { at = it } }
            }) { MailPage(at) }
        }
    }
    extra("NavigationDrawerItemDefaults.colors", "NavigationDrawerItem") {
        var at by remember { mutableIntStateOf(0) }
        val c = MaterialTheme.colorScheme
        Column(Modifier.widthIn(max = 320.dp), Arrangement.spacedBy(4.dp)) {
            MailSpots.take(4).forEachIndexed { i, spot ->
                val corner by animateDpAsState(if (at == i) 28.dp else 12.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
                NavigationDrawerItem(
                    { Text(spot.label) }, at == i, { at = i }, icon = { SpotIcon(spot, at == i) },
                    badge = if (spot.news > 0) ({ Text("${spot.news}") }) else null,
                    shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = c.primary, selectedIconColor = c.onPrimary, selectedTextColor = c.onPrimary, selectedBadgeColor = c.onPrimary,
                        unselectedContainerColor = c.surfaceContainerHigh,
                    ),
                )
            }
        }
    }
}

// Adaptive panes

// The panes follow the space they are given here, not the size of the phone around them.
private val TwoPanes = PaneScaffoldDirective(
    maxHorizontalPartitions = 2, horizontalPartitionSpacerSize = 24.dp,
    maxVerticalPartitions = 1, verticalPartitionSpacerSize = 0.dp,
    defaultPanePreferredWidth = 140.dp, excludedBounds = emptyList(),
)

private val Stacked = TwoPanes.copy(maxHorizontalPartitions = 1, maxVerticalPartitions = 2, verticalPartitionSpacerSize = 0.dp, defaultPanePreferredHeight = 260.dp)

private val Shown = PaneAdaptedValue.Expanded
private val Gone = PaneAdaptedValue.Hidden

@Composable
private fun ThreePaneScaffoldScope.Handle(state: PaneExpansionState) {
    val touch = remember { MutableInteractionSource() }
    VerticalDragHandle(Modifier.paneExpansionDraggable(state, 48.dp, touch), interactionSource = touch)
}

private val Stops = listOf(0.3f, 0.42f, 0.55f, 0.7f).map { PaneExpansionAnchor.Proportion(it) }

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

/** Who sent the open message, and what else they sent. */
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

/** A full screen with its choices at the bottom, clear of the phone's own bar. */
@Composable
private fun OverChoices(labels: List<String>, picked: Int, onPick: (Int) -> Unit, content: @Composable BoxScope.() -> Unit) = Column(
    Modifier.fillMaxSize().padding(bottom = LocalNavBar.current), horizontalAlignment = Alignment.CenterHorizontally,
) {
    CompositionLocalProvider(LocalNavBar provides 0.dp) { Box(Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true, content = content) }
    Choices(labels, picked, onPick = onPick)
}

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

private val SuiteTypes = listOf(
    "Compact" to NavigationSuiteType.ShortNavigationBarCompact, "Medium" to NavigationSuiteType.ShortNavigationBarMedium,
    "Bar" to NavigationSuiteType.NavigationBar, "None" to NavigationSuiteType.None,
    "Collapsed" to NavigationSuiteType.WideNavigationRailCollapsed, "Expanded" to NavigationSuiteType.WideNavigationRailExpanded,
    "Rail" to NavigationSuiteType.NavigationRail,
)

private val Panes = element(
    name = "Adaptive panes",
    icon = R.drawable.sym_view_sidebar,
    wide = true,
    keywords = "foldable tablet list detail split two pane supporting",
    tile = {
        // Drawn by hand: the scaffold's panes and handle crash when the gallery drops a tile whose split still moves.
        val split by animateFloatAsState(if (on) 0.62f else 0.38f, MaterialTheme.motionScheme.slowSpatialSpec(), label = "split")
        val share = split.coerceIn(0.1f, 0.9f)
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(share).fillMaxHeight().padding(start = 12.dp, top = 12.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                repeat(3) { i ->
                    SegmentedListItem(
                        selected = beat / 2 % 3 == i, onClick = {}, shapes = ListItemDefaults.segmentedShapes(i, 3),
                        leadingContent = { Face(i, 28.dp) }, contentPadding = PaddingValues(8.dp, 4.dp),
                    ) { Line(first(i)) }
                }
            }
            Box(Modifier.width(24.dp), Alignment.Center) { VerticalDragHandle() }
            val mail = Inbox[beat / 2 % 3]
            Column(Modifier.weight(1f - share).fillMaxHeight().padding(top = 14.dp, end = 16.dp), Arrangement.spacedBy(6.dp)) {
                Text(mail.subject, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(mail.text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, overflow = TextOverflow.Ellipsis)
            }
        }
    },
) {
    screen("ListDetailPaneScaffold", "VerticalDragHandle", "rememberPaneExpansionState") {
        var at by remember { mutableIntStateOf(0) }
        ListDetailPaneScaffold(
            directive = TwoPanes,
            value = ThreePaneScaffoldValue(Shown, Shown, Gone),
            listPane = { AnimatedPane { MailList(at) { at = it } } },
            detailPane = { AnimatedPane { Message(at) } },
            paneExpansionDragHandle = { Handle(it) },
            paneExpansionState = rememberPaneExpansionState(anchors = Stops, initialAnchoredIndex = 1),
        )
    }
    extraScreen("ThreePaneScaffoldValue", "AnimatedPane", "PaneAdaptedValue") {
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
    screen("SupportingPaneScaffold", "PaneAdaptedValue.Reflowed", "VerticalDragHandle") {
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
    specimen("NavigationSuiteScaffold", "NavigationSuiteType", "NavigationSuiteItem", bleed = true) {
        var type by remember { mutableIntStateOf(0) }
        var at by remember { mutableIntStateOf(0) }
        var added by remember { mutableIntStateOf(0) }
        val kind = SuiteTypes[type].second
        val wide = kind == NavigationSuiteType.WideNavigationRailCollapsed || kind == NavigationSuiteType.WideNavigationRailExpanded
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MiniScreen(480.dp) {
                NavigationSuiteScaffold(
                    navigationItems = {
                        PhotoSpots.forEachIndexed { i, spot ->
                            NavigationSuiteItem(at == i, { at = i }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }, navigationSuiteType = kind)
                        }
                    },
                    navigationSuiteType = kind,
                    primaryActionContent = {
                        FloatingActionButton({ added++; at = 0 }, if (wide) Modifier.padding(start = 20.dp) else Modifier) { Sym(R.drawable.sym_upload, description = "Upload") }
                    },
                ) { PhotosPage(at, added = added) }
            }
            Choices(SuiteTypes.map { it.first }, type, perRow = 4) { type = it }
        }
    }
    extra("NavigationSuiteScaffoldState", "NavigationSuiteScaffold", bleed = true) {
        MiniScreen(440.dp) {
            var at by remember { mutableIntStateOf(3) }
            val state = rememberNavigationSuiteScaffoldState()
            val scope = rememberCoroutineScope()
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    PhotoSpots.forEachIndexed { i, spot -> item(at == i, { at = i }, { SpotIcon(spot, at == i) }, label = { Text(spot.label, maxLines = 1) }) }
                },
                layoutType = NavigationSuiteType.ShortNavigationBarCompact,
                state = state,
            ) {
                val shown = state.targetValue == NavigationSuiteScaffoldValue.Visible
                Box(contentAlignment = Alignment.BottomEnd) {
                    PhotosPage(at)
                    FilledTonalIconButton({ scope.launch { state.toggle() } }, IconButtonDefaults.shapes(), Modifier.padding(24.dp).size(56.dp)) {
                        Sym(if (shown) R.drawable.sym_keyboard_arrow_down else R.drawable.sym_keyboard_arrow_up, description = if (shown) "Hide" else "Show")
                    }
                }
            }
        }
    }
}

val NavigationElements = listOf(NavBars, Rails, Drawers, Panes)

// Floating tab bar

@Composable
private fun PhotoTabs(at: Int, onPick: (Int) -> Unit) =
    PhotoSpots.forEachIndexed { i, spot -> FloatingTab(at == i, { onPick(i) }, spot.label) { SpotIcon(spot, at == i) } }

@Composable
private fun PickPhoto(index: Int, picked: Boolean, onPick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val inset by animateDpAsState(if (picked) 10.dp else 0.dp, motion.fastSpatialSpec(), label = "inset")
    val corner by animateDpAsState(if (picked) 20.dp else 0.dp, motion.fastSpatialSpec(), label = "corner")
    Box(
        Modifier.aspectRatio(1f).background(MaterialTheme.colorScheme.secondaryContainer)
            .toggleable(picked, role = Role.Checkbox) { onPick() },
    ) {
        PersonPhoto(
            index, Modifier.fillMaxSize().padding(inset.coerceAtLeast(0.dp)).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))),
            contentDescription = first(index),
        )
        AnimatedVisibility(picked, Modifier.padding(4.dp), enter = scaleIn(), exit = scaleOut()) {
            Sym(R.drawable.sym_check_circle_fill, Modifier.background(MaterialTheme.colorScheme.surface, CircleShape), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

private val FloatingTabs = element(
    name = "Floating tab bar",
    icon = R.drawable.sym_toolbar,
    wide = true,
    keywords = "bottom navigation pill itadaki badge",
    tile = {
        val at = beat % 4
        Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            Row(Modifier.fillMaxSize(), Arrangement.spacedBy(3.dp)) { repeat(3) { PersonPhoto(it, Modifier.weight(1f).fillMaxHeight(), zoom = 0.3f) } }
            FloatingTabBar(Modifier.padding(12.dp)) { PhotoTabs(at) {} }
        }
    },
) {
    specimen("Four tabs", "Surface", "selectableGroup", bleed = true) {
        MiniScreen(480.dp) {
            var at by remember { mutableIntStateOf(0) }
            FloatingTabBarLayout(tabs = { PhotoTabs(at) { at = it } }) { PhotosPage(at) }
        }
    }
    specimen("Five tabs and badges", "BadgedBox", bleed = true) {
        MiniScreen(400.dp) {
            var at by remember { mutableIntStateOf(1) }
            FloatingTabBarLayout(tabs = {
                MailBarSpots.forEachIndexed { i, spot -> FloatingTab(at == i, { at = i }, spot.label) { SpotIcon(spot, at == i, badge = true) } }
            }) { MailPage(at) }
        }
    }
    screen("Away while selecting", "AnimatedVisibility", "HorizontalFloatingToolbar", ownBar = true) {
        var at by remember { mutableIntStateOf(0) }
        val picked = remember { mutableStateListOf<Int>() }
        val gone = remember { mutableStateListOf<Int>() }
        val liked = remember { mutableStateListOf<Int>() }
        val grid = rememberLazyGridState()
        val selecting = picked.isNotEmpty()
        // Kept while the actions leave, or the heart would empty on the way.
        var allLiked by remember { mutableStateOf(false) }
        if (selecting) allLiked = picked.all { it in liked }
        val motion = MaterialTheme.motionScheme
        Scaffold(topBar = {
            TopAppBar(
                { Text(if (selecting) "${picked.size}" else PhotoSpots[at].label) },
                navigationIcon = { if (selecting) Act(R.drawable.sym_close, "Clear selection") { picked.clear() } else BackButton() },
            )
        }) { inner ->
            Box(Modifier.fillMaxSize().padding(top = inner.calculateTopPadding()).clipToBounds()) {
                // The bar still takes taps on its way out.
                FloatingTabBarLayout(visible = !selecting, tabs = { PhotoTabs(at) { if (!selecting) at = it } }) {
                    PhotosPage(at, scroll = true) { LazyVerticalGrid(
                        Thumbs, Modifier.fillMaxSize(), grid, contentPadding = PaddingValues(bottom = LocalNavBar.current),
                        horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        items((0..39).filter { it !in gone }, key = { it }) {
                            Box(Modifier.animateItem()) { PickPhoto(it, it in picked) { if (!picked.remove(it)) picked += it } }
                        }
                    } }
                }
                AnimatedVisibility(
                    selecting, Modifier.align(Alignment.BottomCenter), label = "actions",
                    enter = slideInVertically(motion.defaultSpatialSpec()) { it }, exit = slideOutVertically(motion.defaultSpatialSpec()) { it },
                ) {
                    HorizontalFloatingToolbar(
                        true, Modifier.padding(bottom = LocalNavBar.current).padding(12.dp),
                        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(), expandedShadowElevation = 3.dp,
                    ) {
                        Act(if (allLiked) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, "Favorite") { if (allLiked) liked -= picked else liked += picked.filter { it !in liked } }
                        Act(R.drawable.sym_delete, "Delete") { gone += picked; picked.clear() }
                    }
                }
            }
        }
        // After the overlay's own, so it comes first.
        BackHandler(selecting || at != 0) { if (selecting) picked.clear() else at = 0 }
    }
}

/** Built from the parts above, the way apps do it. */
val NavigationComposites = listOf(FloatingTabs)
