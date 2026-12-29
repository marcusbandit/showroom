// NavigationSuiteScaffold, from the Adaptive panes page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// Needs adaptive, adaptive-layout and adaptive-navigation of androidx.compose.material3.adaptive, at 1.4.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3AdaptiveApi::class)

package examples.adaptivepanes.navigationsuitescaffold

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun NavigationSuiteScaffoldExample() {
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

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

private class Spot(val label: String, val icon: Int, val fill: Int, val news: Int = 0)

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

val LocalNavBar = compositionLocalOf { 0.dp }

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

private val SuiteTypes = listOf(
    "Compact" to NavigationSuiteType.ShortNavigationBarCompact, "Medium" to NavigationSuiteType.ShortNavigationBarMedium,
    "Bar" to NavigationSuiteType.NavigationBar, "None" to NavigationSuiteType.None,
    "Collapsed" to NavigationSuiteType.WideNavigationRailCollapsed, "Expanded" to NavigationSuiteType.WideNavigationRailExpanded,
    "Rail" to NavigationSuiteType.NavigationRail,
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
