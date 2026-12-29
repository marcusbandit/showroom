// Surface, from the Surface page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.surface.surface

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SurfaceExample() {
    Flow(gap = 16.dp) {
        val size = Modifier.size(112.dp)
        Surface(size, MaterialTheme.shapes.extraLarge, MaterialTheme.colorScheme.secondaryContainer) {
            Box(contentAlignment = Alignment.Center) { Sym(R.drawable.sym_layers) }
        }
        var count by remember { mutableIntStateOf(0) }
        val touch = remember { MutableInteractionSource() }
        Surface(
            onClick = { count++ }, modifier = size, shape = springyShape(touch, 28.dp, 56.dp),
            color = MaterialTheme.colorScheme.primary, interactionSource = touch,
        ) {
            AnimatedContent(
                count, contentAlignment = Alignment.Center, label = "count",
                transitionSpec = { slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut() },
            ) { Box(Modifier.fillMaxSize(), Alignment.Center) { Text("$it", style = MaterialTheme.typography.displaySmallEmphasized) } }
        }
        var selected by remember { mutableStateOf(true) }
        val line by animateDpAsState(if (selected) 6.dp else 0.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "line")
        Surface(
            selected = selected, onClick = { selected = !selected }, modifier = size, shape = CircleShape,
            border = if (line > 0.5.dp) BorderStroke(line, MaterialTheme.colorScheme.primary) else null,
        ) { PersonPhoto(2, Modifier.fillMaxSize(), zoom = 0.7f, contentDescription = name(2)) }
        var checked by remember { mutableStateOf(false) }
        val corner by animateDpAsState(if (checked) 56.dp else 20.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "corner")
        val color by animateColorAsState(
            if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.motionScheme.defaultEffectsSpec(), label = "color",
        )
        Surface(
            checked = checked, onCheckedChange = { checked = it }, modifier = size,
            shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)), color = color,
            contentColor = if (checked) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onTertiaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Sym(if (checked) R.drawable.sym_wb_sunny_fill else R.drawable.sym_wb_sunny, Modifier.size(40.dp), description = "Light")
            }
        }
    }
}

@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun springyShape(touch: MutableInteractionSource, rest: Dp, pressed: Dp): Shape {
    val down by touch.collectIsPressedAsState()
    val corner by animateDpAsState(if (down) pressed else rest, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
    return RoundedCornerShape(corner.coerceAtLeast(0.dp))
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

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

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
