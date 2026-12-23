package com.marcusrosado.showroom.scenes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize
import com.marcusrosado.showroom.Notice
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.BarShade
import com.marcusrosado.showroom.ui.LocalPeople
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.quietClick
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Says it, and is true when the way back was taken. The next one never waits for this one. */
internal suspend fun SnackbarHostState.tell(notice: Notice, action: Boolean = true): Boolean {
    currentSnackbarData?.dismiss()
    return showSnackbar(notice.text, notice.action.takeIf { action }, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed
}

@Composable
private fun AlbumApp() {
    val found = LocalPeople.current.size.takeIf { it > 0 } ?: Sample.people.size
    val gone = remember { mutableStateListOf<Int>() }
    val photos = (0 until found).filter { it !in gone }
    val picked = remember { mutableStateListOf<Int>() }
    val loved = remember { mutableStateListOf(1, 4) }
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    val grid = rememberLazyGridState()
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun bin(which: List<Int>) {
        gone += which
        picked.clear()
        scope.launch { if (host.tell(Sample.notices[1])) gone -= which.toSet() }
    }

    Depth(open, { open = null }) { at, visible ->
        if (at == null) {
            Grid(photos, picked, loved, grid, host, visible, onOpen = { open = it }, onBin = ::bin)
        } else {
            Viewer(
                photos, at, loved, visible,
                onClose = { open = null },
                onShown = { shown ->
                    val i = photos.indexOf(shown)
                    if (grid.layoutInfo.visibleItemsInfo.none { it.key == shown } && i >= 0) grid.requestScrollToItem(i)
                },
                onBin = { open = null; bin(listOf(it)) },
            )
        }
    }
}

@Composable
private fun SharedTransitionScope.Grid(
    photos: List<Int>,
    picked: MutableList<Int>,
    loved: MutableList<Int>,
    grid: LazyGridState,
    host: SnackbarHostState,
    visible: AnimatedVisibilityScope,
    onOpen: (Int) -> Unit,
    onBin: (List<Int>) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motion = MaterialTheme.motionScheme
    val picking = picked.isNotEmpty()
    BackHandler(picking) { picked.clear() }

    var columns by rememberSaveable { mutableIntStateOf(3) }
    val zoom = remember { Animatable(1f) }
    var middle by remember { mutableStateOf(TransformOrigin(0.5f, 0f)) }
    // The new grid starts at the size the old one had, then springs to its own.
    fun resize(to: Int) {
        val next = to.coerceIn(2, 5)
        if (next == columns) return
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        val from = zoom.value * next / columns
        columns = next
        scope.launch { zoom.snapTo(from) }
    }
    val settle = { scope.launch { zoom.animateTo(1f, motion.defaultSpatialSpec()) } }
    val latest by rememberUpdatedState(photos)

    Scaffold(
        modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    AnimatedContent(picked.size, label = "count") { Text(if (it > 0) "$it" else "Album") }
                },
                navigationIcon = {
                    if (picking) IconButton({ picked.clear() }) { Sym(R.drawable.sym_close, description = "Clear") } else BackButton()
                },
                actions = {
                    AnimatedVisibility(picking, enter = scaleIn(), exit = scaleOut()) {
                        IconButton({ picked.clear(); picked += latest }) { Sym(R.drawable.sym_select_all, description = "Select all") }
                    }
                    IconButton({ resize(columns + 1); settle() }, enabled = columns < 5) { Sym(R.drawable.sym_zoom_out, description = "Smaller") }
                    IconButton({ resize(columns - 1); settle() }, enabled = columns > 2) { Sym(R.drawable.sym_zoom_in, description = "Larger") }
                },
                scrollBehavior = behavior,
            )
        },
        snackbarHost = { SnackbarHost(host, Modifier.padding(bottom = if (picking) 80.dp else 0.dp)) },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = grid,
                modifier = Modifier.fillMaxSize()
                    .padding(top = padding.calculateTopPadding())
                    .graphicsLayer {
                        clip = true
                        scaleX = zoom.value
                        scaleY = zoom.value
                        transformOrigin = middle
                    }
                    .pointerInput(grid) {
                        // Two fingers zoom, a held finger picks and paints on. Both are taken before the grid scrolls.
                        fun under(p: Offset): Int? {
                            val at = p - Offset(8.dp.toPx(), grid.layoutInfo.beforeContentPadding.toFloat())
                            return grid.layoutInfo.visibleItemsInfo.firstOrNull { Rect(it.offset.toOffset(), it.size.toSize()).contains(at) }?.key as? Int
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var pinching = false
                            val short = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    if (e.changes.count { it.pressed } > 1) { pinching = true; break }
                                    if (e.changes.none { it.pressed }) break
                                    if ((e.changes[0].position - down.position).getDistance() > viewConfiguration.touchSlop) break
                                }
                                true
                            }
                            if (short == null) {
                                val first = under(down.position) ?: return@awaitEachGesture
                                val before = picked.toList()
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (first !in picked) picked += first
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    e.changes.forEach { it.consume() }
                                    if (e.changes.none { it.pressed }) break
                                    val now = under(e.changes[0].position) ?: continue
                                    val a = latest.indexOf(first)
                                    val b = latest.indexOf(now)
                                    if (a < 0 || b < 0) continue
                                    val range = latest.subList(minOf(a, b), maxOf(a, b) + 1)
                                    val next = (before + range).distinct()
                                    if (next.size != picked.size) {
                                        haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                                        picked.clear()
                                        picked += next
                                    }
                                }
                            } else {
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    if (e.changes.none { it.pressed }) break
                                    if (e.changes.count { it.pressed } < 2) {
                                        if (pinching) e.changes.forEach { it.consume() }
                                        continue
                                    }
                                    if (!pinching || zoom.value == 1f) {
                                        val c = e.calculateCentroid()
                                        middle = TransformOrigin(c.x / size.width, c.y / size.height)
                                    }
                                    pinching = true
                                    val s = (zoom.value * e.calculateZoom()).coerceIn(0.5f, 2f)
                                    e.changes.forEach { it.consume() }
                                    scope.launch { zoom.snapTo(s) }
                                    if (s > 1.35f) resize(columns - 1) else if (s < 0.74f) resize(columns + 1)
                                }
                                if (pinching) settle()
                            }
                        }
                    },
                contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = padding.calculateBottomPadding() + 96.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(photos, key = { it }, span = { GridItemSpan(if (it == photos.first()) maxLineSpan else 1) }) { p ->
                    Cell(
                        p, wide = p == photos.first(), picking, p in picked, p in loved, visible,
                        onClick = {
                            if (!picking) onOpen(p) else {
                                haptics.performHapticFeedback(if (p in picked) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                                if (p in picked) picked -= p else picked += p
                            }
                        },
                        onHold = { if (p !in picked) picked += p },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            AnimatedVisibility(
                picking,
                Modifier.align(Alignment.BottomCenter).padding(bottom = padding.calculateBottomPadding() + 16.dp),
                enter = slideInVertically(motion.defaultSpatialSpec()) { it * 2 } + scaleIn(motion.defaultSpatialSpec(), 0.6f),
                exit = slideOutVertically(motion.fastSpatialSpec()) { it * 2 },
            ) {
                HorizontalFloatingToolbar(true, colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()) {
                    val all = picked.isNotEmpty() && picked.all { it in loved }
                    IconToggleButton(all, { on ->
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        if (on) loved += picked.filter { it !in loved } else loved -= picked.toSet()
                    }) { Sym(if (all) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, description = "Favorite") }
                    IconButton({ picked.clear(); scope.launch { host.tell(Sample.notices[2], action = false) } }) { Sym(R.drawable.sym_link, description = "Copy link") }
                    IconButton({ picked.clear(); scope.launch { host.tell(Sample.notices[5], action = false) } }) { Sym(R.drawable.sym_download, description = "Download") }
                    IconButton({ onBin(picked.toList()) }) { Sym(R.drawable.sym_delete, description = "Delete") }
                }
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.Cell(
    photo: Int,
    wide: Boolean,
    picking: Boolean,
    picked: Boolean,
    loved: Boolean,
    visible: AnimatedVisibilityScope,
    onClick: () -> Unit,
    onHold: () -> Unit,
    modifier: Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val corner by animateDpAsState(if (picked) 32.dp else if (wide) 28.dp else 12.dp, motion.fastSpatialSpec(), label = "corner")
    val inset by animateDpAsState(if (picked) 12.dp else 0.dp, motion.fastSpatialSpec(), label = "inset")
    val back by animateColorAsState(
        if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, label = "back",
    )
    val shape = RoundedCornerShape(corner)
    Box(
        modifier.aspectRatio(if (wide) 1.5f else 1f).clip(RoundedCornerShape(if (wide) 28.dp else 12.dp)).background(back)
            .semantics {
                selected = picked
                onLongClick { onHold(); true }
            }
            .clickable(onClick = onClick),
    ) {
        PersonPhoto(
            photo,
            Modifier.fillMaxSize().padding(inset.coerceAtLeast(0.dp))
                .sharedElement(rememberSharedContentState(photo), visible, clipInOverlayDuringTransition = OverlayClip(shape))
                .clip(shape),
            contentDescription = Sample.people[photo % Sample.people.size].name,
        )
        AnimatedVisibility(
            loved, Modifier.align(Alignment.BottomStart).padding(inset.coerceAtLeast(0.dp) + 6.dp),
            enter = scaleIn(motion.defaultSpatialSpec()), exit = scaleOut(),
        ) {
            Box(Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiaryContainer), Alignment.Center) {
                Sym(R.drawable.sym_favorite_fill, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
            }
        }
        AnimatedVisibility(picking, Modifier.align(Alignment.TopEnd).padding(6.dp), enter = scaleIn(motion.defaultSpatialSpec()), exit = scaleOut()) {
            Tick(picked)
        }
    }
}

/** A dot that turns into a cookie with a check. */
@Composable
private fun Tick(on: Boolean) {
    val c = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (on) c.primary else c.surfaceContainerHigh, label = "tick")
    Box(Modifier.size(28.dp).shifting(if (on) 1 else 0, TickShapes).background(fill), Alignment.Center) {
        AnimatedVisibility(on, enter = scaleIn(MaterialTheme.motionScheme.fastSpatialSpec()), exit = scaleOut()) {
            Sym(R.drawable.sym_check, Modifier.size(18.dp), tint = c.onPrimary)
        }
    }
}

private val TickShapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie7Sided)

/** One photo over the whole pane, swiped to the next. A tap puts the buttons away. */
@Composable
internal fun SharedTransitionScope.Viewer(
    photos: List<Int>,
    start: Int,
    loved: MutableList<Int>,
    visible: AnimatedVisibilityScope,
    onClose: () -> Unit,
    onShown: (Int) -> Unit,
    onBin: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val pager = rememberPagerState(photos.indexOf(start).coerceAtLeast(0)) { photos.size }
    val at = photos.getOrNull(pager.currentPage)
    LaunchedEffect(at) { if (at != null) onShown(at) }
    var bare by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.fillMaxSize(), key = { photos[it] }, pageSpacing = 12.dp) { page ->
            PersonPhoto(
                photos[page],
                Modifier
                    .sharedElement(rememberSharedContentState(photos[page]), visible)
                    .fillMaxSize().quietClick { bare = !bare },
                contentDescription = Sample.people[photos[page] % Sample.people.size].name,
            )
        }
        BarShade()
        val shown = !bare
        AnimatedVisibility(shown, Modifier.align(Alignment.TopStart), enter = slideInVertically(motion.defaultSpatialSpec()) { -it }, exit = slideOutVertically { -it }) {
            Row(Modifier.statusBarsPadding().padding(12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                FilledTonalIconButton(onClose, IconButtonDefaults.shapes(), Modifier.size(48.dp)) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    AnimatedContent(at, label = "name") {
                        Text(
                            Sample.people[(it ?: 0) % Sample.people.size].name, Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.titleMediumEmphasized, maxLines = 1,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            shown, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
            enter = slideInVertically(motion.defaultSpatialSpec()) { it * 2 }, exit = slideOutVertically { it * 2 },
        ) {
            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    val on = at in loved
                    FloatingToolbarDefaults.StandardFloatingActionButton({
                        haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                        if (at != null) { if (on) loved -= at else loved += at }
                    }) {
                        val pop by animateFloatAsState(if (on) 1.25f else 1f, motion.fastSpatialSpec(), label = "love")
                        Sym(
                            if (on) R.drawable.sym_favorite_fill else R.drawable.sym_favorite,
                            Modifier.graphicsLayer { scaleX = pop; scaleY = pop }, "Favorite",
                        )
                    }
                },
            ) {
                val scope = rememberCoroutineScope()
                IconButton({ scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }, enabled = pager.currentPage > 0) { Sym(R.drawable.sym_chevron_left, description = "Previous") }
                IconButton({ scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }, enabled = pager.currentPage < photos.lastIndex) { Sym(R.drawable.sym_chevron_right, description = "Next") }
                IconButton({ at?.let(onBin) }) { Sym(R.drawable.sym_delete, description = "Delete") }
            }
        }
    }
}

internal val AlbumScene = scene(
    name = "Album",
    icon = R.drawable.sym_photo_library,
    keywords = "gallery photos grid pictures select",
    tile = {
        val motion = MaterialTheme.motionScheme
        BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
            val gap = 4.dp
            val w = (maxWidth - gap * 3) / 4
            val h = (maxHeight - gap) / 2
            // One photo at a time takes four cells, the others make room.
            val big = beat.mod(3)
            repeat(5) { i ->
                val slot = (i - big).mod(5)
                val wide = slot == 0
                val col = when { wide -> big; else -> { val free = (0..3).filter { it != big && it != big + 1 }; free[(slot - 1) % 2] } }
                val row = if (wide) 0 else (slot - 1) / 2
                val x by animateDpAsState((w + gap) * col, motion.defaultSpatialSpec(), label = "x")
                val y by animateDpAsState((h + gap) * row, motion.defaultSpatialSpec(), label = "y")
                val cw by animateDpAsState(if (wide) w * 2 + gap else w, motion.defaultSpatialSpec(), label = "w")
                val ch by animateDpAsState(if (wide) h * 2 + gap else h, motion.defaultSpatialSpec(), label = "h")
                val corner by animateDpAsState(if (wide) 40.dp else 16.dp, motion.defaultSpatialSpec(), label = "corner")
                PersonPhoto(
                    i + 2,
                    Modifier.graphicsLayer { translationX = x.toPx(); translationY = y.toPx() }
                        .size(cw.coerceAtLeast(1.dp), ch.coerceAtLeast(1.dp)).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))),
                )
            }
        }
    },
) { AlbumApp() }
