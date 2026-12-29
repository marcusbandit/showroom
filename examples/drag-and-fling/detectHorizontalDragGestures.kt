// detectHorizontalDragGestures, from the Drag and fling page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dragandfling.detecthorizontaldraggestures

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

@Composable
fun DetectHorizontalDragGesturesExample() {
    CardStack()
}

@Composable
private fun CardStack() {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val order = remember { mutableStateListOf(6, 7, 8, 9, 10, 11) }
    Box(Modifier.fillMaxWidth().height(380.dp), Alignment.Center) {
        (6..11).forEach { person ->
            key(person) {
                val depth = order.indexOf(person)
                val rank = animateFloatAsState(depth.toFloat(), spring(0.6f, 260f), label = "rank")
                val slide = remember { Animatable(0f) }
                Box(
                    Modifier.zIndex(-depth.toFloat()).size(230.dp, 300.dp)
                        .graphicsLayer {
                            val r = rank.value
                            translationX = slide.value
                            translationY = r.coerceAtMost(3.4f) * 15.dp.toPx() - 14.dp.toPx()
                            val s = 1f - r * 0.055f
                            scaleX = s
                            scaleY = s
                            alpha = (4f - r).coerceIn(0f, 1f)
                            rotationZ = slide.value / size.width * 14f + if (person % 2 == 0) r * 1.6f else -r * 1.6f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            shadowElevation = 4.dp.toPx()
                            shape = RoundedCornerShape(32.dp)
                            clip = true
                        }
                        .keepsTouch().pointerInput(depth == 0) {
                            if (depth != 0) return@pointerInput
                            val speed = VelocityTracker()
                            var at = 0f
                            fun drop(v: Float) {
                                val far = abs(at + v * 0.12f) > size.width * 0.45f
                                scope.launch {
                                    if (!far) {
                                        slide.animateTo(0f, spring(0.55f, 380f), v)
                                        return@launch
                                    }
                                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                    val way = sign(at + v * 0.12f)
                                    slide.animateTo(way * size.width * 1.25f, spring(1f, 700f), v)
                                    order.remove(person)
                                    order.add(person)
                                    slide.animateTo(0f, spring(0.75f, 260f))
                                }
                            }
                            detectHorizontalDragGestures(
                                onDragStart = { speed.resetTracking(); at = slide.value },
                                onDragEnd = { drop(speed.calculateVelocity().x) },
                                onDragCancel = { drop(0f) },
                            ) { change, by ->
                                change.consume()
                                at += by
                                speed.addPosition(change.uptimeMillis, Offset(at, 0f))
                                scope.launch { slide.snapTo(at) }
                            }
                        },
                ) {
                    PersonPhoto(person, Modifier.fillMaxSize(), zoom = 0.15f, contentDescription = name(person))
                    Surface(
                        Modifier.align(Alignment.BottomStart).padding(16.dp), CircleShape, MaterialTheme.colorScheme.surface,
                    ) {
                        Text(name(person), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMediumEmphasized)
                    }
                }
            }
        }
    }
}

fun Modifier.keepsTouch() = pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }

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
