package com.marcusrosado.showroom.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.quietClick

private val ByLetter: List<Pair<Char, List<Int>>> =
    Sample.people.indices.sortedBy { Sample.people[it].name }.groupBy { Sample.people[it].name.first() }.toList()

@Composable
private fun ContactsApp() {
    // Somebody opened from the row of favourites is counted from 100, so the photo grows out of the right place.
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    val loved = remember { mutableStateListOf(2, 7, 9, 12, 0) }
    val list = rememberLazyListState()
    Depth(open, { open = null }) { from, visible ->
        val who = from?.mod(100)
        if (who == null) People(list, loved, visible) { open = it }
        else Contact(who, from, who in loved, { if (it) loved.add(0, who) else loved -= who }, visible) { open = null }
    }
}

@Composable
private fun SharedTransitionScope.People(
    list: androidx.compose.foundation.lazy.LazyListState,
    loved: List<Int>,
    visible: AnimatedVisibilityScope,
    onOpen: (Int) -> Unit,
) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(title = { Text("Contacts") }, navigationIcon = { BackButton() }, scrollBehavior = behavior)
        },
    ) { padding ->
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (loved.isNotEmpty()) item(key = "loved") {
                LazyRow(
                    Modifier.animateItem(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(loved, key = { it }) { p ->
                        Column(Modifier.animateItem().widthIn(max = 104.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            PersonPhoto(
                                p,
                                Modifier.sharedElement(rememberSharedContentState(p + 100), visible).size(104.dp)
                                    .clip(Faces[(p + 5) % Faces.size].toShape()).quietClick { onOpen(p + 100) },
                                zoom = 0.5f, contentDescription = Sample.people[p].name,
                            )
                            Text(
                                Sample.people[p].name.substringBefore(' '), Modifier.padding(top = 6.dp),
                                style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            ByLetter.forEach { (letter, people) ->
                item(key = "letter $letter") {
                    Box(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(start = 20.dp, top = 20.dp, bottom = 8.dp)) {
                        Box(
                            Modifier.size(36.dp).clip(MaterialShapes.Cookie7Sided.toShape()).background(MaterialTheme.colorScheme.tertiaryContainer),
                            Alignment.Center,
                        ) { Text("$letter", style = MaterialTheme.typography.titleMediumEmphasized, color = MaterialTheme.colorScheme.onTertiaryContainer) }
                    }
                }
                itemsIndexed(people, key = { _, p -> p }) { i, p ->
                    SegmentedListItem(
                        onClick = { onOpen(p) },
                        shapes = ListItemDefaults.segmentedShapes(i, people.size),
                        modifier = Modifier.widthIn(max = 720.dp).padding(horizontal = 16.dp).padding(bottom = ListItemDefaults.SegmentedGap),
                        leadingContent = {
                            PersonPhoto(
                                p,
                                Modifier.sharedElement(rememberSharedContentState(p), visible).size(56.dp).clip(Faces[p % Faces.size].toShape()),
                                zoom = 0.5f,
                            )
                        },
                        supportingContent = { Text(Sample.people[p].note) },
                        trailingContent = if (p in loved) ({ Sym(R.drawable.sym_star_fill, tint = MaterialTheme.colorScheme.primary) }) else null,
                    ) { Text(Sample.people[p].name, style = MaterialTheme.typography.titleMediumEmphasized) }
                }
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.Contact(
    who: Int,
    from: Int,
    loved: Boolean,
    onLove: (Boolean) -> Unit,
    visible: AnimatedVisibilityScope,
    onClose: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val person = Sample.people[who]
    var step by remember { mutableIntStateOf(0) }
    val shapes = remember(from) {
        val first = (if (from < 100) who else who + 5) % Faces.size
        Faces.drop(first) + Faces.take(first)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClose, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_arrow_back, description = "Back") } },
                actions = {
                    FilledTonalIconToggleButton(
                        loved,
                        {
                            haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                            onLove(it)
                        },
                        IconButtonDefaults.toggleableShapes(), Modifier.size(56.dp, 48.dp),
                    ) {
                        val spin by animateFloatAsState(if (loved) 72f else 0f, motion.defaultSpatialSpec(), label = "star")
                        Sym(if (loved) R.drawable.sym_star_fill else R.drawable.sym_star, Modifier.graphicsLayer { rotationZ = spin }, "Favorite")
                    }
                    Box(Modifier.size(8.dp))
                },
            )
        },
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            val hero = minOf(maxWidth - 48.dp, maxHeight * 0.72f, 400.dp).coerceAtLeast(160.dp)
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = padding.calculateBottomPadding() + 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    PersonPhoto(
                        who,
                        Modifier.sharedElement(rememberSharedContentState(from), visible).size(hero).shifting(step, shapes)
                            .quietClick { step++; haptics.performHapticFeedback(HapticFeedbackType.ContextClick) },
                        zoom = 0.3f, contentDescription = person.name,
                    )
                }
                item {
                    with(visible) {
                        Column(
                            Modifier.widthIn(max = 560.dp).fillMaxWidth()
                                .animateEnterExit(slideInVertically(motion.defaultSpatialSpec()) { it / 2 } + fadeIn(), fadeOut()),
                        ) {
                            Text(
                                person.name, Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                style = MaterialTheme.typography.displaySmallEmphasized, textAlign = TextAlign.Center,
                            )
                            Reach()
                            val event = Sample.events[who % Sample.events.size]
                            val track = Sample.tracks[who % Sample.tracks.size]
                            val facts = listOf(
                                Triple(R.drawable.sym_person, person.note, null),
                                Triple(R.drawable.sym_event, event.title, event.time),
                                Triple(R.drawable.sym_location_on, event.place, null),
                                Triple(R.drawable.sym_music_note, track.title, track.artist),
                            )
                            Column(Modifier.padding(top = 24.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                                facts.forEachIndexed { i, (icon, text, more) ->
                                    SegmentedListItem(
                                        shapes = ListItemDefaults.segmentedShapes(i, facts.size),
                                        leadingContent = { Sym(icon) },
                                        supportingContent = more?.let { { Text(it) } },
                                    ) { Text(text) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The ways to reach somebody. The one that is pressed takes room from its neighbours. */
@Composable
private fun Reach() {
    val haptics = LocalHapticFeedback.current
    val icons = listOf(
        R.drawable.sym_call_fill to "Call", R.drawable.sym_chat_bubble_fill to "Message",
        R.drawable.sym_videocam_fill to "Video", R.drawable.sym_mail_fill to "Mail",
    )
    val touches = remember { List(icons.size) { MutableInteractionSource() } }
    ButtonGroup(overflowIndicator = {}, modifier = Modifier.fillMaxWidth(), expandedRatio = 0.3f) {
        icons.forEachIndexed { i, (icon, name) ->
            customItem({
                val shapes = IconButtonDefaults.shapes(IconButtonDefaults.largeRoundShape, IconButtonDefaults.largePressedShape)
                val modifier = Modifier.weight(if (i == 0) 1.6f else 1f).height(80.dp).animateWidth(touches[i])
                val tap = { haptics.performHapticFeedback(HapticFeedbackType.ContextClick) }
                if (i == 0) FilledIconButton(tap, shapes, modifier, interactionSource = touches[i]) { Sym(icon, Modifier.size(32.dp), name) }
                else FilledTonalIconButton(tap, shapes, modifier, interactionSource = touches[i]) { Sym(icon, Modifier.size(28.dp), name) }
            }, {})
        }
    }
}

internal val ContactsScene = scene(
    name = "Contacts",
    icon = R.drawable.sym_contacts,
    keywords = "people address book list favorites faces",
    tile = {
        val motion = MaterialTheme.motionScheme
        val chosen = beat % 4
        val from = beat / 4 % 3 * 4
        Column(Modifier.fillMaxSize().padding(14.dp), Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().weight(1f), Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    val wide by animateFloatAsState(if (i == chosen) 2.6f else 1f, motion.defaultSpatialSpec(), label = "wide")
                    val round by animateFloatAsState(if (i == chosen) 36f else 28f, motion.defaultSpatialSpec(), label = "round")
                    PersonPhoto(from + i, Modifier.weight(wide.coerceAtLeast(0.2f)).fillMaxHeight().clip(RoundedCornerShape(round.dp)), zoom = 0.3f)
                }
            }
            AnimatedContent(
                from + chosen,
                transitionSpec = {
                    (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn()) togetherWith (slideOutVertically(motion.defaultSpatialSpec()) { -it } + fadeOut())
                },
                label = "name",
            ) {
                Text(
                    Sample.people[it].name, Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineSmallEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    },
) { ContactsApp() }
