// CornerBasedShape, from the Corner scale page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.cornerscale.cornerbasedshape

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt

@Composable
fun CornerBasedShapeExample() {
    CornerDial()
}

@Composable
private fun CornerDial() {
    val steps = corners()
    var at by remember { mutableIntStateOf(6) }
    val radius by animateDpAsState(steps[at].radius ?: 110.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "radius")
    Stack(gap = 16.dp) {
        PersonPhoto(
            3, Modifier.widthIn(max = 420.dp).fillMaxWidth().height(220.dp).clip(RoundedCornerShape(radius.coerceAtLeast(0.dp))),
        )
        Slider(at.toFloat(), { at = it.roundToInt() }, Modifier.widthIn(max = 420.dp), valueRange = 0f..9f, steps = 8)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(steps[at].name, style = MaterialTheme.typography.labelLargeEmphasized)
            Tag(steps[at].value)
        }
    }
}

@Composable
private fun corners(): List<Corner> {
    val density = LocalDensity.current
    val s = MaterialTheme.shapes
    return remember(s, density) {
        fun named(name: String, shape: CornerBasedShape) =
            Corner(name, shape, with(density) { shape.topStart.toPx(Size(4000f, 4000f), this).toDp() })
        listOf(
            Corner("none", s.none, 0.dp),
            named("extraSmall", s.extraSmall),
            named("small", s.small),
            named("medium", s.medium),
            named("large", s.large),
            named("largeIncreased", s.largeIncreased),
            named("extraLarge", s.extraLarge),
            named("extraLargeIncreased", s.extraLargeIncreased),
            named("extraExtraLarge", s.extraExtraLarge),
            Corner("full", s.full, null),
        )
    }
}

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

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

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
