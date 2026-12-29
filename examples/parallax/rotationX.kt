// rotationX, from the Parallax page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.parallax.rotationx

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun RotationXExample() {
    Box(Modifier.fillMaxSize(), Alignment.Center) { TiltCard() }
}

@Composable
private fun TiltCard() {
    val scope = rememberCoroutineScope()
    val lean = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    Box(
        Modifier.size(260.dp, 330.dp)
            .pointerInput(Unit) {
                finger { at ->
                    val to = if (at == null) Offset.Zero else Offset(
                        (at.x / size.width * 2f - 1f).coerceIn(-1.2f, 1.2f), (at.y / size.height * 2f - 1f).coerceIn(-1.2f, 1.2f),
                    )
                    scope.launch { lean.animateTo(to, if (at == null) spring(0.3f, 180f) else spring(0.7f, 500f)) }
                }
            }
            .graphicsLayer {
                rotationY = lean.value.x * 14f
                rotationX = -lean.value.y * 14f
                cameraDistance = 14f * density
                shadowElevation = 10.dp.toPx()
                shape = RoundedCornerShape(36.dp)
                clip = true
            },
    ) {
        PersonPhoto(
            13,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = 1.18f
                scaleY = 1.18f
                translationX = -lean.value.x * 18.dp.toPx()
                translationY = -lean.value.y * 18.dp.toPx()
            },
            contentDescription = name(13),
        )
        Surface(
            Modifier.align(Alignment.BottomStart).padding(20.dp).graphicsLayer {
                translationX = lean.value.x * 14.dp.toPx()
                translationY = lean.value.y * 14.dp.toPx()
            },
            CircleShape, MaterialTheme.colorScheme.surface,
        ) { Text(name(13), Modifier.padding(horizontal = 18.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMediumEmphasized) }
    }
}

internal suspend fun PointerInputScope.finger(move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    drag(down.id) { it.consume(); move(it.position) }
    move(null)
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
