package com.marcusrosado.showroom.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Specimen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val StageShape = RoundedCornerShape(28.dp)
private val PreviewHeight = 340.dp

/**
 * An element's own page: its variants, each live in its own stage, and under them a list of closed
 * extras. What was left open is closed again by a new [visit], which is null while the page is on
 * its way out.
 */
@Composable
fun ElementScreen(element: Element, focus: String?, visit: Int?, onColors: () -> Unit, onPick: (Element) -> Unit, onCopy: (Specimen) -> Unit) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val list = rememberLazyListState()
    val glow = remember { Animatable(0f) }
    val target = element.specimens.indexOfFirst { it.name == focus }
    // The extras that were asked for.
    var extras by rememberSaveable { mutableStateOf(setOf<Int>()) }
    // The example that is open over the page, and where it grew out of.
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    var visited by rememberSaveable { mutableStateOf(visit) }
    if (visit != null && visit != visited) {
        visited = visit
        opened = null
        extras = setOfNotNull(target.takeIf { it >= 0 && !element.specimens[it].screen })
    }
    // Also when the same example is asked for again.
    LaunchedEffect(element, focus, visited) {
        if (target < 0) return@LaunchedEffect
        if (element.specimens[target].let { it.extra && !it.screen }) extras = extras + target
        list.scrollToItem(target)
        behavior.state.heightOffset = behavior.state.heightOffsetLimit
        glow.snapTo(1f)
        val extra = element.specimens[target].extra
        // On its own, because a finger on the list stops the scroll and the ring still has to fade.
        if (extra) launch {
            // It was still closed when the list went there, and the end of the page left it low.
            delay(300)
            list.animateScrollToItem(target)
        }
        glow.animateTo(0f, androidx.compose.animation.core.tween(1600, if (extra) 1100 else 500))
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
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val first = element.specimens.indexOfFirst { it.extra }
                itemsIndexed(element.specimens, key = { i, _ -> i }) { i, specimen ->
                    val glowing = { if (i == target) glow.value else 0f }
                    val open = { at: LayoutCoordinates ->
                        origin = pane?.takeIf { it.isAttached && at.isAttached }?.localBoundingBoxOf(at, clipBounds = false)
                        opened = i
                    }
                    if (!specimen.extra) {
                        Stage(specimen, Modifier.padding(bottom = 20.dp), glowing, open) { onCopy(specimen) }
                    } else {
                        Extra(
                            specimen, i in extras, first = i == first, last = i == element.specimens.lastIndex, glowing,
                            onToggle = { extras = if (i in extras) extras - i else extras + i }, onOpen = open, onCopy = { onCopy(specimen) },
                        )
                    }
                }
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
internal fun Stage(specimen: Specimen, modifier: Modifier, glow: () -> Float, onOpen: (LayoutCoordinates) -> Unit, deaf: Boolean = false, onCopy: () -> Unit) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val open = { place[0]?.let(onOpen); Unit }
    Column(modifier.widthIn(max = 720.dp).fillMaxWidth().holdToCopy(onCopy)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, bottom = if (specimen.screen) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                specimen.name,
                Modifier.weight(1f).semantics { onLongClick(CopyLabel) { onCopy(); true } },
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
                Box(Modifier.fillMaxWidth().height(PreviewHeight).clearAndSetSemantics { }.combinedClickable(onLongClick = onCopy, hapticFeedbackEnabled = false, onClick = open)) {
                    // Bars draw their back arrow only where there is something to go back to.
                    CompositionLocalProvider(LocalBack provides {}, LocalNavBar provides 0.dp) {
                        Deaf(Modifier.fillMaxSize().clipToBounds().consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)), specimen.content)
                    }
                }
            } else Box {
                Example(specimen)
                // A touch lands on the topmost sibling only, and this one leaves it to the stage.
                if (deaf) Box(Modifier.matchParentSize().pointerInput(Unit) { })
            }
        }
    }
}

@Composable
private fun Example(specimen: Specimen) = Box(
    if (specimen.bleed) Modifier.fillMaxWidth()
    else Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(horizontal = 16.dp, vertical = 24.dp),
    contentAlignment = Alignment.Center,
    content = specimen.content,
)

/** A closed example in the list under the stages. It opens where it is, or over the pane if it is a [Specimen.screen]. */
@Composable
private fun Extra(
    specimen: Specimen, open: Boolean, first: Boolean, last: Boolean, glow: () -> Float,
    onToggle: () -> Unit, onOpen: (LayoutCoordinates) -> Unit, onCopy: () -> Unit,
) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val scope = rememberCoroutineScope()
    val view = remember { BringIntoViewRequester() }
    val under = with(LocalDensity.current) { (LocalNavBar.current + 12.dp).toPx() }
    val toggle = {
        onToggle()
        if (!open) scope.launch {
            // Once it has its height, or only the part that is there would come into view.
            delay(300)
            // With room for the phone's own bar, which lies over the end of the list.
            val size = place[0]?.takeIf { it.isAttached }?.size ?: return@launch
            view.bringIntoView(Rect(0f, 0f, size.width.toFloat(), size.height + under))
        }
    }
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme

    @Composable
    fun corner(outer: Boolean) =
        animateDpAsState(if (open || outer) 28.dp else 6.dp, motion.fastSpatialSpec(), label = "corner").value.coerceAtLeast(0.dp)
    val top = corner(first)
    val bottom = corner(last)
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    val turn by animateFloatAsState(if (open) 180f else 0f, motion.fastSpatialSpec(), label = "turn")
    val color by animateColorAsState(if (open && specimen.raised) colors.surfaceContainerHigh else colors.surface, motion.defaultEffectsSpec(), label = "color")
    val g = glow()
    Surface(
        Modifier.bringIntoViewRequester(view).padding(bottom = 3.dp).widthIn(max = 720.dp).fillMaxWidth().holdToCopy(onCopy).onGloballyPositioned { place[0] = it }
            .then(if (g > 0f) Modifier.border(3.dp, colors.primary.copy(alpha = g), shape) else Modifier),
        shape = shape, color = color, border = colors.edge,
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().semantics {
                    if (!specimen.screen) if (open) collapse { toggle(); true } else expand { toggle(); true }
                }.combinedClickable(
                    onClickLabel = if (specimen.screen) "Open" else null, role = Role.Button, onLongClickLabel = CopyLabel, onLongClick = onCopy,
                    hapticFeedbackEnabled = false,
                ) { if (specimen.screen) place[0]?.let(onOpen) else toggle() }
                    .heightIn(min = 56.dp).padding(start = 20.dp, end = 16.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                Text(specimen.name.wrappable(), Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.titleSmall)
                if (specimen.screen) Sym(R.drawable.sym_open_in_full, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
                else Sym(R.drawable.sym_expand_more, Modifier.graphicsLayer { rotationZ = turn }, tint = colors.onSurfaceVariant)
            }
            AnimatedVisibility(
                open && !specimen.screen,
                enter = expandVertically(motion.defaultEffectsSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultEffectsSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) { Example(specimen) }
        }
    }
}

/** The elements before and after this one, so a tab can be walked through without going back. */
private fun neighbours(element: Element): Pair<Element, Element> {
    val all = Catalog.elements(Catalog.tabOf(element))
    val i = all.indexOf(element)
    return all[(i - 1).mod(all.size)] to all[(i + 1).mod(all.size)]
}
