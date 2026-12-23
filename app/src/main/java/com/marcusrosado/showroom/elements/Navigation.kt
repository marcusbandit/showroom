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
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import kotlinx.coroutines.launch

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

private val Spots = listOf(
    Spot(Sample.tabs[0], R.drawable.sym_home, R.drawable.sym_home_fill),
    Spot(Sample.tabs[1], R.drawable.sym_inbox, R.drawable.sym_inbox_fill, 4),
    Spot(Sample.tabs[2], R.drawable.sym_calendar_month, R.drawable.sym_calendar_month_fill),
    Spot(Sample.tabs[3], R.drawable.sym_music_note, R.drawable.sym_music_note_fill, -1),
    Spot(Sample.tabs[4], R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Spot(Sample.tabs[5], R.drawable.sym_sticky_note_2, R.drawable.sym_sticky_note_2_fill),
)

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

private fun person(index: Int) = Sample.people[index.mod(Sample.people.size)]
private fun first(index: Int) = person(index).name.substringBefore(' ')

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

/** One big picture that changes with the place you are in. */
@Composable
private fun Page(index: Int, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        index, modifier.fillMaxSize().padding(12.dp), label = "page",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { PersonPhoto(it, Modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge), zoom = 0.15f, contentDescription = person(it).name) }
}

/** A few connected choices that scroll sideways when they do not fit. */
@Composable
private fun Choices(labels: List<String>, picked: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) = Row(
    modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 12.dp),
    Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
) {
    labels.forEachIndexed { i, label ->
        ToggleButton(
            checked = picked == i,
            onCheckedChange = { onPick(i) },
            shapes = when (i) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                labels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            },
        ) { Text(label, maxLines = 1) }
    }
}

@Composable
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}

@Composable
private fun MoreButton() {
    var open by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_more_vert, description = "More") }
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(
                { Text(Sample.menu[1]) }, { muted = !muted; open = false },
                leadingIcon = { Sym(if (muted) R.drawable.sym_check else R.drawable.sym_notifications_off) },
            )
            listOf(3 to R.drawable.sym_edit, 5 to R.drawable.sym_download, 8 to R.drawable.sym_settings).forEach { (i, icon) ->
                DropdownMenuItem({ Text(Sample.menu[i]) }, { open = false }, leadingIcon = { Sym(icon) })
            }
        }
    }
}

// Top app bar

/** A screen with one bar over a list. [bar] gets the way back to the top for its arrow. */
@Composable
private fun UnderBar(behavior: TopAppBarScrollBehavior, height: Dp = 400.dp, shift: Int = 0, bar: @Composable (toTop: () -> Unit) -> Unit) = MiniScreen(height) {
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val toTop: () -> Unit = {
        scope.launch { list.animateScrollToItem(0); behavior.state.contentOffset = 0f }
        scope.launch { animate(behavior.state.heightOffset, 0f, animationSpec = motion) { v, _ -> behavior.state.heightOffset = v } }
    }
    Scaffold(Modifier.nestedScroll(behavior.nestedScrollConnection), topBar = { bar(toTop) }) { inner ->
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding = inner) {
            items(20) { i ->
                ListItem(
                    leadingContent = { Face(i + shift, 48.dp) },
                    supportingContent = { Text(person(i + shift).note) },
                ) { Text(person(i + shift).name) }
            }
        }
    }
}

@Composable
private fun UpButton(toTop: () -> Unit) =
    IconButton(toTop, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_arrow_back, description = "Back") }

@Composable
private fun RowScope.BarActions() {
    MarkButton(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite")
    MoreButton()
}

@Composable
private fun BigTitle(text: String) = Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)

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
                title = { BigTitle(Sample.places[1].name) },
                navigationIcon = { IconButton({}) { Sym(R.drawable.sym_arrow_back) } },
                actions = { IconButton({}) { Sym(if (on) R.drawable.sym_favorite_fill else R.drawable.sym_favorite) } },
                scrollBehavior = behavior,
            )
            Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp, vertical = 6.dp), Arrangement.spacedBy(8.dp)) {
                repeat(4) { PersonPhoto(it, Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.medium), zoom = 0.5f) }
            }
        }
    },
) {
    specimen("TopAppBar", "enterAlwaysScrollBehavior", bleed = true) {
        val behavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        UnderBar(behavior) { up ->
            TopAppBar(
                title = { BigTitle(Sample.places[0].name) },
                subtitle = { BigTitle(Sample.places[0].area) },
                navigationIcon = { UpButton(up) }, actions = { BarActions() }, scrollBehavior = behavior,
            )
        }
    }
    specimen("CenterAlignedTopAppBar", "pinnedScrollBehavior", bleed = true) {
        val behavior = TopAppBarDefaults.pinnedScrollBehavior()
        UnderBar(behavior, shift = 3) { up ->
            CenterAlignedTopAppBar(
                title = { BigTitle(Sample.places[1].name) },
                navigationIcon = { UpButton(up) }, actions = { MoreButton() }, scrollBehavior = behavior,
            )
        }
    }
    specimen("MediumTopAppBar", "exitUntilCollapsedScrollBehavior", bleed = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, shift = 5) { up ->
            MediumTopAppBar(
                title = { BigTitle(Sample.places[3].name) },
                navigationIcon = { UpButton(up) }, actions = { BarActions() }, scrollBehavior = behavior,
            )
        }
    }
    specimen("LargeTopAppBar", "exitUntilCollapsedScrollBehavior", bleed = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, 440.dp, 7) { up ->
            LargeTopAppBar(
                title = { BigTitle(Sample.places[6].name) },
                navigationIcon = { UpButton(up) }, actions = { BarActions() }, scrollBehavior = behavior,
            )
        }
    }
    specimen("MediumFlexibleTopAppBar", "titleHorizontalAlignment", bleed = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, 440.dp, 9) { up ->
            MediumFlexibleTopAppBar(
                title = { BigTitle(Sample.places[5].name) },
                subtitle = { BigTitle(Sample.places[5].area) },
                navigationIcon = { UpButton(up) }, actions = { MoreButton() },
                titleHorizontalAlignment = Alignment.CenterHorizontally, scrollBehavior = behavior,
            )
        }
    }
    specimen("LargeFlexibleTopAppBar", "topAppBarColors", bleed = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        val c = MaterialTheme.colorScheme
        val ink = lerp(c.onPrimaryContainer, c.onPrimary, behavior.state.collapsedFraction.coerceIn(0f, 1f))
        UnderBar(behavior, 480.dp, 11) { up ->
            LargeFlexibleTopAppBar(
                title = { BigTitle(Sample.places[2].name) },
                subtitle = { BigTitle(Sample.places[2].area) },
                navigationIcon = { UpButton(up) }, actions = { BarActions() }, scrollBehavior = behavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.primaryContainer, scrolledContainerColor = c.primary,
                    navigationIconContentColor = ink,
                    titleContentColor = ink,
                    subtitleContentColor = ink,
                    actionIconContentColor = ink,
                ),
            )
        }
    }
    specimen("TwoRowsTopAppBar", bleed = true) {
        val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        UnderBar(behavior, 520.dp, 1) { up ->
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
                            BigTitle(first(0))
                        }
                    }
                },
                navigationIcon = { UpButton(up) }, actions = { BarActions() },
                collapsedHeight = 64.dp, expandedHeight = 192.dp, scrollBehavior = behavior,
            )
        }
    }
}

// Bottom app bar

private val Marks = listOf(
    Triple(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite"),
    Triple(R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, "Save"),
    Triple(R.drawable.sym_push_pin, R.drawable.sym_push_pin_fill, "Pin"),
    Triple(R.drawable.sym_notifications, R.drawable.sym_notifications_fill, "Notify"),
    Triple(R.drawable.sym_star, R.drawable.sym_star_fill, "Star"),
)

@Composable
private fun PhotoFeed(inner: PaddingValues, shift: Int = 0) = LazyColumn(
    Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, inner.calculateBottomPadding() + 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    items(8) { i -> PersonPhoto(i + shift, Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.extraLarge), zoom = 0.1f, contentDescription = person(i + shift).name) }
}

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
                    Marks.take(4).forEachIndexed { i, (icon, fill) ->
                        IconToggleButton(beat % 4 == i, {}) { Sym(if (beat % 4 == i) fill else icon) }
                    }
                },
                floatingActionButton = { FloatingActionButton({}, elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()) { Sym(R.drawable.sym_add) } },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    },
) {
    specimen("BottomAppBar", "exitAlwaysScrollBehavior", bleed = true) {
        MiniScreen(480.dp) {
            val behavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
            var added by remember { mutableIntStateOf(0) }
            Scaffold(
                Modifier.nestedScroll(behavior.nestedScrollConnection),
                bottomBar = {
                    BottomAppBar(
                        actions = { Marks.take(4).forEach { (icon, fill, label) -> MarkButton(icon, fill, label) } },
                        floatingActionButton = {
                            FloatingActionButton(
                                { added++ }, containerColor = BottomAppBarDefaults.bottomAppBarFabColor,
                                elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                            ) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
                        },
                        scrollBehavior = behavior,
                    )
                },
            ) { inner -> PhotoFeed(inner, added) }
        }
    }
    specimen("FlexibleBottomAppBar", "exitAlwaysScrollBehavior", bleed = true) {
        MiniScreen(480.dp) {
            val behavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
            var shift by remember { mutableIntStateOf(8) }
            Scaffold(
                Modifier.nestedScroll(behavior.nestedScrollConnection),
                bottomBar = {
                    FlexibleBottomAppBar(scrollBehavior = behavior) {
                        Marks.take(2).forEach { (icon, fill, label) -> MarkButton(icon, fill, label) }
                        FilledIconButton(
                            { shift++ }, IconButtonDefaults.shapes(),
                            Modifier.size(IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
                        ) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
                        Marks.takeLast(2).forEach { (icon, fill, label) -> MarkButton(icon, fill, label) }
                    }
                },
            ) { inner -> PhotoFeed(inner, shift) }
        }
    }
    specimen("BottomAppBarDefaults.FlexibleHorizontalArrangement", "FlexibleFixedHorizontalArrangement", "FlexibleBottomAppBar", bleed = true) {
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
                FlexibleBottomAppBar(
                    containerColor = c.secondaryContainer, contentColor = c.onSecondaryContainer,
                    horizontalArrangement = ways[way].second, windowInsets = WindowInsets(0),
                ) {
                    Marks.take(3).forEach { (icon, fill, label) ->
                        MarkButton(icon, fill, label, Modifier.animateBounds(this@LookaheadScope, boundsTransform = { _, _ -> motion }))
                    }
                }
            }
        }
    }
}

// App bar row

@Composable
private fun rememberMarks() = remember { mutableStateListOf(true, false, false, false, false, false) }

private fun AppBarScope.marks(on: MutableList<Boolean>) {
    Marks.forEachIndexed { i, (icon, fill, label) ->
        toggleableItem(on[i], { on[i] = it }, { Sym(if (on[i]) fill else icon) }, label)
    }
    clickableItem({ on.indices.forEach { on[it] = false } }, { Sym(R.drawable.sym_restart_alt) }, "Reset", enabled = on.any { it })
}

private val BarRows = element(
    name = "App bar row",
    icon = R.drawable.sym_more_horiz,
    keywords = "overflow menu actions adaptive column",
    tile = {
        val marks = rememberMarks()
        val width by animateDpAsState(if (on) 104.dp else 152.dp, MaterialTheme.motionScheme.slowSpatialSpec(), label = "width")
        Surface(Modifier.width(width), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
            AppBarRow(Modifier.padding(4.dp)) { marks(marks) }
        }
    },
) {
    specimen("AppBarRow", "clickableItem", "toggleableItem") {
        val marks = rememberMarks()
        BoxWithConstraints(Modifier.fillMaxWidth(), Alignment.CenterStart) {
            val most = minOf(maxWidth - 48.dp, 320.dp)
            val density = LocalDensity.current
            var width by remember(most) { mutableStateOf(most * 0.7f) }
            val touch = remember { MutableInteractionSource() }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.width(width), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                    AppBarRow(Modifier.padding(8.dp)) { marks(marks) }
                }
                Box(
                    Modifier.size(48.dp, 64.dp).draggable(
                        rememberDraggableState { by -> width = (width + with(density) { by.toDp() }).coerceIn(112.dp, most) },
                        Orientation.Horizontal, interactionSource = touch,
                    ),
                    Alignment.Center,
                ) { VerticalDragHandle(interactionSource = touch) }
            }
        }
    }
    specimen("maxItemCount", "AppBarRow") {
        val marks = rememberMarks()
        var most by remember { mutableIntStateOf(1) }
        Stack {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.tertiaryContainer) {
                AppBarRow(Modifier.padding(8.dp), maxItemCount = most + 2) { marks(marks) }
            }
            Choices(listOf("2", "3", "4", "5"), most) { most = it }
        }
    }
    specimen("AppBarOverflowIndicator", "AppBarMenuState", "AppBarRow") {
        val marks = rememberMarks()
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
            AppBarRow(
                Modifier.padding(8.dp), maxItemCount = 4,
                overflowIndicator = {
                    AppBarOverflowIndicator(it, shape = MaterialShapes.Cookie9Sided.toShape(), colors = IconButtonDefaults.filledIconButtonColors())
                },
            ) { marks(marks) }
        }
    }
    specimen("AppBarColumn", "AppBarColumnScope") {
        val marks = rememberMarks()
        val height = rememberSliderState(200f, trackRange = 112f..312f)
        Row(Modifier.height(312.dp), Arrangement.spacedBy(32.dp), Alignment.CenterVertically) {
            Box(Modifier.width(64.dp).fillMaxHeight(), Alignment.TopCenter) {
                Surface(Modifier.height(height.value.dp), CircleShape, MaterialTheme.colorScheme.primaryContainer) {
                    AppBarColumn(Modifier.padding(8.dp)) { marks(marks) }
                }
            }
            VerticalSlider(height, { height.value = it }, Modifier.fillMaxHeight())
        }
    }
}

// Tab

@Composable
private fun Pages(pager: PagerState, shift: Int, height: Dp = 260.dp) = HorizontalPager(
    pager, Modifier.fillMaxWidth().height(height), contentPadding = PaddingValues(12.dp), pageSpacing = 12.dp,
) { i -> PersonPhoto(i + shift, Modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge), zoom = 0.1f, contentDescription = person(i + shift).name) }

private val Tabs = element(
    name = "Tab",
    icon = R.drawable.sym_tabs,
    wide = true,
    keywords = "tabs pager indicator swipe",
    tile = {
        val at = beat % 3
        Column(Modifier.fillMaxSize()) {
            PrimaryTabRow(at, containerColor = Color.Transparent) {
                repeat(3) { i ->
                    Tab(at == i, {}, text = { Text(Spots[i].label, maxLines = 1) }, icon = { Sym(if (at == i) Spots[i].fill else Spots[i].icon) }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    at, label = "page",
                    transitionSpec = { slideInHorizontally { if (targetState > initialState) it else -it } togetherWith slideOutHorizontally { if (targetState > initialState) -it else it } },
                ) { PersonPhoto(it, Modifier.fillMaxSize().padding(12.dp, 8.dp, 12.dp, 4.dp).clip(MaterialTheme.shapes.large), zoom = 0.1f) }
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
                        text = { Text(Spots[i].label, maxLines = 1, overflow = TextOverflow.Ellipsis) }, icon = { SpotIcon(Spots[i], selected, badge = true) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pages(pager, 0)
        }
    }
    specimen("SecondaryTabRow", "Tab", bleed = true) {
        val pager = rememberPagerState { 3 }
        val scope = rememberCoroutineScope()
        Column {
            SecondaryTabRow(pager.targetPage) {
                repeat(3) { i ->
                    Tab(
                        pager.targetPage == i, { scope.launch { pager.animateScrollToPage(i) } },
                        text = { Text(Sample.filters[i], maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pages(pager, 3)
        }
    }
    specimen("LeadingIconTab", "SecondaryTabRow", bleed = true) {
        var at by remember { mutableIntStateOf(0) }
        SecondaryTabRow(at) {
            repeat(2) { i ->
                LeadingIconTab(
                    at == i, { at = i }, { Text(Spots[i + 2].label, maxLines = 1) }, { SpotIcon(Spots[i + 2], at == i, badge = true) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    specimen("PrimaryScrollableTabRow", "HorizontalPager", bleed = true) {
        val pager = rememberPagerState { Sample.interests.size }
        val scope = rememberCoroutineScope()
        Column {
            PrimaryScrollableTabRow(pager.targetPage, edgePadding = 12.dp) {
                Sample.interests.forEachIndexed { i, label ->
                    Tab(
                        pager.targetPage == i, { scope.launch { pager.animateScrollToPage(i) } }, text = { Text(label, maxLines = 1) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pages(pager, 6)
        }
    }
    specimen("SecondaryScrollableTabRow", bleed = true) {
        var at by remember { mutableIntStateOf(1) }
        SecondaryScrollableTabRow(at, edgePadding = 12.dp) {
            Sample.filters.forEachIndexed { i, label ->
                Tab(at == i, { at = i }, enabled = i != 5, text = { Text(label, maxLines = 1) }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    specimen("tabIndicatorOffset", "TabRowDefaults.PrimaryIndicator", "PrimaryTabRow") {
        var at by remember { mutableIntStateOf(0) }
        val c = MaterialTheme.colorScheme
        PrimaryTabRow(
            at, Modifier.widthIn(max = 440.dp).clip(CircleShape), containerColor = c.surfaceContainerHighest, divider = {},
            indicator = {
                Box(Modifier.tabIndicatorOffset(at).fillMaxHeight().padding(4.dp).zIndex(-1f).background(c.primary, CircleShape))
            },
        ) {
            repeat(4) { i ->
                Tab(at == i, { at = i }, Modifier.clip(CircleShape), selectedContentColor = c.onPrimary, unselectedContentColor = c.onSurfaceVariant) {
                    Box(Modifier.height(56.dp), Alignment.Center) { Sym(if (at == i) Spots[i].fill else Spots[i].icon, description = Spots[i].label) }
                }
            }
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
        Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            AnimatedContent(at, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "page") { PersonPhoto(it, Modifier.fillMaxSize(), zoom = 0.1f) }
            ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                repeat(4) { i -> ShortNavigationBarItem(at == i, {}, { Sym(if (at == i) Spots[i].fill else Spots[i].icon) }, { Text(Spots[i].label, maxLines = 1) }) }
            }
        }
    },
) {
    specimen("ShortNavigationBar", "ShortNavigationBarItem", "NavigationItemIconPosition.Top", bleed = true) {
        MiniScreen(400.dp) {
            var at by remember { mutableIntStateOf(0) }
            Scaffold(bottomBar = {
                ShortNavigationBar {
                    repeat(4) { i -> ShortNavigationBarItem(at == i, { at = i }, { SpotIcon(Spots[i], at == i, badge = true) }, { Text(Spots[i].label, maxLines = 1) }) }
                }
            }) { inner -> Page(at, Modifier.padding(inner)) }
        }
    }
    specimen("NavigationItemIconPosition.Start", "ShortNavigationBarArrangement.Centered", "ShortNavigationBar", bleed = true) {
        var at by remember { mutableIntStateOf(1) }
        ShortNavigationBar(arrangement = ShortNavigationBarArrangement.Centered) {
            repeat(3) { i ->
                ShortNavigationBarItem(
                    at == i, { at = i }, { SpotIcon(Spots[i + 3], at == i, badge = true) }, { Text(Spots[i + 3].label, maxLines = 1) },
                    iconPosition = NavigationItemIconPosition.Start,
                )
            }
        }
    }
    specimen("ShortNavigationBarItemDefaults.colors", "ShortNavigationBar", bleed = true) {
        var at by remember { mutableIntStateOf(2) }
        val c = MaterialTheme.colorScheme
        ShortNavigationBar(containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer) {
            repeat(5) { i ->
                ShortNavigationBarItem(
                    at == i, { at = i }, { SpotIcon(Spots[i], at == i) }, null, Modifier.semantics { contentDescription = Spots[i].label },
                    colors = ShortNavigationBarItemDefaults.colors(
                        selectedIconColor = c.onTertiary, selectedIndicatorColor = c.tertiary, unselectedIconColor = c.onTertiaryContainer,
                    ),
                )
            }
        }
    }
    specimen("NavigationBar", "NavigationBarItem", "alwaysShowLabel", bleed = true) {
        var at by remember { mutableIntStateOf(0) }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(true, false).forEach { always ->
                NavigationBar {
                    repeat(4) { i ->
                        NavigationBarItem(
                            at == i, { at = i }, { SpotIcon(Spots[i], at == i, badge = always) },
                            label = { Text(Spots[i].label, maxLines = 1) }, alwaysShowLabel = always,
                        )
                    }
                }
            }
        }
    }
}

// Navigation rail

@Composable
private fun RailHeader(expanded: Boolean, onToggle: () -> Unit, onAdd: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    IconButton(onToggle, IconButtonDefaults.shapes(), Modifier.padding(start = 24.dp)) {
        Sym(if (expanded) R.drawable.sym_menu_open else R.drawable.sym_menu, description = if (expanded) "Collapse" else "Expand")
    }
    ExtendedFloatingActionButton(
        text = { Text("Shuffle", maxLines = 1) }, icon = { Sym(R.drawable.sym_shuffle, description = "Shuffle") },
        onClick = onAdd, modifier = Modifier.padding(start = 20.dp), expanded = expanded,
    )
}

private val RailPadding = PaddingValues(top = 16.dp, bottom = 12.dp)

private val Rails = element(
    name = "Navigation rail",
    icon = R.drawable.sym_side_navigation,
    keywords = "side bar destinations tablet expand collapse",
    tile = {
        val state = rememberWideNavigationRailState()
        LaunchedEffect(on) { if (on) state.expand() else state.collapse() }
        Small(272.dp, 220.dp, 0.6f) {
            Row {
                WideNavigationRail(
                    state = state, contentPadding = PaddingValues(vertical = 8.dp),
                    colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    repeat(3) { i ->
                        val selected = beat / 2 % 3 == i
                        WideNavigationRailItem(selected, {}, { Sym(if (selected) Spots[i].fill else Spots[i].icon) }, { Text(Spots[i].label, maxLines = 1) }, on)
                    }
                }
                PersonPhoto(6, Modifier.weight(1f).fillMaxHeight(), zoom = 0.1f)
            }
        }
    },
) {
    specimen("WideNavigationRail", "WideNavigationRailItem", "rememberWideNavigationRailState", bleed = true) {
        MiniScreen(520.dp) {
            var at by remember { mutableIntStateOf(0) }
            var shift by remember { mutableIntStateOf(0) }
            val state = rememberWideNavigationRailState()
            val scope = rememberCoroutineScope()
            val open = state.targetValue == WideNavigationRailValue.Expanded
            Row {
                WideNavigationRail(
                    state = state, contentPadding = RailPadding,
                    header = { RailHeader(open, { scope.launch { state.toggle() } }) { shift++ } },
                ) {
                    repeat(4) { i ->
                        WideNavigationRailItem(at == i, { at = i }, { SpotIcon(Spots[i], at == i, badge = true) }, { Text(Spots[i].label, maxLines = 1) }, open)
                    }
                }
                Page(at + shift, Modifier.weight(1f))
            }
        }
    }
    specimen("ModalWideNavigationRail", "ModalWideNavigationRailProperties", bleed = true) {
        MiniScreen(520.dp) {
            var at by remember { mutableIntStateOf(1) }
            var shift by remember { mutableIntStateOf(3) }
            val state = rememberWideNavigationRailState()
            val scope = rememberCoroutineScope()
            val open = state.targetValue == WideNavigationRailValue.Expanded
            Row {
                ModalWideNavigationRail(
                    state = state, contentPadding = RailPadding,
                    header = { RailHeader(open, { scope.launch { state.toggle() } }) { shift++ } },
                ) {
                    repeat(4) { i ->
                        WideNavigationRailItem(at == i, { at = i }, { SpotIcon(Spots[i], at == i) }, { Text(Spots[i].label, maxLines = 1) }, open)
                    }
                }
                Page(at + shift, Modifier.weight(1f))
            }
        }
    }
    specimen("hideOnCollapse", "ModalWideNavigationRail", bleed = true) {
        MiniScreen(360.dp) {
            var at by remember { mutableIntStateOf(0) }
            val state = rememberWideNavigationRailState()
            val scope = rememberCoroutineScope()
            ModalWideNavigationRail(state = state, hideOnCollapse = true) {
                Spots.forEachIndexed { i, spot ->
                    WideNavigationRailItem(
                        at == i, { at = i; scope.launch { state.collapse() } }, { SpotIcon(spot, at == i) }, { Text(spot.label, maxLines = 1) }, true,
                    )
                }
            }
            Scaffold(topBar = {
                TopAppBar(
                    { BigTitle(Spots[at].label) },
                    navigationIcon = { IconButton({ scope.launch { state.expand() } }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_menu, description = "Menu") } },
                )
            }) { inner -> Page(at + 8, Modifier.padding(inner)) }
        }
    }
    specimen("NavigationRail", "NavigationRailItem", bleed = true) {
        MiniScreen(440.dp) {
            var at by remember { mutableIntStateOf(0) }
            var shift by remember { mutableIntStateOf(5) }
            Row {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    header = { FloatingActionButton({ shift++ }, Modifier.padding(vertical = 8.dp)) { Sym(R.drawable.sym_shuffle, description = "Shuffle") } },
                ) {
                    repeat(4) { i ->
                        NavigationRailItem(at == i, { at = i }, { SpotIcon(Spots[i], at == i, badge = true) }, label = { Text(Spots[i].label, maxLines = 1) })
                    }
                }
                Page(at + shift, Modifier.weight(1f))
            }
        }
    }
}

// Navigation drawer

@Composable
private fun ColumnScope.DrawerItems(at: Int, count: Int = Spots.size, photo: Int? = null, onPick: (Int) -> Unit) {
    if (photo != null) {
        Row(Modifier.padding(28.dp, 20.dp, 16.dp, 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Face(photo, 48.dp)
            Text(person(photo).name, style = MaterialTheme.typography.titleMediumEmphasized)
        }
    } else {
        Spacer(Modifier.height(12.dp))
    }
    Spots.take(count).forEachIndexed { i, spot ->
        NavigationDrawerItem(
            { Text(spot.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }, at == i, { onPick(i) },
            Modifier.padding(NavigationDrawerItemDefaults.ItemPadding), { SpotIcon(spot, at == i) },
            badge = if (spot.news > 0) ({ Text("${spot.news}") }) else null,
        )
    }
}

@Composable
private fun MenuScreen(at: Int, shift: Int, onMenu: () -> Unit) = Scaffold(topBar = {
    TopAppBar(
        { BigTitle(Spots[at].label) },
        navigationIcon = { IconButton(onMenu, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_menu, description = "Menu") } },
    )
}) { inner -> Page(at + shift, Modifier.padding(inner)) }

private val Drawers = element(
    name = "Navigation drawer",
    icon = R.drawable.sym_left_panel_open,
    keywords = "side menu hamburger sheet",
    tile = {
        val open by animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "open")
        Small(272.dp, 212.dp, 0.62f) {
            PersonPhoto(9, Modifier.fillMaxSize(), zoom = 0.1f)
            Scrim(null, onClick = null, alpha = { open })
            ModalDrawerSheet(
                Modifier.width(208.dp).graphicsLayer { translationX = (open - 1f).coerceAtMost(0f) * size.width },
            ) { DrawerItems(beat / 2 % 3, 3) {} }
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
                    ModalDrawerSheet(state, Modifier.width(280.dp)) {
                        Column(Modifier.verticalScroll(rememberScrollState())) { DrawerItems(at, photo = 0) { at = it; scope.launch { state.close() } } }
                    }
                },
                drawerState = state,
            ) { MenuScreen(at, 0) { scope.launch { state.open() } } }
        }
    }
    specimen("DismissibleNavigationDrawer", "DismissibleDrawerSheet", bleed = true) {
        MiniScreen(480.dp) {
            var at by remember { mutableIntStateOf(1) }
            val state = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            DismissibleNavigationDrawer(
                drawerContent = {
                    DismissibleDrawerSheet(state, Modifier.width(240.dp), drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Column(Modifier.verticalScroll(rememberScrollState())) { DrawerItems(at) { at = it } }
                    }
                },
                drawerState = state,
            ) { MenuScreen(at, 4) { scope.launch { if (state.isOpen) state.close() else state.open() } } }
        }
    }
    specimen("PermanentNavigationDrawer", "PermanentDrawerSheet", bleed = true) {
        MiniScreen(440.dp) {
            var at by remember { mutableIntStateOf(2) }
            PermanentNavigationDrawer({
                PermanentDrawerSheet(Modifier.width(192.dp), drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(Modifier.verticalScroll(rememberScrollState())) { DrawerItems(at) { at = it } }
                }
            }) { Page(at + 8) }
        }
    }
    specimen("NavigationDrawerItemDefaults.colors", "NavigationDrawerItem") {
        var at by remember { mutableIntStateOf(0) }
        val c = MaterialTheme.colorScheme
        Column(Modifier.widthIn(max = 320.dp), Arrangement.spacedBy(4.dp)) {
            Spots.take(3).forEachIndexed { i, spot ->
                val corner by animateDpAsState(if (at == i) 28.dp else 12.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
                NavigationDrawerItem(
                    { Text(spot.label) }, at == i, { at = i }, icon = { SpotIcon(spot, at == i) },
                    badge = if (spot.news > 0) ({ Text("${spot.news}") }) else null,
                    shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = c.primary, selectedIconColor = c.onPrimary, selectedTextColor = c.onPrimary, unselectedContainerColor = c.surfaceContainerHigh,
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

private val Stacked = TwoPanes.copy(maxHorizontalPartitions = 1, maxVerticalPartitions = 2, verticalPartitionSpacerSize = 0.dp, defaultPanePreferredHeight = 180.dp)

private val Shown = PaneAdaptedValue.Expanded
private val Gone = PaneAdaptedValue.Hidden

@Composable
private fun ThreePaneScaffoldScope.Handle(state: PaneExpansionState) {
    val touch = remember { MutableInteractionSource() }
    VerticalDragHandle(Modifier.paneExpansionDraggable(state, 48.dp, touch), interactionSource = touch)
}

private val Stops = listOf(0.3f, 0.42f, 0.55f, 0.7f).map { PaneExpansionAnchor.Proportion(it) }

@Composable
private fun ContactList(at: Int, onPick: (Int) -> Unit) = LazyColumn(
    Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 8.dp, top = 12.dp, bottom = 12.dp),
    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
) {
    items(Sample.people.size) { i ->
        SegmentedListItem(
            selected = at == i, onClick = { onPick(i) }, shapes = ListItemDefaults.segmentedShapes(i, Sample.people.size),
            leadingContent = { Face(i) }, contentPadding = PaddingValues(8.dp),
            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) { Text(first(i), maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

@Composable
private fun Contact(index: Int) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        index, Modifier.fillMaxSize(), label = "contact",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { i ->
        Column(Modifier.fillMaxSize().padding(end = 8.dp, top = 12.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PersonPhoto(i, Modifier.fillMaxWidth().weight(1f).clip(MaterialTheme.shapes.extraLarge), zoom = 0.2f)
            Text(person(i).name, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleLargeEmphasized, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(person(i).note, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(Modifier.padding(top = 8.dp)) { Marks.take(2).forEach { (icon, fill, label) -> MarkButton(icon, fill, label) } }
        }
    }
}

@Composable
private fun PhotoGrid(shift: Int, onPick: (Int) -> Unit) = LazyVerticalGrid(
    GridCells.Adaptive(72.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(4.dp, 12.dp, 8.dp, 12.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
) {
    items(12) { i ->
        PersonPhoto(
            i + shift, Modifier.aspectRatio(1f).clip(MaterialTheme.shapes.large).clickable { onPick(i + shift) },
            zoom = 0.5f, contentDescription = person(i + shift).name,
        )
    }
}

private val SuiteTypes = listOf(
    "Compact" to NavigationSuiteType.ShortNavigationBarCompact, "Medium" to NavigationSuiteType.ShortNavigationBarMedium,
    "Collapsed" to NavigationSuiteType.WideNavigationRailCollapsed, "Expanded" to NavigationSuiteType.WideNavigationRailExpanded,
    "Bar" to NavigationSuiteType.NavigationBar, "Rail" to NavigationSuiteType.NavigationRail, "None" to NavigationSuiteType.None,
)

private val Panes = element(
    name = "Adaptive panes",
    icon = R.drawable.sym_view_sidebar,
    wide = true,
    keywords = "foldable tablet list detail split two pane supporting",
    tile = {
        val state = rememberPaneExpansionState()
        val split by animateFloatAsState(if (on) 0.62f else 0.38f, MaterialTheme.motionScheme.slowSpatialSpec(), label = "split")
        LaunchedEffect(state) { snapshotFlow { split }.collect { state.setFirstPaneProportion(it.coerceIn(0f, 1f)) } }
        ListDetailPaneScaffold(
            directive = TwoPanes,
            value = ThreePaneScaffoldValue(Shown, Shown, Gone),
            listPane = {
                AnimatedPane {
                    Column(Modifier.padding(start = 12.dp, top = 12.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        repeat(3) { i ->
                            SegmentedListItem(
                                selected = beat / 2 % 3 == i, onClick = {}, shapes = ListItemDefaults.segmentedShapes(i, 3),
                                leadingContent = { Face(i, 28.dp) }, contentPadding = PaddingValues(8.dp, 4.dp),
                            ) { Text(first(i), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    PersonPhoto(beat / 2 % 3, Modifier.fillMaxSize().padding(top = 12.dp, end = 12.dp, bottom = 4.dp).clip(MaterialTheme.shapes.extraLarge), zoom = 0.2f)
                }
            },
            paneExpansionDragHandle = { Handle(it) },
            paneExpansionState = state,
        )
    },
) {
    specimen("ListDetailPaneScaffold", "VerticalDragHandle", "rememberPaneExpansionState", bleed = true) {
        MiniScreen(480.dp) {
            var at by remember { mutableIntStateOf(0) }
            ListDetailPaneScaffold(
                directive = TwoPanes,
                value = ThreePaneScaffoldValue(Shown, Shown, Gone),
                listPane = { AnimatedPane { ContactList(at) { at = it } } },
                detailPane = { AnimatedPane { Contact(at) } },
                paneExpansionDragHandle = { Handle(it) },
                paneExpansionState = rememberPaneExpansionState(anchors = Stops, initialAnchoredIndex = 1),
            )
        }
    }
    specimen("ThreePaneScaffoldValue", "AnimatedPane", "PaneAdaptedValue", bleed = true) {
        var at by remember { mutableIntStateOf(4) }
        var view by remember { mutableIntStateOf(1) }
        var entered by remember { mutableStateOf(false) }
        val value = when (view) {
            0 -> ThreePaneScaffoldValue(Gone, Shown, Gone)
            1 -> ThreePaneScaffoldValue(Shown, Shown, Gone)
            2 -> ThreePaneScaffoldValue(Shown, Gone, Gone)
            else -> ThreePaneScaffoldValue(Shown, Gone, Shown)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MiniScreen(420.dp) {
                // Only a contact opened from the list alone has a list to go back to.
                BackHandler(entered) { entered = false; view = 0 }
                ListDetailPaneScaffold(
                    directive = TwoPanes,
                    value = value,
                    listPane = { AnimatedPane { ContactList(at) { at = it; if (view == 0) { view = 2; entered = true } } } },
                    detailPane = { AnimatedPane { Contact(at) } },
                    extraPane = { AnimatedPane { PhotoGrid(at + 1) { at = it.mod(Sample.people.size) } } },
                )
            }
            Choices(listOf("List", "Both", "Detail", "Extra"), view) { view = it; entered = false }
        }
    }
    specimen("SupportingPaneScaffold", "PaneAdaptedValue.Reflowed", "VerticalDragHandle", bleed = true) {
        var at by remember { mutableIntStateOf(8) }
        var below by remember { mutableIntStateOf(0) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MiniScreen(460.dp) {
                SupportingPaneScaffold(
                    directive = if (below == 1) Stacked else TwoPanes,
                    value = ThreePaneScaffoldValue(Shown, if (below == 1) PaneAdaptedValue.Reflowed(SupportingPaneScaffoldRole.Main) else Shown, Gone),
                    mainPane = { AnimatedPane { Page(at) } },
                    supportingPane = { AnimatedPane { PhotoGrid(9) { at = it } } },
                    paneExpansionDragHandle = { Handle(it) },
                    paneExpansionState = rememberPaneExpansionState(anchors = Stops, initialAnchoredIndex = 2),
                )
            }
            Choices(listOf("Beside", "Below"), below) { below = it }
        }
    }
    specimen("NavigationSuiteScaffold", "NavigationSuiteType", "NavigationSuiteItem", bleed = true) {
        var type by remember { mutableIntStateOf(0) }
        var at by remember { mutableIntStateOf(0) }
        var shift by remember { mutableIntStateOf(10) }
        val kind = SuiteTypes[type].second
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MiniScreen(480.dp) {
                NavigationSuiteScaffold(
                    navigationItems = {
                        repeat(3) { i ->
                            NavigationSuiteItem(
                                at == i, { at = i }, { SpotIcon(Spots[i], at == i) }, { Text(Spots[i].label, maxLines = 1) }, navigationSuiteType = kind,
                            )
                        }
                    },
                    navigationSuiteType = kind,
                    primaryActionContent = {
                        FloatingActionButton({ shift++ }, if (type in 2..3) Modifier.padding(start = 20.dp) else Modifier) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
                    },
                ) { Page(at + shift) }
            }
            Choices(SuiteTypes.map { it.first }, type) { type = it }
        }
    }
    specimen("NavigationSuiteScaffoldState", "NavigationSuiteScaffold", bleed = true) {
        MiniScreen(400.dp) {
            var at by remember { mutableIntStateOf(0) }
            val state = rememberNavigationSuiteScaffoldState()
            val scope = rememberCoroutineScope()
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    Spots.take(4).forEachIndexed { i, spot -> item(at == i, { at = i }, { SpotIcon(spot, at == i) }, label = { Text(spot.label, maxLines = 1) }) }
                },
                layoutType = NavigationSuiteType.ShortNavigationBarCompact,
                state = state,
            ) {
                val shown = state.targetValue == NavigationSuiteScaffoldValue.Visible
                Box(contentAlignment = Alignment.BottomEnd) {
                    Page(at + 2)
                    FilledTonalIconButton({ scope.launch { state.toggle() } }, IconButtonDefaults.shapes(), Modifier.padding(24.dp).size(56.dp)) {
                        Sym(if (shown) R.drawable.sym_keyboard_arrow_down else R.drawable.sym_keyboard_arrow_up, description = if (shown) "Hide" else "Show")
                    }
                }
            }
        }
    }
}

val NavigationElements = listOf(NavBars, Rails, Drawers, Panes)
