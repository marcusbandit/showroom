// SharedTransitionLayout, from the Container transform page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.containertransform.sharedtransitionlayout

import androidx.activity.compose.PredictiveBackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SharedTransitionLayoutExample() {
    PhotoGrowsHere()
}

@Composable
private fun PhotoGrowsHere() {
    // Seekable, so a back gesture can hold the transition anywhere between the two screens.
    val state = remember { SeekableTransitionState<Int?>(null) }
    val transition = rememberTransition(state, label = "photo")
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val grid = rememberLazyGridState()
    val open = state.targetState != null || state.currentState != null
    PredictiveBackHandler(open) { progress ->
        try {
            progress.collect { state.seekTo(it.progress, targetState = null) }
            state.animateTo(null)
        } catch (e: CancellationException) {
            scope.launch { state.animateTo(state.currentState) }
            throw e
        }
    }
    val bounds = BoundsTransform { _, _ -> motion.defaultSpatialSpec() }
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        transition.AnimatedContent(
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.defaultEffectsSpec()) },
        ) { person ->
            if (person == null) {
                Scaffold(topBar = { TopAppBar({ Text("Saved") }, navigationIcon = { BackButton() }) }) { inner ->
                    LazyVerticalGrid(
                        GridCells.Adaptive(96.dp), Modifier.fillMaxSize().padding(top = inner.calculateTopPadding()), grid,
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp + inner.calculateBottomPadding()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(32) { i ->
                            PersonPhoto(
                                i,
                                Modifier.aspectRatio(1f)
                                    .sharedBounds(
                                        rememberSharedContentState("photo $i"), this@AnimatedContent,
                                        enter = fadeIn(), exit = fadeOut(), boundsTransform = bounds,
                                        resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                        clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp)),
                                    )
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = !open) { scope.launch { state.animateTo(i) } },
                                contentDescription = name(i),
                            )
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        PersonPhoto(
                            person,
                            Modifier.fillMaxWidth().height(360.dp)
                                .sharedBounds(
                                    rememberSharedContentState("photo $person"), this@AnimatedContent,
                                    enter = fadeIn(), exit = fadeOut(), boundsTransform = bounds,
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp)),
                                )
                                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
                            contentDescription = name(person),
                        )
                        Column(
                            Modifier.padding(20.dp).navigationBarsPadding().animateEnterExit(
                                slideInVertically(motion.defaultSpatialSpec()) { it / 3 } + fadeIn(motion.defaultEffectsSpec()),
                                fadeOut(motion.fastEffectsSpec()),
                            ),
                            Arrangement.spacedBy(8.dp),
                        ) {
                            Text(name(person), style = MaterialTheme.typography.headlineMediumEmphasized)
                            Tag(Sample.people[person.mod(Sample.people.size)].note)
                            Text(Sample.paragraph, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    BarShade(Modifier.renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f).animateEnterExit())
                    FilledTonalIconButton(
                        { scope.launch { state.animateTo(null) } }, IconButtonDefaults.shapes(),
                        Modifier.statusBarsPadding().padding(12.dp).renderInSharedTransitionScopeOverlay(zIndexInOverlay = 2f).animateEnterExit(),
                    ) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                }
            }
        }
    }
}

data class Person(val name: String, val note: String)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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

private fun name(i: Int) = Sample.people[i.mod(Sample.people.size)].name

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

@Composable
fun BarShade(modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme.surface
    Box(modifier.fillMaxWidth().height(88.dp).background(Brush.verticalGradient(listOf(c.copy(alpha = 0.6f), c.copy(alpha = 0f)))))
}

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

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

    val paragraph: String =
        "Typography shapes how clearly text reads at different sizes. " +
            "Consistent spacing, open counters, and balanced line height help the eye move across each line without strain. " +
            "Simple proportions keep headings, labels, and longer paragraphs legible on paper and on screens."
}
