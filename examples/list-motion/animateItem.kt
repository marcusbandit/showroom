// animateItem, from the List motion page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.listmotion.animateitem

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun AnimateItemExample() {
    LivingList()
}

@Composable
private fun LivingList() {
    val rows = remember { mutableStateListOf(0, 1, 2, 3) }
    val state = rememberLazyListState()
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    var held by remember { mutableStateOf<Int?>(null) }
    var pulled by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    var landing by remember { mutableStateOf<Job?>(null) }
    // It springs into its place before it goes back to being an ordinary row.
    fun land() {
        landing = scope.launch {
            animate(pulled, 0f, 0f, spring(0.7f, 420f)) { v, _ -> pulled = v }
            held = null
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledIconButton(
                { (0..15).firstOrNull { it !in rows }?.let { rows.add(minOf(1, rows.size), it) } }, IconButtonDefaults.shapes(),
                enabled = rows.size < MostRows,
            ) { Sym(R.drawable.sym_add, description = "Add") }
            FilledTonalIconButton({ if (rows.isNotEmpty()) rows.removeAt(rows.size / 2) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
            FilledTonalIconButton({ rows.shuffle() }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
        }
        LazyColumn(
            Modifier.fillMaxWidth().height(64.dp * MostRows + 6.dp * (MostRows - 1)), state, userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(rows, key = { it }) { person ->
                val mine = held == person
                val lift by animateFloatAsState(if (mine) 1f else 0f, motion.fastSpatialSpec(), label = "lift")
                val color by animateColorAsState(
                    if (mine) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest, motion.fastEffectsSpec(), label = "color",
                )
                Surface(
                    Modifier.fillMaxWidth().zIndex(if (mine) 1f else 0f)
                        .then(
                            if (mine) Modifier else Modifier.animateItem(motion.defaultEffectsSpec(), motion.defaultSpatialSpec(), motion.fastEffectsSpec()),
                        )
                        .graphicsLayer {
                            if (mine) translationY = pulled
                            scaleX = 1f + lift * 0.03f
                            scaleY = 1f + lift * 0.03f
                        },
                    RoundedCornerShape((20f + lift * 12f).coerceAtLeast(0f).dp), color,
                ) {
                    Row(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
                        Text(
                            name(person), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                            Modifier.size(48.dp).keepsTouch().pointerInput(person) {
                                detectDragGestures(
                                    onDragStart = {
                                        landing?.cancel()
                                        if (held != person) pulled = 0f
                                        held = person
                                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                    },
                                    onDragEnd = { land(); haptics.performHapticFeedback(HapticFeedbackType.GestureEnd) },
                                    onDragCancel = { land() },
                                ) { change, by ->
                                    change.consume()
                                    pulled += by.y
                                    val shown = state.layoutInfo.visibleItemsInfo
                                    val me = shown.firstOrNull { it.key == person } ?: return@detectDragGestures
                                    val middle = me.offset + me.size / 2 + pulled
                                    val over = shown.firstOrNull { it.key != person && middle > it.offset && middle < it.offset + it.size } ?: return@detectDragGestures
                                    val from = rows.indexOf(person)
                                    val to = rows.indexOf(over.key as Int)
                                    if (from < 0 || to < 0) return@detectDragGestures
                                    // The first row drags the scroll along when it moves, unless it is told to stay.
                                    if (from == state.firstVisibleItemIndex || to == state.firstVisibleItemIndex) {
                                        state.requestScrollToItem(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
                                    }
                                    rows.add(to, rows.removeAt(from))
                                    pulled += (me.offset - over.offset).toFloat()
                                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                }
                            },
                            Alignment.Center,
                        ) { Sym(R.drawable.sym_drag_handle, description = "Reorder") }
                    }
                }
            }
        }
    }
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

data class Person(val name: String, val note: String)

fun Modifier.keepsTouch() = pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }

private const val MostRows = 6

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
}
