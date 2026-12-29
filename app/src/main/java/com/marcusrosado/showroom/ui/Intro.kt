package com.marcusrosado.showroom.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateBounds
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Specimen
import com.marcusrosado.showroom.TileScope
import com.marcusrosado.showroom.data.People
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Remembers that the intro was seen, so only the first launch opens it. */
class IntroStore(context: Context) {
    private val memory = context.getSharedPreferences("intro", Context.MODE_PRIVATE)
    val seen: Boolean get() = memory.getBoolean("seen", false)
    fun done() = memory.edit().putBoolean("seen", true).apply()
}

private const val Welcome = 0
private const val Hold = 1
const val Photos = 2

/** What the app has, how to hand it to an agent, and what photos are for before Android asks about them. */
@Composable
fun Intro(
    people: People, seam: Seam?, start: Int, first: Boolean, arrived: () -> Boolean, onCopy: (Element, Specimen) -> Unit, onDone: () -> Unit,
) {
    val leave = LocalBack.current ?: {}
    val done = { onDone(); leave() }
    val pages = rememberPagerState(start) { 3 }
    val scope = rememberCoroutineScope()
    val go: (Int) -> Unit = { scope.launch { pages.animateScrollToPage(it) } }
    val page by remember { derivedStateOf { pages.targetPage } }

    // A step back while there is one. On the page it was opened at, back is the overlay's or Android's.
    PredictiveBackHandler(page > start) { events ->
        val from = page
        try {
            events.collect { pages.scrollToPage(from, -0.2f * it.progress) }
            go(from - 1)
        } catch (e: CancellationException) {
            go(from)
            throw e
        }
    }

    val activity = LocalActivity.current
    val context = LocalContext.current
    var shut by rememberSaveable { mutableStateOf(false) }
    var allowed by remember { mutableStateOf(people.allowed) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        people.refresh()
        allowed = people.allowed
        // Android has stopped showing its question, so only its settings can help.
        shut = !allowed && People.Permissions.none { activity?.shouldShowRequestPermissionRationale(it) == true }
    }
    LifecycleResumeEffect(people) {
        allowed = people.allowed
        onPauseOrDispose { }
    }

    IntroLayout(
        seam = seam,
        show = {
            HorizontalPager(pages, Modifier.fillMaxSize(), beyondViewportPageCount = 1) { p ->
                when (p) {
                    Welcome -> Box {
                        Wall()
                        BarShade()
                    }
                    Hold -> Try(onCopy)
                    else -> Faces()
                }
            }
        },
        say = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp)) {
                AnimatedContent(page, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "words") { p ->
                    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                        if (p == Welcome) Logo(Modifier.size(72.dp), arrived())
                        Text(
                            when (p) {
                                Welcome -> "All of Material 3 Expressive"
                                Hold -> "Hold an example for your agent"
                                else -> "Show people from your photos"
                            },
                            style = MaterialTheme.typography.headlineLargeEmphasized,
                        )
                        if (p == Photos) PhotoWords(people, allowed)
                    }
                }
            }
        },
        actions = {
            Row(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                val height = ButtonDefaults.MediumContainerHeight
                val asking = page == Photos && !allowed
                AnimatedVisibility(asking, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
                    OutlinedButton(done, ButtonDefaults.shapesFor(height), Modifier.padding(end = 8.dp).heightIn(min = height)) { Text("Not now") }
                }
                Button(
                    onClick = {
                        when {
                            page < Photos -> go(page + 1)
                            !asking -> done()
                            shut -> context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                            )
                            else -> ask.launch(People.Permissions)
                        }
                    },
                    shapes = ButtonDefaults.shapesFor(height),
                    modifier = Modifier.weight(1f).heightIn(min = height),
                ) {
                    Text(
                        when {
                            page < Photos -> "Next"
                            !asking -> "Done"
                            shut -> "Open settings"
                            else -> "Allow access"
                        },
                    )
                }
            }
        },
        out = {
            if (!first) {
                FilledTonalIconButton(done, IconButtonDefaults.shapes(), Modifier.padding(12.dp)) { Sym(R.drawable.sym_close, description = "Close") }
            } else if (page < Photos) {
                // The last page has a way on of its own.
                Surface(Modifier.padding(12.dp), RoundedCornerShape(50), MaterialTheme.colorScheme.surfaceContainerHighest) {
                    TextButton(done, ButtonDefaults.shapes()) { Text("Skip") }
                }
            }
        },
    )
}

@Composable
private fun PhotoWords(people: People, allowed: Boolean) {
    val looking by people.looking.collectAsStateWithLifecycle()
    val found = LocalPeople.current.isNotEmpty()
    when {
        !allowed -> Text(
            "Showroom looks for faces in your newest photos. This happens on your phone, and no photo leaves it.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge,
        )
        found -> Unit
        looking -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LoadingIndicator(Modifier.size(32.dp))
            Text("Looking for faces", style = MaterialTheme.typography.bodyLarge)
        }
        else -> Text("No faces found", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
    }
}

private val WallTiles = listOf(
    "carousel", "fab", "wavy-progress", "switch", "shape-morph", "split-button", "loading-indicator", "slider", "button-group", "floating-toolbar",
    "material-shapes", "navigation-bar", "chip", "time-picker",
)

/** Tiles from all over the app, running past both edges. */
@Composable
private fun Wall() {
    val beat = remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            delay(420)
            beat.intValue++
        }
    }
    val tiles = remember { WallTiles.mapNotNull { Catalog.byId[it] } }
    Layout(
        modifier = Modifier.fillMaxSize().clipToBounds().clearAndSetSemantics { },
        content = {
            tiles.forEachIndexed { i, element ->
                val own = remember(i) { derivedStateOf { (beat.intValue + i * 2) / 5 } }
                val scope = remember(own) { TileScope(own) }
                Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, border = MaterialTheme.colorScheme.edge) {
                    Deaf(Modifier.fillMaxSize().consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp))) { element.tile(scope) }
                }
            }
        },
    ) { measurables, constraints ->
        val gap = 8.dp.roundToPx()
        val height = 140.dp.roundToPx()
        // As many columns as fit, so a wide pane gets more of them and not wider ones.
        val columns = (constraints.maxWidth / 172.dp.roundToPx()).coerceIn(2, 4)
        val width = (constraints.maxWidth - gap * (columns + 1)) / columns
        val placeables = measurables.map { it.measure(Constraints.fixed(width, height)) }
        val perColumn = (placeables.size + columns - 1) / columns
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEachIndexed { i, tile ->
                val column = i % columns
                val full = perColumn * (height + gap) - gap
                val top = (constraints.maxHeight - full) / 2 + (if (column % 2 == 0) -height / 4 else height / 4)
                tile.place(gap + column * (width + gap), top + i / columns * (height + gap))
            }
        }
    }
}

/** A real example, and the message it ends up in once it is held. */
@Composable
private fun Try(onCopy: (Element, Specimen) -> Unit) {
    val element = Catalog.byId.getValue("button")
    val specimen = element.specimens.first()
    var held by rememberSaveable { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(PictureInsets).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        Arrangement.spacedBy(24.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        Stage(specimen, Modifier.widthIn(max = 480.dp), { 0f }, {}) { held = true; onCopy(element, specimen) }
        Surface(
            Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(start = 40.dp), RoundedCornerShape(28.dp, 28.dp, 6.dp, 28.dp),
            MaterialTheme.colorScheme.primaryContainer,
        ) {
            FlowRow(Modifier.padding(20.dp, 16.dp), Arrangement.spacedBy(6.dp), Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Text("Please use")
                val fill by animateColorAsState(
                    if (held) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                    motion.defaultEffectsSpec(), label = "fill",
                )
                Surface(shape = CircleShape, color = fill, contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Box(Modifier.animateContentSize(motion.defaultSpatialSpec()).heightIn(min = 32.dp).widthIn(min = 56.dp).padding(horizontal = 12.dp), Alignment.Center) {
                        if (held) Text("Showroom\u2019s ${element.name}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                "where the old button is".split(' ').forEach { Text(it) }
            }
        }
    }
}

private val FaceShapes = listOf(
    MaterialShapes.Cookie9Sided, MaterialShapes.Pill, MaterialShapes.Clover4Leaf, MaterialShapes.Arch, MaterialShapes.Sunny, MaterialShapes.Cookie4Sided,
)

/** Drawn figures, that turn into people as soon as there are any. */
@Composable
private fun Faces() = Crossfade(LocalPeople.current.isNotEmpty(), Modifier.fillMaxSize(), label = "faces") {
    key(it) {
        Layout(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(PictureInsets).padding(24.dp),
            content = { FaceShapes.forEachIndexed { i, shape -> PersonPhoto(i, Modifier.aspectRatio(1f).clip(shape.toShape()), zoom = 0.7f) } },
        ) { measurables, constraints ->
            val gap = 12.dp.roundToPx()
            // Two by three or three by two, whichever makes them larger.
            val upright = minOf((constraints.maxWidth - gap) / 2, (constraints.maxHeight - gap * 2) / 3)
            val lying = minOf((constraints.maxWidth - gap * 2) / 3, (constraints.maxHeight - gap) / 2)
            val side = maxOf(upright, lying).coerceIn(0, 180.dp.roundToPx())
            val columns = if (upright >= lying) 2 else 3
            val rows = 6 / columns
            val left = (constraints.maxWidth - side * columns - gap * (columns - 1)) / 2
            val top = (constraints.maxHeight - side * rows - gap * (rows - 1)) / 2
            val faces = measurables.map { m -> m.measure(Constraints.fixed(side, side)) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                faces.forEachIndexed { i, face -> face.place(left + i % columns * (side + gap), top + i / columns * (side + gap)) }
            }
        }
    }
}

/** What the picture itself runs under, and what is to be touched or looked at in it does not. */
private val PictureInsets @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)

/**
 * The same four parts at every size and bend. Upright the picture stands over the words. On a wide
 * window it gets the right half, and on a phone bent like a laptop everything above the crease.
 */
@Composable
private fun IntroLayout(
    seam: Seam?, show: @Composable () -> Unit, say: @Composable () -> Unit, actions: @Composable () -> Unit, out: @Composable () -> Unit,
) {
    val insets = WindowInsets.safeDrawing
    LookaheadScope {
        Layout(
            contents = listOf(show, say, actions, out).map { part ->
                { Box(if (part === out) Modifier else Modifier.animateBounds(this@LookaheadScope)) { part() } }
            },
            modifier = Modifier.fillMaxSize(),
        ) { (showPart, sayPart, actionsPart, outPart), constraints ->
            val w = constraints.maxWidth
            val h = constraints.maxHeight
            val left = insets.getLeft(this, layoutDirection)
            val right = w - insets.getRight(this, layoutDirection)
            val top = insets.getTop(this)
            val bottom = h - insets.getBottom(this)
            val lying = seam?.takeIf { !it.vertical }?.bounds
            val beside = lying == null && (seam != null || w >= 600.dp.roundToPx())
            val end = if (beside) seam?.bounds?.left ?: (w / 2) else right
            val from = lying?.bottom ?: top
            fun words(room: Int) = Constraints(minWidth = end - left, maxWidth = end - left, maxHeight = room.coerceAtLeast(0))
            val a = actionsPart.first().measure(words(bottom - from))
            // Upright, the picture always keeps a good third.
            val room = if (beside || lying != null) bottom - from - a.height else (bottom - top) * 2 / 3 - a.height
            val s = sayPart.first().measure(words(room))
            val x = if (beside) seam?.bounds?.right ?: (w / 2) else 0
            // To the edges of the window, under the clock too.
            val under = if (beside) h else lying?.top ?: (bottom - a.height - s.height)
            val p = showPart.first().measure(Constraints.fixed((w - x).coerceAtLeast(0), under.coerceAtLeast(0)))
            val o = outPart.first().measure(Constraints())
            layout(w, h) {
                p.place(x, 0)
                s.place(left, if (beside) (bottom - a.height - s.height + from) / 2 else if (lying != null) from else bottom - a.height - s.height)
                a.place(left, bottom - a.height)
                o.place(right - o.width, top)
            }
        }
    }
}
