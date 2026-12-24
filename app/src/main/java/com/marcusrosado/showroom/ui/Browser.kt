package com.marcusrosado.showroom.ui

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExpandedDockedSearchBar
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.interactiveScrollbar
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Section
import com.marcusrosado.showroom.Specimen
import com.marcusrosado.showroom.Tab
import com.marcusrosado.showroom.TileScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One tab: search and colours on top, its sections as chips, and everything in it below. */
@Composable
fun Browser(
    tab: Tab,
    look: Look,
    onLook: (Look) -> Unit,
    selected: String?,
    specimen: String?,
    wide: Boolean,
    /** Something else lies over the whole of it. */
    covered: Boolean,
    /** An element that was opened from somewhere else and should be brought into view. */
    follow: String?,
    onFollowed: () -> Unit,
    onPick: (Pick) -> Unit,
    onColors: () -> Unit,
    onAbout: () -> Unit,
) {
    val sections = remember(tab) { Catalog.sections(tab) }
    val scope = rememberCoroutineScope()
    val grid = rememberLazyGridState()
    val list = rememberLazyListState()
    val cells = remember(sections) { gallery(sections) }
    val rows = remember(sections) { index(sections) }
    val gridHeads = remember(cells) { cells.mapIndexedNotNull { i, c -> i.takeIf { c is Cell.Head } } }
    val listHeads = remember(rows) { rows.mapIndexedNotNull { i, r -> i.takeIf { r is Line.Head } } }
    val section by remember(look, gridHeads, listHeads) {
        derivedStateOf {
            val first = if (look == Look.Gallery) grid.firstVisibleItemIndex else list.firstVisibleItemIndex
            val atEnd = if (look == Look.Gallery) !grid.canScrollForward && grid.canScrollBackward else !list.canScrollForward && list.canScrollBackward
            val heads = if (look == Look.Gallery) gridHeads else listHeads
            if (atEnd) heads.lastIndex else heads.indexOfLast { it <= first }.coerceAtLeast(0)
        }
    }

    // Beside a detail that moves on by itself, the list keeps up with it. What was tapped here stays where it is.
    LaunchedEffect(selected, follow) {
        // The tab on its way out sees it too, and must leave it for the one that has it.
        if (follow == null || follow != selected || sections.none { s -> s.elements.any { it.id == follow } }) return@LaunchedEffect
        if (look == Look.Gallery) {
            val i = cells.indexOfFirst { it is Cell.Tile && it.element.id == follow }
            if (i >= 0 && grid.layoutInfo.visibleItemsInfo.none { it.index == i }) grid.glideTo(i)
        } else {
            val i = rows.indexOfFirst { it is Line.Name && it.element.id == follow }
            if (i >= 0 && list.layoutInfo.visibleItemsInfo.none { rows[it.index].element?.id == follow }) list.animateScrollToItem(i)
        }
        onFollowed()
    }

    val search = rememberSearchBarState()
    val query = rememberTextFieldState()
    val behavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    val focus = LocalFocusManager.current
    LaunchedEffect(search.currentValue) {
        if (search.currentValue == SearchBarValue.Collapsed) {
            query.clearText()
            focus.clearFocus()
        }
    }
    // Another tab throws this one away, and the search has to be shut before that.
    val found: (Pick) -> Unit = { hit ->
        scope.launch {
            if (Catalog.tabOf(hit.element) == tab) launch { search.animateToCollapsed() } else search.animateToCollapsed()
            onPick(hit)
        }
    }
    val field: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = query,
            searchBarState = search,
            onSearch = { text -> Catalog.search(text).firstOrNull()?.let { found(Pick(it.element, it.specimen?.name)) } },
            placeholder = { Text("Search") },
            leadingIcon = {
                if (search.currentValue == SearchBarValue.Expanded) {
                    IconButton({ scope.launch { search.animateToCollapsed() } }) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                } else {
                    Sym(R.drawable.sym_search)
                }
            },
            trailingIcon = {
                if (query.text.isNotEmpty()) IconButton({ query.clearText() }) { Sym(R.drawable.sym_close, description = "Clear") }
            },
        )
    }

    Surface(Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection), color = MaterialTheme.colorScheme.page) {
        Column {
            Column(Modifier.statusBarsPadding()) {
                AppBarWithSearch(
                    state = search,
                    inputField = field,
                    scrollBehavior = behavior,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    colors = SearchBarDefaults.appBarWithSearchColors(
                        searchBarColors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                        scrolledSearchBarContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        appBarContainerColor = MaterialTheme.colorScheme.page,
                        scrolledAppBarContainerColor = MaterialTheme.colorScheme.page,
                    ),
                    actions = {
                        IconButton(onColors) { Sym(R.drawable.sym_palette, description = "Colors") }
                        IconButton(onAbout) { Sym(R.drawable.sym_info, description = "About") }
                    },
                )
                Jump(
                    sections = sections,
                    current = section,
                    look = look,
                    onLook = onLook.takeIf { tab != Tab.Showcases },
                    onJump = { i -> scope.launch { if (look == Look.Gallery) grid.glideTo(gridHeads[i]) else list.animateScrollToItem(listHeads[i]) } },
                )
            }
            AnimatedContent(
                targetState = if (tab == Tab.Showcases) Look.Gallery else look,
                transitionSpec = { fadeIn(androidx.compose.animation.core.tween(180)) togetherWith fadeOut(androidx.compose.animation.core.tween(90)) },
                label = "look",
            ) { l ->
                when (l) {
                    Look.Gallery -> Gallery(cells, grid, selected, covered, onPick)
                    Look.List -> Index(rows, list, selected, specimen, onPick)
                }
            }
        }
    }

    val results: @Composable () -> Unit = {
        Results(query.text.toString(), found)
    }
    if (wide) {
        ExpandedDockedSearchBar(search, field) { results() }
    } else {
        ExpandedFullScreenSearchBar(search, field) { results() }
    }
}

private suspend fun LazyGridState.glideTo(index: Int) {
    // Far jumps start close by, so the glide takes the same time from anywhere.
    if (kotlin.math.abs(index - firstVisibleItemIndex) > 24) scrollToItem((if (index > firstVisibleItemIndex) index - 12 else index + 12).coerceAtLeast(0))
    animateScrollToItem(index)
}

@Composable
private fun Jump(sections: List<Section>, current: Int, look: Look, onLook: ((Look) -> Unit)?, onJump: (Int) -> Unit) {
    val state = rememberLazyListState()
    LaunchedEffect(current) { state.animateScrollToItem(current.coerceAtLeast(0), -48) }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            Modifier.weight(1f),
            state = state,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            itemsIndexed(sections, key = { _, s -> s.name }) { i, s ->
                ToggleButton(
                    checked = i == current,
                    onCheckedChange = { onJump(i) },
                    shapes = when {
                        sections.size == 1 -> androidx.compose.material3.ToggleButtonDefaults.shapesFor(androidx.compose.material3.ToggleButtonDefaults.size)
                        i == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        i == sections.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                ) { Text(s.name) }
            }
        }
        if (onLook != null) {
            FilledTonalIconButton(
                onClick = { onLook(if (look == Look.Gallery) Look.List else Look.Gallery) },
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.padding(start = 8.dp, end = 12.dp),
            ) {
                if (look == Look.Gallery) Sym(R.drawable.sym_view_list, description = "List")
                else Sym(R.drawable.sym_grid_view, description = "Gallery")
            }
        }
    }
}

private sealed interface Cell {
    class Head(val section: Section, val index: Int) : Cell
    class Tile(val element: Element, val wide: Boolean, val phase: Int) : Cell
}

/** Orders a section's tiles so two narrow ones always share a row and none leaves a hole beside it. */
private fun gallery(sections: List<Section>): List<Cell> = buildList {
    var phase = 0
    sections.forEachIndexed { n, section ->
        add(Cell.Head(section, n))
        val waiting = section.elements.toMutableList()
        while (waiting.isNotEmpty()) {
            val first = waiting.removeAt(0)
            if (first.wide) {
                add(Cell.Tile(first, true, phase++))
                continue
            }
            val mate = waiting.indexOfFirst { !it.wide }
            if (mate < 0) {
                add(Cell.Tile(first, true, phase++))
            } else {
                add(Cell.Tile(first, false, phase++))
                add(Cell.Tile(waiting.removeAt(mate), false, phase++))
            }
        }
    }
}

/** A slow clock for the tiles. It stops while the list moves or is [covered], and when the phone has animations off. */
@Composable
private fun rememberClock(state: LazyGridState, covered: Boolean): State<Int> {
    val ticks = remember { mutableIntStateOf(0) }
    val resolver = LocalContext.current.contentResolver
    LaunchedEffect(state, covered) {
        if (covered || Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f) return@LaunchedEffect
        while (true) {
            delay(420)
            if (!state.isScrollInProgress) ticks.intValue++
        }
    }
    return ticks
}

@Composable
private fun Gallery(cells: List<Cell>, state: LazyGridState, selected: String?, covered: Boolean, onPick: (Pick) -> Unit) {
    val clock = rememberClock(state, covered)
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 4.dp,
            bottom = 24.dp + LocalNavBar.current,
        ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            count = cells.size,
            key = { i -> when (val c = cells[i]) { is Cell.Head -> "head ${c.section.name}"; is Cell.Tile -> c.element.id } },
            span = { i -> GridItemSpan(if ((cells[i] as? Cell.Tile)?.wide == false) 1 else 2) },
            contentType = { i -> cells[i]::class },
        ) { i ->
            when (val c = cells[i]) {
                is Cell.Head -> Text(
                    c.section.name,
                    Modifier.padding(start = 8.dp, top = if (c.index == 0) 8.dp else 24.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                is Cell.Tile -> Tile(c, clock, c.element.id == selected, onPick)
            }
        }
    }
}

@Composable
private fun Tile(cell: Cell.Tile, clock: State<Int>, selected: Boolean, onPick: (Pick) -> Unit) {
    val element = cell.element
    val beat = remember(clock, cell) { derivedStateOf { (clock.value + cell.phase * 2) / 5 } }
    val scope = remember(beat) { TileScope(beat) }
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val motion = MaterialTheme.motionScheme
    val corner by animateDpAsState(if (pressed) 12.dp else if (selected) 40.dp else 28.dp, motion.fastSpatialSpec(), label = "corner")
    // A ring, not a tint: a tinted tile swallows the tonal parts shown on it.
    val ring by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0f),
        motion.fastEffectsSpec(), label = "ring",
    )
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    Surface(
        onClick = { onPick(Pick(element, from = place[0]?.takeIf { it.isAttached }?.boundsInWindow())) },
        modifier = Modifier.fillMaxWidth().onGloballyPositioned { place[0] = it },
        shape = RoundedCornerShape(corner),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) BorderStroke(3.dp, ring) else MaterialTheme.colorScheme.edge,
        interactionSource = touch,
    ) {
        Column {
            Deaf(
                Modifier.fillMaxWidth()
                    .height(if (element.scene != null) 220.dp else if (cell.wide) 148.dp else 132.dp)
                    .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp))
                    .clip(RoundedCornerShape(corner)),
            ) { element.tile(scope) }
            Text(
                element.name,
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 2.dp),
                autoSize = TextAutoSize.StepBased(10.sp, MaterialTheme.typography.titleMediumEmphasized.fontSize, 0.5.sp),
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private sealed interface Line {
    val element: Element? get() = null

    class Head(val section: Section) : Line
    class Name(override val element: Element) : Line
    class Item(override val element: Element, val specimen: Specimen, val index: Int, val count: Int) : Line
}

private fun index(sections: List<Section>): List<Line> = buildList {
    for (section in sections) {
        add(Line.Head(section))
        for (element in section.elements) {
            add(Line.Name(element))
            element.specimens.forEachIndexed { i, s -> add(Line.Item(element, s, i, element.specimens.size)) }
        }
    }
}

@Composable
private fun Index(rows: List<Line>, state: androidx.compose.foundation.lazy.LazyListState, selected: String?, specimen: String?, onPick: (Pick) -> Unit) {
    val scope = rememberCoroutineScope()
    val jump: (Float) -> Unit = { f -> scope.launch { state.scrollToItem((f * rows.size).toInt().coerceIn(0, rows.lastIndex)) } }
    val indicator = state.scrollIndicatorState
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize().then(
            if (indicator != null) Modifier.interactiveScrollbar(indicator, Orientation.Vertical, jump, jump) else Modifier,
        ),
        contentPadding = PaddingValues(
            start = 16.dp, end = 20.dp,
            bottom = 24.dp + LocalNavBar.current,
        ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(rows, contentType = { _, r -> r::class }) { _, row ->
            when (row) {
                is Line.Head -> Text(
                    row.section.name,
                    Modifier.padding(start = 8.dp, top = 20.dp),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                is Line.Name -> Row(
                    Modifier.padding(start = 4.dp, top = 14.dp, bottom = 8.dp),
                    Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
                ) {
                    Surface(
                        Modifier.size(36.dp),
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) { Box(contentAlignment = Alignment.Center) { Sym(row.element.icon, Modifier.size(20.dp)) } }
                    Text(row.element.name, style = MaterialTheme.typography.titleMediumEmphasized)
                }
                is Line.Item -> {
                    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
                    SegmentedListItem(
                        selected = row.element.id == selected && row.specimen.name == specimen,
                        onClick = { onPick(Pick(row.element, row.specimen.name, place[0]?.takeIf { it.isAttached }?.boundsInWindow())) },
                        shapes = ListItemDefaults.segmentedShapes(row.index, row.count),
                        modifier = Modifier.onGloballyPositioned { place[0] = it },
                        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) { Text(row.specimen.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

@Composable
private fun Results(query: String, onPick: (Pick) -> Unit) {
    if (query.isBlank()) {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            items(Tab.entries.size) { i ->
                val tab = Tab.entries[i]
                Text(tab.label, Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp), style = MaterialTheme.typography.titleMediumEmphasized)
                Flow(gap = 8.dp, align = Alignment.Start) {
                    Catalog.elements(tab).forEach { e ->
                        SuggestionChip({ onPick(Pick(e)) }, { Text(e.name) }, icon = { Sym(e.icon, Modifier.size(18.dp)) })
                    }
                }
            }
        }
        return
    }
    val hits = remember(query) { Catalog.search(query).take(60) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(hits) { i, hit ->
            SegmentedListItem(
                onClick = { onPick(Pick(hit.element, hit.specimen?.name)) },
                shapes = ListItemDefaults.segmentedShapes(i, hits.size),
                leadingContent = { Sym(hit.element.icon) },
                supportingContent = { Text(if (hit.specimen != null) hit.element.name else Catalog.sectionOf(hit.element).name) },
            ) { Text(hit.specimen?.name ?: hit.element.name) }
        }
    }
}
