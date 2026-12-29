// transformable, from the Gestures page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.gestures.transformable

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun TransformableExample() {
    PinchPhoto()
}

@Composable
private fun PinchPhoto() {
    val scope = rememberCoroutineScope()
    val zoom = remember { Animatable(1f) }
    val turn = remember { Animatable(0f) }
    val pan = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val state = rememberTransformableState { by, move, spin ->
        scope.launch { zoom.snapTo((zoom.value * by).coerceIn(0.6f, 6f)) }
        scope.launch { turn.snapTo(turn.value + spin) }
        scope.launch { pan.snapTo(pan.value + move) }
    }
    val back = spring<Float>(0.6f, 260f)
    fun home() {
        scope.launch { zoom.animateTo(1f, back) }
        scope.launch { turn.animateTo((turn.value / 360f).roundToInt() * 360f, back) }
        scope.launch { pan.animateTo(Offset.Zero, spring(0.6f, 260f)) }
    }
    var room by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(state.isTransformInProgress) {
        if (state.isTransformInProgress) return@LaunchedEffect
        if (zoom.value < 1.02f) return@LaunchedEffect home()
        // Let go of further out than its own edge, it comes back to the edge.
        val x = room.width * (zoom.value - 1f) / 2
        val y = room.height * (zoom.value - 1f) / 2
        val at = pan.value
        pan.animateTo(Offset(at.x.coerceIn(-x, x), at.y.coerceIn(-y, y)), spring(0.8f, 260f))
    }
    Box(
        Modifier.fillMaxWidth().height(380.dp).onSizeChanged { room = it }.clipToBounds()
            .transformable(state, canPan = { zoom.value > 1.02f })
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { at ->
                        if (zoom.value > 1.05f) home()
                        else {
                            val middle = Offset(size.width / 2f, size.height / 2f)
                            scope.launch { zoom.animateTo(2.6f, back) }
                            scope.launch { pan.animateTo((middle - at) * 1.6f, spring(0.6f, 260f)) }
                        }
                    },
                )
            },
        Alignment.Center,
    ) {
        PersonPhoto(
            14,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = zoom.value
                scaleY = zoom.value
                rotationZ = turn.value
                translationX = pan.value.x
                translationY = pan.value.y
            }.padding(16.dp).clip(RoundedCornerShape(28.dp)),
            contentDescription = name(14),
        )
    }
}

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
