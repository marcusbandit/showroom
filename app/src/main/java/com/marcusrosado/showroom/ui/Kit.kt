package com.marcusrosado.showroom.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

/** A Material Symbol: `Sym(R.drawable.sym_favorite)`. scripts/symbols.sh fetches the ones the code names. */
@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

/**
 * A small screen inside a page, for bars, sheets and drawers that belong on one. Use it in a
 * specimen with `bleed = true`. Bars inside it do not make room for the phone's own status bar.
 */
@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

/** Things side by side that wrap when the page is narrow. */
@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

/** Things under each other. */
@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

/** A value on an axis, such as a size or a token, set beside what it belongs to. */
@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

/** Lets a name such as SegmentFrequentTick break between its words. */
fun String.wrappable() = replace(Hump, "\u200B")

/** Keeps the clock and battery readable where a photo runs under the status bar. */
@Composable
fun BarShade(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme.surface
    Box(modifier.fillMaxWidth().height(88.dp).background(Brush.verticalGradient(listOf(c.copy(alpha = 0.6f), c.copy(alpha = 0f)))))
}

/** How much of the phone's navigation bar lies over the pane this is in. */
val LocalNavBar = compositionLocalOf { 0.dp }

/** How to leave the page being shown, or null while it stands beside the list. */
val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/** The back arrow for a bar an example brings itself. Draws nothing where there is nothing to go back to. */
@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

/** A tap that shows no ripple, for pictures and shapes that answer with their own motion. */
@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

/** Keeps a finger that rests before it drags from being a hold on what is around this. */
fun Modifier.keepsTouch() = pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }

/** Shows [content] but gives every touch to whatever is around it. For live previews that sit in something tappable. */
@Composable
fun Deaf(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier) {
        Box(Modifier.matchParentSize().clearAndSetSemantics { }, contentAlignment = Alignment.Center, content = content)
        // A touch lands on the topmost sibling only, and this one leaves it to its parents.
        Box(Modifier.matchParentSize().pointerInput(Unit) { })
    }
}
