// InteractiveScrollbarDefaults.colors, from the Scrollbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollbar.interactivescrollbardefaultscolors

import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun InteractiveScrollbarDefaultsColorsExample() {
    val state = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val bar = state.scrollIndicatorState
    val c = MaterialTheme.colorScheme
    val colors = InteractiveScrollbarDefaults.colors(
        thumbColor = c.tertiary, pressedThumbColor = c.primary, draggedThumbColor = c.primary, trackColor = c.tertiaryContainer,
    )
    LazyVerticalGrid(
        GridCells.Adaptive(96.dp),
        Modifier.fillMaxSize().then(
            if (bar == null) Modifier else Modifier.interactiveScrollbar(
                bar, Orientation.Vertical,
                onThumbDrag = { state.dispatchRawDelta(bar.distanceTo(it)) },
                onTrackPress = { scope.launch { state.animateScrollBy(bar.distanceTo(it)) } },
                thickness = 12.dp, isFadeEnabled = false, mainAxisTrackInset = 12.dp, crossAxisTrackInset = 6.dp, colors = colors,
            ),
        ),
        state, contentPadding = PaddingValues(12.dp, 12.dp, 28.dp, 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(48) { i -> PersonPhoto(i, Modifier.aspectRatio(0.8f).clip(MaterialTheme.shapes.large), zoom = 0.4f) }
        item(span = { GridItemSpan(maxLineSpan) }) { UnderBar() }
    }
}

private fun ScrollIndicatorState.distanceTo(fraction: Float) = fraction * (contentSize - viewportSize).coerceAtLeast(0) - scrollOffset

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

@Composable
private fun UnderBar() = Spacer(Modifier.navigationBarsPadding())
