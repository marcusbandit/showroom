package com.marcusrosado.showroom.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Sym
import kotlinx.coroutines.launch

@Stable
private class Task(val id: Int, val text: String, done: Boolean = false) {
    var done by mutableStateOf(done)
}

/** A line is drawn through the words, one row after the other. */
@Composable
private fun Struck(text: String, done: Boolean, style: TextStyle, maxLines: Int = Int.MAX_VALUE) {
    val c = MaterialTheme.colorScheme
    val line by animateFloatAsState(if (done) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "line")
    val ink by animateColorAsState(if (done) c.onSurfaceVariant else c.onSurface, label = "ink")
    var laid by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text, color = ink, style = style, maxLines = maxLines, overflow = TextOverflow.Ellipsis, onTextLayout = { laid = it },
        modifier = Modifier.drawWithContent {
            drawContent()
            val t = laid ?: return@drawWithContent
            var left = line * (0 until t.lineCount).sumOf { (t.getLineRight(it) - t.getLineLeft(it)).toDouble() }.toFloat()
            for (i in 0 until t.lineCount) {
                if (left <= 0f) break
                val wide = t.getLineRight(i) - t.getLineLeft(i)
                val y = mix(t.getLineTop(i), t.getLineBottom(i), 0.54f)
                drawLine(c.primary, Offset(t.getLineLeft(i), y), Offset(t.getLineLeft(i) + minOf(wide, left), y), 2.5.dp.toPx(), StrokeCap.Round)
                left -= wide
            }
        },
    )
}

/** Flat while nothing is done, rougher with every task, and a flower in the middle at the end. */
@Composable
private fun Ring(done: Int, count: Int, size: Dp, thick: Dp = 14.dp) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val all = count > 0 && done == count
    val part by animateFloatAsState(if (count == 0) 0f else done.toFloat() / count, motion.slowSpatialSpec(), label = "part")
    val stroke = with(LocalDensity.current) { Stroke(thick.toPx(), cap = StrokeCap.Round) }
    val spin by animateFloatAsState(if (all) 180f else 0f, motion.slowSpatialSpec(), label = "spin")
    Box(Modifier.size(size), Alignment.Center) {
        CircularWavyProgressIndicator(
            { part.coerceIn(0f, 1f) }, Modifier.fillMaxSize(), stroke = stroke, trackStroke = stroke, gapSize = thick * 0.7f,
            amplitude = Growing, wavelength = thick * 3.2f, waveSpeed = thick * 2,
        )
        val back by animateColorAsState(if (all) c.tertiary else c.surface, motion.defaultEffectsSpec(), label = "back")
        Box(Modifier.fillMaxSize(0.66f).shifting(if (all) 1 else 0, RingMiddle, { spin }).background(back))
        AnimatedContent(
            if (all) -1 else done,
            transitionSpec = {
                if (targetState < 0) scaleIn(motion.defaultSpatialSpec(), 0f) togetherWith fadeOut()
                else (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn()) togetherWith (slideOutVertically(motion.defaultSpatialSpec()) { -it } + fadeOut())
            },
            contentAlignment = Alignment.Center, label = "count",
        ) {
            if (it < 0) Sym(R.drawable.sym_check, Modifier.size(size * 0.36f), tint = c.onTertiary)
            else Text(
                "$it/$count", color = c.onSurface, maxLines = 1, softWrap = false,
                style = if (size > 160.dp) MaterialTheme.typography.displayMediumEmphasized else MaterialTheme.typography.headlineMediumEmphasized,
            )
        }
    }
}

private val Growing: (Float) -> Float = { if (it <= 0.05f) 0f else (0.35f + it).coerceAtMost(1f) }
private val RingMiddle = listOf(MaterialShapes.Circle, MaterialShapes.Flower)

@Composable
private fun TasksApp() {
    val tasks = remember { mutableStateListOf(*Sample.tasks.take(6).mapIndexed { i, t -> Task(i, t, i < 2) }.toTypedArray()) }
    var next by remember { mutableIntStateOf(100) }
    val list = rememberLazyListState()
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val done = tasks.count { it.done }
    val all = tasks.isNotEmpty() && done == tasks.size
    var parties by remember { mutableIntStateOf(0) }
    LaunchedEffect(all) {
        if (all) {
            parties++
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }
    val reorder = rememberReorder(list, movable = { it is Int }) { from, to ->
        val a = tasks.indexOfFirst { it.id == from }
        val b = tasks.indexOfFirst { it.id == to }
        if (a >= 0 && b >= 0) tasks.add(b, tasks.removeAt(a))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks", style = MaterialTheme.typography.titleLargeEmphasized) },
                navigationIcon = { BackButton() },
                actions = {
                    AnimatedVisibility(done > 0, enter = scaleIn(motion.defaultSpatialSpec()), exit = scaleOut()) {
                        IconButton(
                            {
                                val before = tasks.toList()
                                tasks.removeAll { it.done }
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                scope.launch {
                                    if (host.tell(Sample.notices[1])) {
                                        val since = tasks.filter { t -> before.none { it.id == t.id } }
                                        tasks.clear()
                                        tasks += before + since
                                    }
                                }
                            },
                            IconButtonDefaults.shapes(),
                        ) { Sym(R.drawable.sym_delete_sweep, description = "Clear done") }
                    }
                },
            )
        },
        bottomBar = {
            Add {
                tasks += Task(next++, it)
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                scope.launch { list.animateScrollToItem(tasks.size) }
            }
        },
        snackbarHost = { SnackbarHost(host) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val ring = minOf(maxWidth * 0.56f, maxHeight * 0.5f, 260.dp)
            LazyColumn(
                state = list, modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap), horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item(key = "ring") { Box(Modifier.padding(top = 8.dp, bottom = 24.dp)) { Ring(done, tasks.size, ring) } }
                itemsIndexed(tasks, key = { _, t -> t.id }) { i, t ->
                    SegmentedListItem(
                        checked = t.done,
                        onCheckedChange = {
                            haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                            t.done = it
                        },
                        shapes = ListItemDefaults.segmentedShapes(i, tasks.size),
                        modifier = reorderRow(reorder, t.id).widthIn(max = 640.dp),
                        colors = ListItemDefaults.segmentedColors(selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        leadingContent = { Checkbox(t.done, null) },
                        trailingContent = {
                            Box(Modifier.size(48.dp).reorderHandle(reorder, t.id), Alignment.Center) { Sym(R.drawable.sym_drag_handle, description = "Move") }
                        },
                    ) { Struck(t.text, t.done, MaterialTheme.typography.titleMedium) }
                }
            }
            Celebration(parties, Modifier.fillMaxSize(), Offset(0.5f, 0.25f))
        }
    }
}

@Composable
private fun Add(onAdd: (String) -> Unit) {
    val field = rememberTextFieldState()
    val ready = field.text.isNotBlank()
    val add = {
        if (field.text.isNotBlank()) {
            onAdd(field.text.toString().trim())
            field.clearText()
        }
    }
    Row(
        Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)).padding(horizontal = 16.dp, vertical = 12.dp),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        TextField(
            field, Modifier.weight(1f, fill = false).widthIn(max = 560.dp).fillMaxWidth(), placeholder = { Text("New task") },
            lineLimits = TextFieldLineLimits.SingleLine, shape = RoundedCornerShape(28.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            onKeyboardAction = KeyboardActionHandler { add() },
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh, unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
        FilledIconButton(add, IconButtonDefaults.shapes(), Modifier.size(56.dp), enabled = ready) { Sym(R.drawable.sym_add, Modifier.size(28.dp), "Add") }
    }
}

internal val TasksScene = scene(
    name = "Tasks",
    icon = R.drawable.sym_checklist,
    keywords = "todo list checkbox reorder progress celebrate",
    tile = {
        val step = beat % 5
        val done = step.coerceAtMost(3)
        Box(Modifier.fillMaxSize().clipToBounds()) {
            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Ring(done, 3, 144.dp, 10.dp)
                Column(Modifier.weight(1f), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    repeat(3) { i ->
                        SegmentedListItem(
                            shapes = ListItemDefaults.segmentedShapes(i, 3),
                            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            leadingContent = { Checkbox(i < done, null) },
                        ) { Struck(Sample.tasks[i], i < done, MaterialTheme.typography.labelLarge, maxLines = 1) }
                    }
                }
            }
            Celebration(beat / 5 + if (step >= 3) 1 else 0, Modifier.fillMaxSize(), Offset(0.25f, 0.5f))
        }
    },
) { TasksApp() }
