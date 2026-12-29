// Away while selecting, from the Floating tab bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.floatingtabbar.awaywhileselecting

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt

@Composable
fun AwayWhileSelectingExample() {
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

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
internal fun FloatingTabBarLayout(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    tabs: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val under = LocalNavBar.current
    val motion = MaterialTheme.motionScheme
    Box(modifier) {
        CompositionLocalProvider(LocalNavBar provides under + BarHeight + BarMargin * 2, content = content)
        AnimatedVisibility(
            visible, Modifier.align(Alignment.BottomCenter), label = "bar",
            enter = slideInVertically(motion.defaultSpatialSpec()) { it }, exit = slideOutVertically(motion.defaultSpatialSpec()) { it },
        ) {
            // Takes the taps that just miss the bar, so they do not open what lies behind it.
            FloatingTabBar(Modifier.pointerInput(Unit) {}.padding(bottom = under).padding(BarMargin), tabs)
        }
    }
}

@Composable
internal fun FloatingTabBar(modifier: Modifier = Modifier, tabs: @Composable () -> Unit) = Surface(
    modifier.fillMaxWidth().height(BarHeight),
    shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest, shadowElevation = 6.dp,
) { TabShares(Modifier.padding(horizontal = 6.dp).selectableGroup(), tabs) }

@Composable
private fun TabShares(modifier: Modifier, tabs: @Composable () -> Unit) = Layout(tabs, modifier) { measurables, constraints ->
    val spacing = TabSpacing.roundToPx()
    val own = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
    val room = constraints.maxWidth - spacing * (measurables.size - 1) - own.sum()
    // Shared by how much each has to give, so nothing jumps while one title goes and the next one comes.
    val spare = own.map { (it - TabWidth.roundToPx()).coerceAtLeast(0) }
    val total = spare.sum().coerceAtLeast(1)
    val placeables = measurables.mapIndexed { i, tab ->
        val extra = if (room >= 0) room / measurables.size else (room.toLong() * spare[i] / total).toInt()
        val width = (own[i] + extra).coerceAtLeast(0)
        tab.measure(Constraints(width, width, 0, constraints.maxHeight))
    }
    layout(constraints.maxWidth, constraints.maxHeight) {
        var x = 0
        placeables.forEach {
            it.placeRelative(x, (constraints.maxHeight - it.height) / 2)
            x += it.width + spacing
        }
    }
}

@Composable
private fun PhotoTabs(at: Int, onPick: (Int) -> Unit) =
    PhotoSpots.forEachIndexed { i, spot -> FloatingTab(at == i, { onPick(i) }, spot.label) { SpotIcon(spot, at == i) } }

@Composable
internal fun FloatingTab(selected: Boolean, onClick: () -> Unit, label: String, icon: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val share by animateFloatAsState(if (selected) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "label")
    val named by remember { derivedStateOf { share > 0f } }
    Surface(
        shape = CircleShape,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
    ) {
        Row(
            Modifier.selectable(selected, role = Role.Tab, onClick = onClick)
                .height(52.dp).widthIn(min = TabWidth).padding(horizontal = 12.dp),
            Arrangement.Center, Alignment.CenterVertically,
        ) {
            // On the icon and not the tab, so a badge is still read after it.
            Box(Modifier.semantics { if (!selected) contentDescription = label }) { icon() }
            if (named) Text(
                label, Modifier.shareOfWidth { share }.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun Modifier.shareOfWidth(share: () -> Float) = clipToBounds().layout { measurable, constraints ->
    val shown = share().coerceIn(0f, 1f)
    // Cut short only once it stands still, so no ellipsis comes and goes on the way.
    val room = if (shown == 1f) constraints.maxWidth else Constraints.Infinity
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = room))
    layout((placeable.width * shown).roundToInt().coerceAtMost(constraints.maxWidth), placeable.height) { placeable.placeRelative(0, 0) }
}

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

private class AtLeast(private val count: Int, private val min: Dp) : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        fun fits(size: Dp) = (availableSize + spacing) / (size.roundToPx() + spacing)
        val n = fits(min).coerceAtLeast(count).coerceAtMost(fits(48.dp)).coerceAtLeast(1)
        val room = availableSize - spacing * (n - 1)
        return List(n) { room / n + if (it < room % n) 1 else 0 }
    }
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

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
private fun Turn(at: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        at, modifier.fillMaxSize(), label = "page",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.96f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { content(it) }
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

private class Album(val name: String, val cover: Int, val count: Int)

@Composable
private fun FavoriteGrid(scroll: Boolean) = LazyVerticalGrid(
    Covers, Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 12.dp + LocalNavBar.current), userScrollEnabled = scroll,
    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    items(listOf(3, 10, 1, 13, 6, 8, 15, 5)) {
        PersonPhoto(it, Modifier.fillMaxWidth().aspectRatio(0.75f).clip(MaterialTheme.shapes.extraLarge), contentDescription = first(it))
    }
}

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

private val BarHeight = 64.dp

private val BarMargin = 12.dp

private val TabSpacing = 2.dp

private val TabWidth = 48.dp

val LocalNavBar = compositionLocalOf { 0.dp }

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

private val PhotoSpots = listOf(
    Spot("Photos", R.drawable.sym_photo_library, R.drawable.sym_photo_library_fill),
    Spot("Search", R.drawable.sym_search, R.drawable.sym_search),
    Spot("Albums", R.drawable.sym_photo_album, R.drawable.sym_photo_album_fill),
    Spot("Favorites", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
)

private val Thumbs = AtLeast(3, 112.dp)

private val Covers = AtLeast(2, 160.dp)

private val Albums = listOf(
    Album("Camera", 4, 412), Album("Family", 9, 138), Album("Friends", 2, 96),
    Album("Birthday", 7, 41), Album("Work", 12, 24), Album("Summer 2026", 14, 203),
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
