package com.marcusrosado.showroom.scenes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.LocalBack
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

/** [round] goes up when a mail is brought back, so its row starts afresh and not swiped away. */
private data class Letter(val mail: Int, val round: Int = 0) {
    val key get() = "$mail.$round"
}

private const val Compose = -1

/** The sender's face, or their initial when they are a shop or an office. */
@Composable
internal fun Sender(name: String, size: Dp, modifier: Modifier = Modifier) {
    val who = Sample.people.indexOfFirst { it.name == name }
    if (who >= 0) {
        PersonPhoto(who, modifier.size(size).clip(CircleShape), zoom = 0.7f)
    } else {
        val c = MaterialTheme.colorScheme
        val at = name.length
        Box(
            modifier.size(size).clip(Faces[at % Faces.size].toShape()).background(if (at % 2 == 0) c.tertiaryContainer else c.primaryContainer),
            Alignment.Center,
        ) {
            Text(
                name.take(1), color = if (at % 2 == 0) c.onTertiaryContainer else c.onPrimaryContainer,
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
        }
    }
}

@Composable
private fun MailApp() {
    val box = remember { mutableStateListOf(*Sample.mails.indices.map { Letter(it) }.toTypedArray()) }
    val stars = remember { mutableStateListOf(2, 6) }
    val unread = remember { mutableStateListOf(0, 1, 4) }
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    val list = rememberLazyListState()
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    fun star(mail: Int, on: Boolean) {
        haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        if (on) stars += mail else stars -= mail
    }

    fun drop(mail: Int, bin: Boolean) {
        val at = box.indexOfFirst { it.mail == mail }
        if (at < 0) return
        val letter = box.removeAt(at)
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        scope.launch {
            if (host.tell(Sample.notices[if (bin) 1 else 0])) {
                box.add(at.coerceAtMost(box.size), letter.copy(round = letter.round + 1))
            }
        }
    }

    Depth(open, { open = null }) { at, visible ->
        when (at) {
            null -> Inbox(box, stars, unread, list, host, visible, onOpen = { open = it; unread -= it }, onStar = ::star, onDrop = ::drop)
            Compose -> Write(visible) { open = null }
            else -> Open(at, at in stars, { star(at, it) }, visible, onClose = { open = null }) { bin -> open = null; drop(at, bin) }
        }
    }
}

@Composable
private fun SharedTransitionScope.Inbox(
    box: List<Letter>,
    stars: List<Int>,
    unread: List<Int>,
    list: LazyListState,
    host: SnackbarHostState,
    visible: AnimatedVisibilityScope,
    onOpen: (Int) -> Unit,
    onStar: (Int, Boolean) -> Unit,
    onDrop: (Int, Boolean) -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    val shown = box.filter { l -> Sample.mails[l.mail].run { listOf(from, subject, snippet).any { it.contains(query.trim(), ignoreCase = true) } } }
    BackHandler(query.isNotEmpty()) { query = ""; focus.clearFocus() }

    val behavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    var last by remember { mutableIntStateOf(0) }
    var wide by remember { mutableStateOf(true) }
    LaunchedEffect(list) {
        androidx.compose.runtime.snapshotFlow { list.firstVisibleItemIndex * 10_000 + list.firstVisibleItemScrollOffset }.collect {
            if ((it - last).absoluteValue > 12) wide = it < last || it == 0
            last = it
        }
    }
    Scaffold(
        modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = {
            AppBarWithSearch(
                state = rememberSearchBarState(),
                navigationIcon = if (LocalBack.current != null) ({ BackButton() }) else null,
                actions = { PersonPhoto(3, Modifier.padding(horizontal = 8.dp).size(40.dp).clip(MaterialShapes.Cookie9Sided.toShape()), zoom = 0.7f) },
                scrollBehavior = behavior,
                inputField = {
                    SearchBarDefaults.InputField(
                        query = query, onQueryChange = { query = it }, onSearch = { focus.clearFocus() },
                        expanded = false, onExpandedChange = {},
                        placeholder = { Text("Search") },
                        leadingIcon = { Sym(R.drawable.sym_search) },
                        trailingIcon = if (query.isEmpty()) null else ({
                            IconButton({ query = "" }) { Sym(R.drawable.sym_close, description = "Clear") }
                        }),
                    )
                },
            )
        },
        floatingActionButton = {
            MediumExtendedFloatingActionButton(
                text = { Text("Write") },
                icon = { Sym(R.drawable.sym_edit_fill, Modifier.size(28.dp)) },
                onClick = { onOpen(Compose) },
                expanded = wide,
                modifier = Modifier.sharedBounds(rememberSharedContentState(Compose), visible, resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds),
            )
        },
        snackbarHost = { SnackbarHost(host) },
    ) { padding ->
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = padding.calculateTopPadding() + 8.dp, bottom = padding.calculateBottomPadding() + 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            itemsIndexed(shown, key = { _, l -> l.key }) { i, l ->
                Swipe(
                    onDrop = { onDrop(l.mail, it) },
                    modifier = Modifier.widthIn(max = 760.dp)
                        .animateItem(placementSpec = motion.defaultSpatialSpec())
                        .sharedBounds(rememberSharedContentState(l.mail), visible, clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp))),
                ) {
                    MailRow(l.mail, i, shown.size, l.mail in unread, l.mail in stars, { onStar(l.mail, it) }) { onOpen(l.mail) }
                }
            }
        }
    }
}

/** To the right is archive, to the left is the bin. The shape behind grows as the row leaves. */
@Composable
private fun Swipe(onDrop: (Boolean) -> Unit, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val state = rememberSwipeToDismissBoxState()
    val ready = state.targetValue != SwipeToDismissBoxValue.Settled
    LaunchedEffect(ready) { if (ready) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        onDismiss = { onDrop(it == SwipeToDismissBoxValue.EndToStart) },
        backgroundContent = {
            val bin = state.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val still = state.dismissDirection == SwipeToDismissBoxValue.Settled
            val grow by animateFloatAsState(if (ready) 1f else 0.72f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
            Box(
                Modifier.fillMaxSize().padding(1.dp).clip(RoundedCornerShape(24.dp))
                    .background(if (still) Color.Transparent else if (bin) c.errorContainer else c.tertiaryContainer).padding(horizontal = 20.dp),
                if (bin) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                if (!still) {
                    Box(
                        Modifier.size(52.dp).graphicsLayer { scaleX = grow; scaleY = grow }.shifting(if (ready) 1 else 0, SwipeShapes)
                            .background(if (bin) c.error else c.tertiary),
                        Alignment.Center,
                    ) {
                        Sym(if (bin) R.drawable.sym_delete_fill else R.drawable.sym_archive_fill, tint = if (bin) c.onError else c.onTertiary)
                    }
                }
            }
        },
        content = content,
    )
}

private val SwipeShapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)

@Composable
private fun MailRow(mail: Int, index: Int, count: Int, unread: Boolean, star: Boolean, onStar: (Boolean) -> Unit, onOpen: () -> Unit) {
    val m = Sample.mails[mail]
    val weight = if (unread) FontWeight.Bold else FontWeight.Normal
    SegmentedListItem(
        onClick = onOpen,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        leadingContent = { Sender(m.from, 48.dp) },
        overlineContent = {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(m.from, Modifier.weight(1f, fill = false), fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                Text(m.time, Modifier.padding(start = 8.dp), maxLines = 1, color = if (unread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        supportingContent = { Text(m.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = { Star(star, onStar) },
    ) { Text(m.subject, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
private fun Star(on: Boolean, onChange: (Boolean) -> Unit) {
    val spin by animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "star")
    IconToggleButton(on, onChange, colors = IconButtonDefaults.iconToggleButtonColors(checkedContentColor = MaterialTheme.colorScheme.tertiary)) {
        Sym(
            if (on) R.drawable.sym_star_fill else R.drawable.sym_star,
            Modifier.graphicsLayer { rotationZ = 72f * spin; scaleX = 1f + 0.2f * spin; scaleY = 1f + 0.2f * spin }, "Star",
        )
    }
}

@Composable
private fun SharedTransitionScope.Open(
    mail: Int,
    star: Boolean,
    onStar: (Boolean) -> Unit,
    visible: AnimatedVisibilityScope,
    onClose: () -> Unit,
    onDrop: (Boolean) -> Unit,
) {
    val m = Sample.mails[mail]
    val motion = MaterialTheme.motionScheme
    var answered by remember { mutableStateOf<String?>(null) }
    val haptics = LocalHapticFeedback.current
    Scaffold(
        modifier = Modifier.sharedBounds(rememberSharedContentState(mail), visible, clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp))),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClose, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_arrow_back, description = "Back") } },
                actions = {
                    Star(star, onStar)
                    IconButton({ onDrop(false) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_archive, description = "Archive") }
                    IconButton({ onDrop(true) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_delete, description = "Delete") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(horizontal = 20.dp),
            Arrangement.spacedBy(20.dp), Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), Arrangement.spacedBy(20.dp)) {
                Text(m.subject, style = MaterialTheme.typography.displaySmallEmphasized)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Sender(m.from, 56.dp)
                    Spacer(Modifier.width(16.dp))
                    Text(m.from, Modifier.weight(1f), style = MaterialTheme.typography.titleMediumEmphasized)
                    Text(m.time, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(m.snippet, style = MaterialTheme.typography.bodyLarge)
                if (mail == 2 || mail == 6) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)), Arrangement.spacedBy(4.dp)) {
                        repeat(3) { PersonPhoto(mail * 2 + it, Modifier.weight(if (it == 1) 1.5f else 1f).heightIn(max = 180.dp).aspectRatio(if (it == 1) 1f else 0.667f).clip(RoundedCornerShape(8.dp))) }
                    }
                }
                Text(Sample.paragraph, style = MaterialTheme.typography.bodyLarge)
                AnimatedContent(
                    answered,
                    transitionSpec = { (scaleIn(motion.defaultSpatialSpec(), 0.6f) + fadeIn()).let { androidx.compose.animation.ContentTransform(it, fadeOut()) } },
                    label = "answer",
                ) { said ->
                    if (said == null) {
                        Flow(Modifier.fillMaxWidth(), gap = 8.dp, align = Alignment.Start) {
                            Sample.quickReplies.take(4).forEach { q ->
                                val height = ButtonDefaults.MediumContainerHeight
                                FilledTonalButton(
                                    { answered = q; haptics.performHapticFeedback(HapticFeedbackType.Confirm) },
                                    shapes = ButtonDefaults.shapesFor(height), modifier = Modifier.heightIn(min = height),
                                ) { Text(q) }
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), Arrangement.End, Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(24.dp, 24.dp, 6.dp, 24.dp), color = MaterialTheme.colorScheme.primary) {
                                Text(said, Modifier.padding(horizontal = 20.dp, vertical = 14.dp), style = MaterialTheme.typography.bodyLarge)
                            }
                            IconButton({ answered = null }) { Sym(R.drawable.sym_undo, description = "Undo") }
                        }
                    }
                }
                Spacer(Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.Write(visible: AnimatedVisibilityScope, onClose: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val to = remember { mutableStateListOf(4) }
    val title = rememberTextFieldState()
    val body = rememberTextFieldState()
    val ready by remember { derivedStateOf { to.isNotEmpty() && (title.text.isNotBlank() || body.text.isNotBlank()) } }
    val bare = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
    )
    Scaffold(
        modifier = Modifier.sharedBounds(
            rememberSharedContentState(Compose), visible, clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp)),
        ),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClose, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_close, description = "Close") } },
                actions = {
                    Button(
                        { haptics.performHapticFeedback(HapticFeedbackType.Confirm); onClose() }, shapes = ButtonDefaults.shapes(), enabled = ready,
                    ) {
                        Sym(R.drawable.sym_send_fill, Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(Sample.actions[2])
                    }
                    Spacer(Modifier.width(8.dp))
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())) {
            Flow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), gap = 8.dp, align = Alignment.Start) {
                (0 until 6).forEach { p ->
                    val on = p in to
                    InputChip(
                        on, {
                            haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                            if (on) to -= p else to += p
                        }, { Text(Sample.people[p].name.substringBefore(' ')) },
                        avatar = { PersonPhoto(p, Modifier.size(24.dp).clip(CircleShape), zoom = 0.8f) },
                        trailingIcon = if (on) ({ Sym(R.drawable.sym_check, Modifier.size(18.dp)) }) else null,
                    )
                }
            }
            TextField(
                title, Modifier.fillMaxWidth(), placeholder = { Text("Subject", style = MaterialTheme.typography.headlineMediumEmphasized) },
                textStyle = MaterialTheme.typography.headlineMediumEmphasized, lineLimits = TextFieldLineLimits.MultiLine(1, 3), colors = bare,
            )
            TextField(
                body, Modifier.fillMaxWidth().heightIn(min = 200.dp), placeholder = { Text("Message") },
                textStyle = MaterialTheme.typography.bodyLarge, lineLimits = TextFieldLineLimits.MultiLine(), colors = bare,
            )
        }
    }
}

internal val MailScene = scene(
    name = "Mail",
    icon = R.drawable.sym_mail,
    keywords = "inbox email swipe archive undo search",
    tile = {
        val c = MaterialTheme.colorScheme
        val motion = MaterialTheme.motionScheme
        val step = beat % 3
        val first = beat / 3
        val slide by animateFloatAsState(if (step == 1) 0.34f else 0f, motion.defaultSpatialSpec(), label = "slide")
        val ready by animateFloatAsState(if (step == 1) 1f else 0.4f, motion.fastSpatialSpec(), label = "ready")
        Box(Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 12.dp)) {
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap), userScrollEnabled = false) {
                itemsIndexed(List(4) { first + it }, key = { _, k -> k }) { i, k ->
                    val m = k % Sample.mails.size
                    // The row that was swiped is the one that is gone on the next round.
                    Box(Modifier.animateItem(placementSpec = motion.defaultSpatialSpec())) {
                        if (i == 0) {
                            Box(Modifier.matchParentSize().clip(RoundedCornerShape(24.dp)).background(c.tertiaryContainer).padding(start = 20.dp), Alignment.CenterStart) {
                                Box(
                                    Modifier.size(48.dp).graphicsLayer { scaleX = ready; scaleY = ready }.clip(MaterialShapes.Cookie9Sided.toShape()).background(c.tertiary),
                                    Alignment.Center,
                                ) { Sym(R.drawable.sym_archive_fill, tint = c.onTertiary) }
                            }
                        }
                        Box(Modifier.graphicsLayer { translationX = if (i == 0) size.width * slide else 0f }) {
                            MailRow(m, i, 5, i < 2, i == 1 && step == 2, {}) {}
                        }
                    }
                }
            }
        }
    },
) { MailApp() }
