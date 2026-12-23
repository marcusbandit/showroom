package com.marcusrosado.showroom.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Specimen

private val StageShape = RoundedCornerShape(28.dp)

/** An element's own page: every variant of it, each live in its own stage. */
@Composable
fun ElementScreen(element: Element, focus: String?, onColors: () -> Unit, onPick: (Element) -> Unit) {
    element.scene?.let { it(); return }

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

    Scaffold(
        modifier = Modifier.nestedScroll(behavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.page,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(element.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton() },
                actions = {
                    // Beside the list, the list's own bar already has it.
                    if (LocalBack.current != null) IconButton(onColors) { Sym(R.drawable.sym_palette, description = "Colors") }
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
                Stage(specimen) { if (i == target) glow.value else 0f }
            }
            item(key = "next") { Neighbours(element, onPick) }
        }
    }
}

@Composable
private fun Stage(specimen: Specimen, glow: () -> Float) {
    Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        Text(
            specimen.name,
            Modifier.padding(start = 8.dp, bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall,
        )
        val g = glow()
        Surface(
            Modifier.fillMaxWidth()
                .then(if (g > 0f) Modifier.border(3.dp, MaterialTheme.colorScheme.primary.copy(alpha = g), StageShape) else Modifier),
            shape = StageShape,
            color = if (specimen.raised) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            border = MaterialTheme.colorScheme.edge,
        ) {
            Box(
                if (specimen.bleed) Modifier.fillMaxWidth()
                else Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
                content = specimen.content,
            )
        }
    }
}

/** The elements before and after this one, so a tab can be walked through without going back. */
@Composable
private fun Neighbours(element: Element, onPick: (Element) -> Unit) {
    val all = Catalog.elements(Catalog.tabOf(element)).filter { it.scene == null }
    val i = all.indexOf(element)
    if (all.size < 2 || i < 0) return
    val before = all[(i - 1).mod(all.size)]
    val after = all[(i + 1).mod(all.size)]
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
