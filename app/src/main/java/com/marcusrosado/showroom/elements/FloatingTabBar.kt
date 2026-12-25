package com.marcusrosado.showroom.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.ui.LocalNavBar
import kotlin.math.roundToInt

private val BarHeight = 64.dp
private val BarMargin = 12.dp
private val TabSpacing = 2.dp
private val TabWidth = 48.dp

/** Lays a [FloatingTabBar] of [tabs] over [content], whose lists keep room for it through [LocalNavBar] even while it is away. */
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

/** Gives each tab its own width and an equal share of the room left. With too little, the titles give way. */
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

/** One place in a [FloatingTabBar]. Only the [selected] one shows its [label]. */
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

/** Shows the first [share] of the content's width. The tabs' widths follow it, which AnimatedVisibility's do not. */
private fun Modifier.shareOfWidth(share: () -> Float) = clipToBounds().layout { measurable, constraints ->
    val shown = share().coerceIn(0f, 1f)
    // Cut short only once it stands still, so no ellipsis comes and goes on the way.
    val room = if (shown == 1f) constraints.maxWidth else Constraints.Infinity
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = room))
    layout((placeable.width * shown).roundToInt().coerceAtMost(constraints.maxWidth), placeable.height) { placeable.placeRelative(0, 0) }
}
