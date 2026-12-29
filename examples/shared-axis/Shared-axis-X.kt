// Shared axis X, from the Shared axis page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.sharedaxis.sharedaxisx

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SharedAxisXExample() {
    AxisSteps(Axis.X)
}

@Composable
private fun AxisSteps(axis: Axis) {
    var step by remember { mutableIntStateOf(0) }
    var forward by remember { mutableStateOf(true) }
    val spec = axisTransform(axis, forward)
    val icons = when (axis) {
        Axis.X -> R.drawable.sym_arrow_back to R.drawable.sym_arrow_forward
        Axis.Y -> R.drawable.sym_arrow_upward to R.drawable.sym_arrow_downward
        Axis.Z -> R.drawable.sym_zoom_out to R.drawable.sym_zoom_in
    }
    Stack(Modifier.widthIn(max = 420.dp).fillMaxWidth(), gap = 20.dp) {
        AnimatedContent(
            step, Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
            transitionSpec = { spec }, label = "axis",
        ) { i ->
            Row(Modifier.fillMaxSize().padding(20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                val shape = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Arch)[i.mod(4)]
                PersonPhoto(i.mod(16), Modifier.size(112.dp).clip(shape.toShape()), zoom = 0.6f)
                Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                    Text(name(i), style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(Sample.people[i.mod(16)].note, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalIconButton({ forward = false; step-- }, IconButtonDefaults.shapes()) { Sym(icons.first, description = "Previous") }
            FilledIconButton({ forward = true; step++ }, IconButtonDefaults.shapes()) { Sym(icons.second, description = "Next") }
        }
    }
}

data class Person(val name: String, val note: String)

private enum class Axis { X, Y, Z }

@Composable
private fun axisTransform(axis: Axis, forward: Boolean): ContentTransform {
    val motion = MaterialTheme.motionScheme
    val shift = with(LocalDensity.current) { 48.dp.roundToPx() } * if (forward) 1 else -1
    val enter = fadeIn(tween(210, 60, LinearOutSlowInEasing))
    val exit = fadeOut(tween(90, easing = FastOutLinearInEasing))
    return when (axis) {
        Axis.X -> (slideInHorizontally(motion.defaultSpatialSpec()) { shift } + enter) togetherWith
            (slideOutHorizontally(motion.defaultSpatialSpec()) { -shift } + exit)
        Axis.Y -> (slideInVertically(motion.defaultSpatialSpec()) { shift } + enter) togetherWith
            (slideOutVertically(motion.defaultSpatialSpec()) { -shift } + exit)
        Axis.Z -> (scaleIn(motion.defaultSpatialSpec(), if (forward) 0.8f else 1.12f) + enter) togetherWith
            (scaleOut(motion.defaultSpatialSpec(), if (forward) 1.12f else 0.8f) + exit)
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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
