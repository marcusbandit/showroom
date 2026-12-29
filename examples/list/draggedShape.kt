// draggedShape, from the List page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.list.draggedshape

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun DraggedShapeExample() {
    ReorderList(6)
}

@Composable
private fun ReorderList(count: Int) {
    val order = remember { mutableStateListOf<Int>().apply { addAll(0 until count) } }
    var top by remember { mutableIntStateOf(-1) }
    Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        // Rows never change place in the column. Each is only drawn where its slot is, so nothing is rebuilt mid drag.
        repeat(count) { id -> ReorderRow(id, order, top == id) { top = id } }
    }
}

@Composable
private fun ReorderRow(id: Int, order: MutableList<Int>, onTop: Boolean, onGrab: () -> Unit) {
    val slot = order.indexOf(id)
    val at = remember { Animatable(id.toFloat()) }
    var held by remember { mutableStateOf(false) }
    var pitch by remember { mutableFloatStateOf(1f) }
    var done by remember { mutableStateOf(id == 1) }
    val touch = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val feel = LocalHapticFeedback.current
    val gap = with(LocalDensity.current) { ListItemDefaults.SegmentedGap.toPx() }
    val settle = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(slot, held) { if (!held) at.animateTo(slot.toFloat(), settle) }

    fun moveTo(target: Int) {
        val from = order.indexOf(id)
        if (target == from || target !in order.indices) return
        order.add(target, order.removeAt(from))
        feel.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    SegmentedListItem(
        checked = done,
        onCheckedChange = { done = it },
        shapes = ListItemDefaults.segmentedShapes(slot, order.size),
        modifier = Modifier.zIndex(if (onTop) 1f else 0f)
            .onSizeChanged { pitch = it.height + gap }
            .graphicsLayer { translationY = (at.value - id) * pitch },
        leadingContent = { Checkbox(done, null) },
        trailingContent = {
            Box(
                Modifier.size(48.dp)
                    .semantics {
                        contentDescription = "Reorder"
                        customActions = listOf(
                            CustomAccessibilityAction("Move up") { moveTo(order.indexOf(id) - 1); true },
                            CustomAccessibilityAction("Move down") { moveTo(order.indexOf(id) + 1); true },
                        )
                    }
                    .keepsTouch().pointerInput(id) {
                        var y = 0f
                        val drag = DragInteraction.Start()
                        fun drop() { held = false; scope.launch { touch.emit(DragInteraction.Stop(drag)) } }
                        detectVerticalDragGestures(
                            onDragStart = {
                                y = at.value
                                held = true
                                onGrab()
                                feel.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                scope.launch { touch.emit(drag) }
                            },
                            onDragEnd = ::drop,
                            onDragCancel = ::drop,
                        ) { change, by ->
                            change.consume()
                            y = (y + by / pitch).coerceIn(-0.25f, order.size - 0.75f)
                            val now = y
                            scope.launch { at.snapTo(now) }
                            moveTo(now.roundToInt())
                        }
                    },
                Alignment.Center,
            ) { Sym(R.drawable.sym_drag_handle) }
        },
        interactionSource = touch,
    ) { Text(Sample.tasks[id], maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

fun Modifier.keepsTouch() = pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

object Sample {
    val tasks: List<String> = listOf(
        "Buy groceries",
        "Pay rent",
        "Call the dentist",
        "Send invoice",
        "Pick up laundry",
        "Book flight",
        "Renew passport",
        "Pay electric bill",
        "Reply to email",
        "Schedule car service"
    )
}
