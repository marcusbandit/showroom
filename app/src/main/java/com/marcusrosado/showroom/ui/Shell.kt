package com.marcusrosado.showroom.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.toRect
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/** Where each part of the app goes, in window pixels. */
data class Plan(
    val nav: IntRect,
    val list: IntRect,
    val detail: IntRect,
    /** List and detail are both on screen. */
    val two: Boolean,
    /** Navigation stands at the side. */
    val rail: Boolean,
    /** The crease, while there is one. A lying one puts the detail above it and everything to touch below. */
    val seam: Seam? = null,
)

/**
 * One plan per window size and bend. A phone stacks the detail over the list, a wide window puts
 * them side by side, and a bent one gives each its own half so nothing lies on the crease.
 */
fun planFor(window: IntRect, seam: Seam?, density: Density, bottomInset: Int, startInset: Int, endInset: Int): Plan = with(density) {
    val w = window.width
    val h = window.height
    val rail = w >= 600.dp.roundToPx()
    if (!rail && seam == null) {
        val bar = 64.dp.roundToPx() + bottomInset
        val whole = IntRect(0, 0, w, h)
        return Plan(IntRect(0, h - bar, w, h), IntRect(0, 0, w, h - bar), whole, two = false, rail = false)
    }
    val left = if (rail) 96.dp.roundToPx() + startInset else 0
    val nav = IntRect(0, 0, left, h)
    // Lying down, a phone can have its buttons or its camera on the right.
    val right = w - endInset
    if (seam != null && seam.vertical) {
        return Plan(
            nav, IntRect(left, 0, seam.bounds.left, h), IntRect(seam.bounds.right, 0, right, h),
            two = true, rail = rail, seam = seam,
        )
    }
    if (seam != null) {
        val bar = if (rail) 0 else 64.dp.roundToPx() + bottomInset
        return Plan(
            if (rail) nav.copy(top = seam.bounds.bottom) else IntRect(0, h - bar, w, h),
            IntRect(left, seam.bounds.bottom + 12.dp.roundToPx(), w, h - bar), IntRect(0, 0, right, seam.bounds.top),
            two = true, rail = rail, seam = seam,
        )
    }
    val list = ((w - left) * 0.46f).toInt().coerceIn(320.dp.roundToPx(), 440.dp.roundToPx())
    return Plan(nav, IntRect(left, 0, left + list, h), IntRect(left + list, 0, right, h), two = true, rail = true)
}

/** Lays the content out at a place that may be moving, without recomposing it. */
private fun Modifier.at(rect: State<Rect>) = layout { measurable, constraints ->
    val r = rect.value.roundToIntRect()
    val placeable = measurable.measure(Constraints.fixed(r.width.coerceAtLeast(0), r.height.coerceAtLeast(0)))
    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(r.left, r.top) }
}

/** What of the phone's own bars and keyboard lies beside [pane] is already out of its way. */
private fun Modifier.standsAt(pane: IntRect, window: IntSize, density: Density): Modifier = with(density) {
    consumeWindowInsets(
        PaddingValues.Absolute(
            left = pane.left.coerceAtLeast(0).toDp(),
            top = pane.top.coerceAtLeast(0).toDp(),
            right = (window.width - pane.right).coerceAtLeast(0).toDp(),
            bottom = (window.height - pane.bottom).coerceAtLeast(0).toDp(),
        ),
    )
}

@Composable
fun rememberPlan(): Plan {
    val density = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    val seam = rememberSeam()
    val bottom = WindowInsets.navigationBars.getBottom(density)
    val start = WindowInsets.safeDrawing.getLeft(density, LocalLayoutDirection.current)
    val end = WindowInsets.safeDrawing.getRight(density, LocalLayoutDirection.current)
    return remember(size, seam, density, bottom, start, end) {
        planFor(IntRect(0, 0, size.width, size.height), seam, density, bottom, start, end)
    }
}

/**
 * The same three parts in the same tree on every screen and at every bend. Only their places
 * change, so nothing is ever thrown away and built again. On a phone the detail grows out of
 * the tile it was opened from and follows the finger back into it.
 */
@Composable
fun Shell(
    plan: Plan,
    open: Boolean,
    origin: Rect?,
    onClose: () -> Unit,
    nav: @Composable () -> Unit,
    list: @Composable () -> Unit,
    detail: @Composable () -> Unit,
) {
    val window = LocalWindowInfo.current.containerSize
    // A new window size is a new screen: its parts start in place. Only a bend moves them.
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val navAt = key(window) { animateRectAsState(plan.nav.toRect(), spec, label = "nav") }
    val listAt = key(window) { animateRectAsState(plan.list.toRect(), spec, label = "list") }
    val detailAt = key(window) { animateRectAsState(plan.detail.toRect(), spec, label = "detail") }

    // Starts over when the detail goes from beside the list to over it, or the first frame would show it.
    val shown = remember(plan.two) { Animatable(if (open || plan.two) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val openSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val closeSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(open, shown) {
        if (!plan.two) shown.animateTo(if (open) 1f else 0f, if (open) openSpec else closeSpec)
    }

    var drift by remember { mutableFloatStateOf(0f) }
    val close by rememberUpdatedState(onClose)
    PredictiveBackHandler(enabled = open && !plan.two) { events ->
        try {
            events.collect { e ->
                shown.snapTo(1f - 0.14f * e.progress)
                drift = (if (e.swipeEdge == 0) 1f else -1f) * e.progress
            }
            close()
        } catch (e: CancellationException) {
            scope.launch { shown.animateTo(1f, openSpec) }
            throw e
        } finally {
            drift = 0f
        }
    }

    val density = LocalDensity.current
    val two = plan.two
    val visible = two || open || shown.value > 0.001f
    val bar = WindowInsets.navigationBars.getBottom(density)
    fun barOver(pane: IntRect) = with(density) { (bar - (window.height - pane.bottom)).coerceAtLeast(0).toDp() }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.page)) {
        Box(
            Modifier.at(listAt).standsAt(plan.list, window, density)
                .graphicsLayer { alpha = if (!two && shown.value == 1f && drift == 0f) 0f else 1f },
        ) { CompositionLocalProvider(LocalNavBar provides barOver(plan.list), content = list) }
        Box(Modifier.at(navAt).standsAt(plan.nav, window, density)) { nav() }
        if (!two && visible) {
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { alpha = shown.value.coerceIn(0f, 1f) * 0.4f }
                    .background(Color.Black)
                    // Taps between the two screens belong to neither.
                    .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } },
            )
        }
        Box(
            Modifier.at(detailAt)
                .standsAt(plan.detail, window, density)
                .graphicsLayer {
                    if (two) {
                        // A sheet waiting below the edge of one pane must not hang over the next.
                        clip = true
                        return@graphicsLayer
                    }
                    val p = shown.value
                    if (p == 1f && drift == 0f) return@graphicsLayer
                    val full = Rect(0f, 0f, size.width, size.height)
                    val from = origin ?: Rect(
                        Offset(full.width * 0.2f, full.height * 0.35f), Size(full.width * 0.6f, full.height * 0.3f),
                    )
                    val width = from.width + (full.width - from.width) * p
                    val height = from.height + (full.height - from.height) * p
                    val s = (width / full.width).coerceAtLeast(0.01f)
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = s
                    scaleY = s
                    translationX = from.left * (1f - p) + drift * 24.dp.toPx()
                    translationY = from.top * (1f - p)
                    alpha = (p / 0.15f).coerceIn(0f, 1f)
                    clip = true
                    shape = TopSlice(height / s, 28.dp.toPx() / s)
                },
        ) { if (visible) CompositionLocalProvider(LocalNavBar provides barOver(plan.detail), content = detail) }
    }
}

/** The top [height] pixels, with round corners. */
private class TopSlice(private val height: Float, private val corner: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        RoundedCornerShape(corner).createOutline(Size(size.width, height.coerceIn(1f, size.height * 1.1f)), layoutDirection, density)
}
