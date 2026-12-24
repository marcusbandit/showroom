package com.marcusrosado.showroom.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Specimen

private val StageShape = RoundedCornerShape(28.dp)
private val PreviewHeight = 340.dp

/**
 * An element's own page: every variant of it, each live in its own stage. An example that was left
 * open is closed again by a new [visit], which is null while the page is on its way out.
 */
@Composable
fun ElementScreen(element: Element, focus: String?, visit: Int?, onColors: () -> Unit, onPick: (Element) -> Unit) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val list = rememberLazyListState()
    val glow = remember { Animatable(0f) }
    val target = element.specimens.indexOfFirst { it.name == focus }
    LaunchedEffect(element, focus) {
        if (target < 0) return@LaunchedEffect
        list.scrollToItem(target)
        behavior.state.heightOffset = behavior.state.heightOffsetLimit
        glow.snapTo(1f)
        glow.animateTo(0f, androidx.compose.animation.core.tween(1600, 500))
    }

    // The example that is open over the page, and where it grew out of.
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    var visited by rememberSaveable { mutableStateOf(visit) }
    if (visit != null && visit != visited) {
        visited = visit
        opened = null
    }
    var origin by remember { mutableStateOf<Rect?>(null) }
    var pane by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(Modifier.fillMaxSize().onGloballyPositioned { pane = it }) {
        Scaffold(
            modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.page,
            topBar = {
                LargeFlexibleTopAppBar(
                    title = {
                        // The buttons leave a long name little room once the bar has shrunk.
                        val size = LocalTextStyle.current.fontSize
                        Text(element.name, maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(14.sp, size, 0.5.sp))
                    },
                    navigationIcon = { BackButton() },
                    actions = {
                        // Beside the list, the list does all of this.
                        if (LocalBack.current != null) {
                            val (before, after) = neighbours(element)
                            IconButton({ onPick(before) }) { Sym(R.drawable.sym_chevron_left, description = "Previous, ${before.name}") }
                            IconButton({ onPick(after) }) { Sym(R.drawable.sym_chevron_right, description = "Next, ${after.name}") }
                            IconButton(onColors) { Sym(R.drawable.sym_palette, description = "Colors") }
                        }
                    },
                    scrollBehavior = behavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.page,
                        scrolledContainerColor = MaterialTheme.colorScheme.page,
                    ),
                )
            },
        ) { padding ->
            LazyColumn(
                state = list,
                modifier = Modifier.fillMaxSize()
                    .padding(top = padding.calculateTopPadding())
                    .imePadding()
                    .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 8.dp, bottom = padding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                itemsIndexed(element.specimens, key = { i, _ -> i }) { i, specimen ->
                    Stage(specimen, glow = { if (i == target) glow.value else 0f }) { at ->
                        origin = pane?.takeIf { it.isAttached && at.isAttached }?.localBoundingBoxOf(at, clipBounds = false)
                        opened = i
                    }
                }
                item(key = "next") { Neighbours(element, onPick) }
            }
        }
        opened?.let { i ->
            // One that is tapped while another still closes gets a life of its own.
            key(i) { element.specimens.getOrNull(i)?.let { Opened(it, origin) { if (opened == i) opened = null } } }
        }
    }
}

/** A [Specimen.screen] over the whole pane, where up and down belong to it alone. */
@Composable
private fun Opened(specimen: Specimen, origin: Rect?, onClosed: () -> Unit) = Overlay(origin, onClosed) {
    if (specimen.ownBar) {
        Box(Modifier.fillMaxSize(), content = specimen.content)
    } else {
        Scaffold(topBar = { TopAppBar({ Text(specimen.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }, navigationIcon = { BackButton() }) }) { inner ->
            // Only the top is taken. What is at the bottom runs under the phone's own bar, as in any app.
            val top = PaddingValues(top = inner.calculateTopPadding())
            Box(Modifier.fillMaxSize().padding(top).consumeWindowInsets(top).clipToBounds(), content = specimen.content)
        }
    }
}

@Composable
private fun Stage(specimen: Specimen, glow: () -> Float, onOpen: (LayoutCoordinates) -> Unit) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val open = { place[0]?.let(onOpen); Unit }
    Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, bottom = if (specimen.screen) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                specimen.name,
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
            )
            if (specimen.screen) {
                FilledTonalIconButton(open, IconButtonDefaults.shapes()) {
                    Sym(R.drawable.sym_open_in_full, Modifier.size(20.dp), "Open ${specimen.name}")
                }
            }
        }
        val g = glow()
        Surface(
            Modifier.fillMaxWidth().onGloballyPositioned { place[0] = it }
                .then(if (g > 0f) Modifier.border(3.dp, MaterialTheme.colorScheme.primary.copy(alpha = g), StageShape) else Modifier),
            shape = StageShape,
            color = if (specimen.raised) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            border = MaterialTheme.colorScheme.edge,
        ) {
            if (specimen.screen) {
                // A screen reader has the button above for this.
                Box(Modifier.fillMaxWidth().height(PreviewHeight).clearAndSetSemantics { }.clickable(onClick = open)) {
                    // Bars draw their back arrow only where there is something to go back to.
                    CompositionLocalProvider(LocalBack provides {}, LocalNavBar provides 0.dp) {
                        Deaf(Modifier.fillMaxSize().clipToBounds().consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)), specimen.content)
                    }
                }
            } else Box(
                if (specimen.bleed) Modifier.fillMaxWidth()
                else Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
                content = specimen.content,
            )
        }
    }
}

/** The elements before and after this one, so a tab can be walked through without going back. */
private fun neighbours(element: Element): Pair<Element, Element> {
    val all = Catalog.elements(Catalog.tabOf(element))
    val i = all.indexOf(element)
    return all[(i - 1).mod(all.size)] to all[(i + 1).mod(all.size)]
}

@Composable
private fun Neighbours(element: Element, onPick: (Element) -> Unit) {
    val (before, after) = neighbours(element)
    Row(
        Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val height = ButtonDefaults.MediumContainerHeight
        listOf(before to R.drawable.sym_arrow_back, after to R.drawable.sym_arrow_forward).forEachIndexed { side, (e, icon) ->
            FilledTonalButton(
                onClick = { onPick(e) },
                shapes = ButtonDefaults.shapesFor(height),
                modifier = Modifier.weight(1f).heightIn(min = height),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                if (side == 0) Sym(icon, Modifier.size(20.dp))
                Text(
                    e.name, Modifier.weight(1f).padding(horizontal = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    textAlign = if (side == 0) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End,
                )
                if (side == 1) Sym(icon, Modifier.size(20.dp))
            }
        }
    }
}
