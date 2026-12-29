// rememberSplineBasedDecay, from the Drag and fling page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dragandfling.remembersplinebaseddecay

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun RememberSplineBasedDecayExample() {
    ThrownCard()
}

@Composable
private fun ThrownCard() {
    val scope = rememberCoroutineScope()
    val place = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val decay = rememberSplineBasedDecay<Offset>()
    var box by remember { mutableStateOf(IntSize.Zero) }
    var held by remember { mutableStateOf(false) }
    val lift by animateFloatAsState(if (held) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "lift")
    val spots = MaterialTheme.colorScheme.surfaceContainerHighest
    val card = CardSize
    val density = LocalDensity.current
    val stops = remember(box) {
        with(density) {
            val x = (box.width - card.width.toPx()) / 2 - 16.dp.toPx()
            val y = (box.height - card.height.toPx()) / 2 - 16.dp.toPx()
            listOf(Offset.Zero, Offset(-x, -y), Offset(x, -y), Offset(-x, y), Offset(x, y))
        }
    }
    Box(
        Modifier.fillMaxWidth().height(440.dp).onSizeChanged { box = it }.drawBehind {
            stops.forEach { drawCircle(spots, 14.dp.toPx(), center + it) }
        },
        Alignment.Center,
    ) {
        Box(
            Modifier.graphicsLayer {
                translationX = place.value.x
                translationY = place.value.y
                rotationZ = (place.velocity.x / 160f).coerceIn(-18f, 18f)
                val s = 1f + lift * 0.07f
                scaleX = s
                scaleY = s
                shadowElevation = (3f + lift * 14f).dp.toPx()
                shape = RoundedCornerShape(28.dp)
                clip = true
            }.size(card.width, card.height).keepsTouch().pointerInput(stops) {
                val speed = VelocityTracker()
                var at = Offset.Zero
                fun land(v: Velocity) {
                    held = false
                    val throwing = Offset(v.x, v.y)
                    // Where it would slide to on its own decides which spot takes it.
                    val end = decay.calculateTargetValue(Offset.VectorConverter, place.value, throwing)
                    val spot = stops.minBy { (it - end).getDistance() }
                    scope.launch { place.animateTo(spot, spring(0.62f, 220f, Offset(0.5f, 0.5f)), throwing) }
                }
                detectDragGestures(
                    onDragStart = { held = true; speed.resetTracking(); at = place.value },
                    onDragEnd = { land(speed.calculateVelocity()) },
                    onDragCancel = { land(Velocity.Zero) },
                ) { change, by ->
                    change.consume()
                    at += by
                    // The card moves under the finger, so its own position is what has a speed.
                    speed.addPosition(change.uptimeMillis, at)
                    scope.launch { place.snapTo(at) }
                }
            },
        ) { PersonPhoto(2, Modifier.fillMaxSize(), contentDescription = name(2)) }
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

private val CardSize = DpSize(120.dp, 160.dp)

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
