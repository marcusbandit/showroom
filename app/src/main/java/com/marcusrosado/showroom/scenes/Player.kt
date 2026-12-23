package com.marcusrosado.showroom.scenes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.quietClick
import kotlin.math.absoluteValue
import kotlin.math.ceil
import kotlinx.coroutines.launch

/** Every track has a side of the palette of its own. */
@Composable
private fun trackColor(track: Int): Color = when (track.mod(3)) {
    0 -> MaterialTheme.colorScheme.primaryContainer
    1 -> MaterialTheme.colorScheme.tertiaryContainer
    else -> MaterialTheme.colorScheme.secondaryContainer
}

/** A photo that is a rounded square at rest and a turning cookie while it plays, on a burst that turns the other way. */
@Composable
internal fun Cover(track: Int, size: Dp, play: () -> Float, turn: () -> Float, modifier: Modifier = Modifier) {
    val cover = rememberMorph(MaterialShapes.Cookie4Sided, MaterialShapes.Cookie12Sided)
    val burst = rememberMorph(MaterialShapes.Cookie4Sided, MaterialShapes.SoftBurst)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().morph(burst, { -turn() * 0.7f }, play).background(trackColor(track)))
        Box(Modifier.fillMaxSize(0.84f).morph(cover, turn, play), contentAlignment = Alignment.Center) {
            // Larger than its shape, so a corner that turns never runs out of picture.
            PersonPhoto(track, Modifier.requiredSize(size * 1.02f), zoom = 0.25f)
        }
    }
}

/** A playhead that is a dot at rest and a small spinning cookie while it plays. */
@Composable
private fun Playhead(play: () -> Float, turn: () -> Float) {
    val morph = rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie6Sided)
    Box(Modifier.size(28.dp).morph(morph, { turn() * 5f }, play).background(MaterialTheme.colorScheme.primary))
}

@Composable
private fun PlayerApp() {
    val order = remember { mutableStateListOf(*Sample.tracks.indices.toList().toTypedArray()) }
    val liked = remember { mutableStateListOf(2) }
    var now by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var shuffled by remember { mutableStateOf(false) }
    var again by remember { mutableStateOf(false) }
    var position by remember { mutableFloatStateOf(47f) }
    var angle by remember { mutableFloatStateOf(0f) }
    var scrubbing by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val track = order[now]
    val length = Sample.tracks[track].seconds
    val motion = MaterialTheme.motionScheme

    fun go(to: Int) {
        now = to.mod(order.size)
        position = 0f
    }

    val spin by animateFloatAsState(if (playing) 1f else 0f, motion.slowSpatialSpec(), label = "play")
    LaunchedEffect(playing) {
        var last = withFrameNanos { it }
        // Runs on after a pause until the cover has come to rest upright.
        while (playing || angle % 90f > 1f) {
            withFrameNanos { at ->
                val dt = (at - last) / 1e9f
                last = at
                if (playing) {
                    angle = (angle + dt * 14f) % 360000f
                    if (!scrubbing) position += dt
                } else {
                    angle += ((ceil(angle / 90f) * 90f - angle) * dt * 6f).coerceAtLeast(dt * 4f)
                }
            }
            if (position >= Sample.tracks[order[now]].seconds) { if (again) position = 0f else go(now + 1) }
        }
    }

    val pager = rememberPagerState { order.size }
    var byHand by remember { mutableStateOf(false) }
    LaunchedEffect(pager) {
        pager.interactionSource.interactions.collect { if (it is DragInteraction.Start) byHand = true }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect {
            if (byHand && it != now) { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick); go(it) }
            byHand = false
        }
    }
    LaunchedEffect(now) {
        if (!byHand && pager.currentPage != now) pager.animateScrollToPage(now, animationSpec = motion.defaultSpatialSpec())
    }

    val sheet = rememberBottomSheetScaffoldState()
    BackHandler(sheet.bottomSheetState.targetValue == SheetValue.Expanded) {
        scope.launch { sheet.bottomSheetState.partialExpand() }
    }
    val nav = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val short = maxHeight < 560.dp
        BottomSheetScaffold(
            scaffoldState = sheet,
            sheetPeekHeight = (if (short) 64.dp else 108.dp) + nav,
            sheetDragHandle = if (short) null else ({ BottomSheetDefaults.DragHandle() }),
            sheetContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            sheetContent = {
                Queue(
                    order, now, nav, short,
                    expanded = sheet.bottomSheetState.targetValue == SheetValue.Expanded,
                    onOpen = { scope.launch { if (sheet.bottomSheetState.targetValue == SheetValue.Expanded) sheet.bottomSheetState.partialExpand() else sheet.bottomSheetState.expand() } },
                    onPick = { byHand = false; go(it); playing = true },
                    onMove = { from, to ->
                        val current = order[now]
                        order.add(order.indexOf(to), order.removeAt(order.indexOf(from)))
                        now = order.indexOf(current)
                    },
                )
            },
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(Sample.tracks[track].album, style = MaterialTheme.typography.titleMedium) },
                    navigationIcon = { BackButton() },
                    actions = {
                        val on = track in liked
                        IconToggleButton(
                            on,
                            {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                if (it) liked += track else liked -= track
                            },
                        ) {
                            val pop by animateFloatAsState(if (on) 1.2f else 1f, motion.fastSpatialSpec(), label = "like")
                            Sym(
                                if (on) R.drawable.sym_favorite_fill else R.drawable.sym_favorite,
                                Modifier.graphicsLayer { scaleX = pop; scaleY = pop }, "Like",
                            )
                        }
                    },
                )
            },
        ) { padding ->
            Halves(
                below = 264.dp,
                modifier = Modifier.fillMaxSize().padding(padding),
                wide = 360.dp,
                first = {
                    HorizontalPager(pager, Modifier.fillMaxSize(), key = { order[it] }, beyondViewportPageCount = 1) { page ->
                        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            val size = minOf(maxWidth - 32.dp, maxHeight - 8.dp, 460.dp).coerceAtLeast(80.dp)
                            fun away() = (pager.currentPage - page + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                            Cover(
                                order[page], size,
                                play = { spin * (1f - away()) }, turn = { angle },
                                modifier = Modifier.graphicsLayer { val s = 1f - 0.3f * away(); scaleX = s; scaleY = s }
                                    .quietClick { playing = !playing },
                            )
                        }
                    }
                },
                second = {
                    Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 24.dp)) {
                        AnimatedContent(
                            track,
                            transitionSpec = {
                                (slideInVertically(motion.defaultSpatialSpec()) { it / 2 } + fadeIn(motion.defaultEffectsSpec())) togetherWith
                                    (slideOutVertically(motion.defaultSpatialSpec()) { -it / 2 } + fadeOut(motion.fastEffectsSpec()))
                            },
                            label = "title",
                        ) { t ->
                            Column(Modifier.fillMaxWidth()) {
                                Text(Sample.tracks[t].title, style = MaterialTheme.typography.headlineMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    Sample.tracks[t].artist, style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                                )
                            }
                        }
                        Scrubber(
                            fraction = { (position / length).coerceIn(0f, 1f) },
                            onScrub = { scrubbing = true; position = it * length },
                            onDone = { scrubbing = false; haptics.performHapticFeedback(HapticFeedbackType.GestureEnd) },
                            play = { spin }, turn = { angle }, playing = playing,
                        )
                        val at by remember(length) { derivedStateOf { position.toInt().coerceAtMost(length) } }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text(clock(at), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))
                            Text(clock(length), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))
                        }
                        Spacer(Modifier.height(12.dp))
                        Transport(
                            playing,
                            onPlay = {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                playing = it
                            },
                            onSkip = { step ->
                                byHand = false
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                if (step < 0 && position > 3f) position = 0f else go(now + step)
                            },
                            shuffled, {
                                shuffled = it
                                val current = order[now]
                                val rest = order.filter { t -> t != current }.let { r -> if (it) r.shuffled() else r.sorted() }
                                order.clear()
                                order += listOf(current) + rest
                                if (!it) order.sort()
                                now = order.indexOf(current)
                            },
                            again, { again = it },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun Scrubber(
    fraction: () -> Float,
    onScrub: (Float) -> Unit,
    onDone: () -> Unit,
    play: () -> Float,
    turn: () -> Float,
    playing: Boolean,
) {
    val state = rememberSliderState()
    LaunchedEffect(fraction) { snapshotFlow(fraction).collect { state.value = it } }
    Slider(
        state = state,
        onValueChange = onScrub,
        onValueChangeFinished = onDone,
        thumb = { Playhead(play, turn) },
        track = {
            val stroke = with(LocalDensity.current) { Stroke(6.dp.toPx(), cap = StrokeCap.Round) }
            LinearWavyProgressIndicator(
                progress = { state.value },
                modifier = Modifier.fillMaxWidth().height(18.dp),
                stroke = stroke,
                trackStroke = stroke,
                gapSize = 14.dp,
                amplitude = if (playing) Full else None,
                wavelength = 36.dp,
            )
        },
    )
}

private val Full: (Float) -> Float = { 1f }
private val None: (Float) -> Float = { 0f }

/** Pressing one grows it and squeezes the ones beside it. */
@Composable
private fun Transport(
    playing: Boolean,
    onPlay: (Boolean) -> Unit,
    onSkip: (Int) -> Unit,
    shuffled: Boolean,
    onShuffle: (Boolean) -> Unit,
    again: Boolean,
    onAgain: (Boolean) -> Unit,
) {
    val touches = remember { List(5) { MutableInteractionSource() } }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val room = maxWidth > 280.dp
        ButtonGroup(overflowIndicator = {}, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (room) customItem({
                FilledTonalIconToggleButton(
                    shuffled, onShuffle, IconButtonDefaults.toggleableShapes(),
                    Modifier.weight(0.8f).height(64.dp).animateWidth(touches[0]), interactionSource = touches[0],
                ) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
            }, {})
            customItem({
                FilledTonalIconButton(
                    { onSkip(-1) }, IconButtonDefaults.shapes(),
                    Modifier.weight(1f).height(88.dp).animateWidth(touches[1]), interactionSource = touches[1],
                ) { Sym(R.drawable.sym_skip_previous_fill, Modifier.size(32.dp), "Previous") }
            }, {})
            customItem({
                FilledIconToggleButton(
                    playing, onPlay,
                    IconButtonDefaults.toggleableShapes(
                        shape = IconButtonDefaults.largeRoundShape,
                        pressedShape = IconButtonDefaults.largePressedShape,
                        checkedShape = IconButtonDefaults.largeSquareShape,
                    ),
                    Modifier.weight(1.5f).height(88.dp).animateWidth(touches[2]), interactionSource = touches[2],
                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary,
                        checkedContainerColor = MaterialTheme.colorScheme.primary, checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    AnimatedContent(playing, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "icon") {
                        Sym(
                            if (it) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, Modifier.size(44.dp),
                            if (it) "Pause" else "Play",
                        )
                    }
                }
            }, {})
            customItem({
                FilledTonalIconButton(
                    { onSkip(1) }, IconButtonDefaults.shapes(),
                    Modifier.weight(1f).height(88.dp).animateWidth(touches[3]), interactionSource = touches[3],
                ) { Sym(R.drawable.sym_skip_next_fill, Modifier.size(32.dp), "Next") }
            }, {})
            if (room) customItem({
                FilledTonalIconToggleButton(
                    again, onAgain, IconButtonDefaults.toggleableShapes(),
                    Modifier.weight(0.8f).height(64.dp).animateWidth(touches[4]), interactionSource = touches[4],
                ) { Sym(R.drawable.sym_repeat_one, description = "Repeat") }
            }, {})
        }
    }
}

@Composable
private fun Queue(
    order: List<Int>,
    now: Int,
    nav: Dp,
    short: Boolean,
    expanded: Boolean,
    onOpen: () -> Unit,
    onPick: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
) {
    val next = order[(now + 1) % order.size]
    val list = rememberLazyListState()
    val reorder = rememberReorder(list) { a, b -> onMove(a as Int, b as Int) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().quietClick(onOpen).padding(start = 24.dp, end = 24.dp, top = if (short) 8.dp else 0.dp, bottom = 8.dp).height(48.dp),
            Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
        ) {
            Sym(R.drawable.sym_queue_music, description = "Queue")
            AnimatedContent(next, Modifier.weight(1f), label = "next") {
                Text(Sample.tracks[it].title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val flip by animateFloatAsState(if (expanded) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "flip")
            Sym(R.drawable.sym_keyboard_arrow_up, Modifier.graphicsLayer { rotationZ = flip })
        }
        LazyColumn(
            state = list,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp + nav),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            itemsIndexed(order, key = { _, t -> t }) { i, t ->
                val current = i == now
                SegmentedListItem(
                    selected = current,
                    onClick = { onPick(i) },
                    shapes = ListItemDefaults.segmentedShapes(i, order.size),
                    modifier = reorderRow(reorder, t),
                    leadingContent = {
                        PersonPhoto(
                            t, Modifier.size(48.dp).shifting(if (current) 1 else 0, QueueShapes), zoom = 0.6f,
                        )
                    },
                    supportingContent = { Text(Sample.tracks[t].artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    trailingContent = {
                        Box(Modifier.size(48.dp).reorderHandle(reorder, t), contentAlignment = Alignment.Center) {
                            Sym(R.drawable.sym_drag_handle, description = "Move")
                        }
                    },
                ) { Text(Sample.tracks[t].title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}

private val QueueShapes = listOf(MaterialShapes.Square, MaterialShapes.Cookie9Sided)

internal val PlayerScene = scene(
    name = "Player",
    icon = R.drawable.sym_music_note,
    keywords = "music media now playing song audio wavy",
    tile = {
        val playing = beat % 4 != 3
        val track = beat / 4 % Sample.tracks.size
        val spin by animateFloatAsState(if (playing) 1f else 0f, MaterialTheme.motionScheme.slowSpatialSpec(), label = "play")
        val clock = rememberInfiniteTransition(label = "turn")
        val turn = clock.animateFloat(0f, 360f, infiniteRepeatable(tween(26_000, easing = LinearEasing)), label = "turn")
        val done by animateFloatAsState(0.2f + beat % 4 * 0.2f, tween(2000, easing = LinearEasing), label = "done")
        val base by animateColorAsState(trackColor(track + 1), label = "base")
        Row(
            Modifier.fillMaxSize().background(base).padding(start = 12.dp, end = 20.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            AnimatedContent(track, label = "cover") { Cover(it, 172.dp, { spin }, { turn.value }) }
            Column(Modifier.weight(1f), Arrangement.spacedBy(16.dp)) {
                AnimatedContent(track, label = "title") {
                    Text(
                        Sample.tracks[it].title, color = MaterialTheme.colorScheme.contentColorFor(trackColor(it + 1)),
                        style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
                LinearWavyProgressIndicator({ done }, Modifier.fillMaxWidth(), amplitude = if (playing) Full else None)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledIconToggleButton(playing, {}, IconButtonDefaults.toggleableShapes(), Modifier.weight(1.4f).height(48.dp)) {
                        Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill)
                    }
                    FilledIconButton({}, Modifier.weight(1f).height(48.dp)) { Sym(R.drawable.sym_skip_next_fill) }
                }
            }
        }
    },
) { PlayerApp() }
