// FabPosition, from the Scaffold page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scaffold.fabposition

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateBounds
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun FabPositionExample() {
    MiniScreen(320.dp) {
        var at by remember { mutableIntStateOf(1) }
        val places = listOf(FabPosition.Start, FabPosition.Center, FabPosition.End, FabPosition.EndOverlay)
        val names = listOf("Start", "Center", "End", "Overlay")
        val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
        LookaheadScope {
            Scaffold(
                bottomBar = { BottomAppBar { Spacer(Modifier.weight(1f)) } },
                floatingActionButton = {
                    LargeFloatingActionButton(
                        { at = (at + 1) % places.size }, Modifier.animateBounds(this@LookaheadScope, boundsTransform = { _, _ -> motion }),
                    ) { Sym(R.drawable.sym_add, Modifier.size(36.dp), description = "Add") }
                },
                floatingActionButtonPosition = places[at],
            ) { inner ->
                Box(Modifier.fillMaxWidth().padding(inner).padding(top = 20.dp), Alignment.TopCenter) {
                    Choices(names, at, Modifier.padding(horizontal = 8.dp)) { at = it }
                }
            }
        }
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

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Choices(names: List<String>, picked: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) = Row(
    modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
) {
    names.forEachIndexed { i, label ->
        ToggleButton(
            checked = picked == i,
            onCheckedChange = { onPick(i) },
            modifier = Modifier.weight(1f),
            shapes = when (i) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            },
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) { Text(label, maxLines = 1, softWrap = false) }
    }
}

val LocalNavBar = compositionLocalOf { 0.dp }
