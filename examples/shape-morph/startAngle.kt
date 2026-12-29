// startAngle, from the Shape morph page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapemorph.startangle

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import kotlin.math.roundToInt

@Composable
fun StartAngleExample() {
    StartAngle()
}

@Composable
private fun StartAngle() {
    var angle by remember { mutableFloatStateOf(270f) }
    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf) }
    val run = rememberInfiniteTransition(label = "trim")
    val trim = run.animateFloat(0.12f, 0.96f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "trim")
    val bend = run.animateFloat(0f, 1f, infiniteRepeatable(tween(2700), RepeatMode.Reverse), label = "bend")
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.secondaryContainer
    Stack(gap = 20.dp) {
        Box(
            Modifier.size(200.dp).drawWithCache {
                val whole = Path()
                val part = Path()
                val measure = PathMeasure()
                val matrix = Matrix()
                val stroke = Stroke(14.dp.toPx(), cap = StrokeCap.Round)
                onDrawBehind {
                    morph.toPath(bend.value, whole, angle.roundToInt())
                    val side = size.minDimension - stroke.width
                    matrix.reset()
                    matrix.scale(side, side)
                    whole.transform(matrix)
                    whole.translate(size.center - whole.getBounds().center)
                    measure.setPath(whole, false)
                    part.rewind()
                    measure.getSegment(0f, measure.length * trim.value, part)
                    drawPath(whole, track, style = stroke)
                    drawPath(part, color, style = stroke)
                }
            },
        )
        Slider(angle, { angle = it }, Modifier.widthIn(max = 420.dp), valueRange = 1f..360f)
        Tag("${angle.roundToInt()}°")
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
