// HorizontalPager, from the Pager page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.pager.horizontalpager

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.abs

@Composable
fun HorizontalPagerExample() {
    TurningPager()
}

@Composable
private fun TurningPager() {
    var turn by remember { mutableStateOf(Turn.Cube) }
    val state = rememberPagerState { 7 }
    Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        Choice(Turn.entries.map { it.label }, turn.ordinal) { turn = Turn.entries[it] }
        HorizontalPager(state, Modifier.fillMaxWidth(), PaddingValues(horizontal = 48.dp), beyondViewportPageCount = 2) { page ->
            PersonPhoto(
                page + 1,
                Modifier.zIndex(if (turn == Turn.Stack || turn == Turn.Depth) -page.toFloat() else 0f).fillMaxWidth().height(320.dp).graphicsLayer {
                    // Above 0 the page has gone to the left, below 0 it is still to come.
                    val off = state.away(page)
                    val far = abs(off).coerceAtMost(1f)
                    cameraDistance = 18f * density
                    when (turn) {
                        Turn.Cube -> {
                            transformOrigin = TransformOrigin(if (off < 0) 0f else 1f, 0.5f)
                            rotationY = -off.coerceIn(-1f, 1f) * 72f
                        }
                        Turn.Depth -> if (off < 0) {
                            translationX = off * size.width
                            scaleX = 1f - far * 0.25f
                            scaleY = scaleX
                            alpha = 1f - far
                        }
                        Turn.Stack -> if (off < 0) {
                            val back = (-off).coerceAtMost(3f)
                            translationX = off * size.width + back * 18.dp.toPx()
                            scaleX = 1f - back * 0.08f
                            scaleY = scaleX
                            alpha = (3f - back).coerceIn(0f, 1f)
                        } else {
                            rotationZ = -off * 10f
                        }
                        Turn.Flip -> {
                            translationX = off * size.width
                            rotationY = off * 180f
                            alpha = if (abs(off) < 0.5f) 1f else 0f
                        }
                    }
                    shape = RoundedCornerShape(32.dp)
                    clip = true
                },
                contentDescription = name(page + 1),
            )
        }
        MorphDots(state)
    }
}

private enum class Turn(val label: String) { Cube("Cube"), Depth("Depth"), Stack("Stack"), Flip("Flip") }

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun Choice(names: List<String>, picked: Int, onPick: (Int) -> Unit) {
    Flow(gap = ButtonGroupDefaults.ConnectedSpaceBetween) {
        names.forEachIndexed { i, name ->
            ToggleButton(
                i == picked, { onPick(i) },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
            ) { Text(name) }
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

private fun PagerState.away(page: Int) = (currentPage - page) + currentPageOffsetFraction

private fun name(i: Int) = Sample.people[i.mod(Sample.people.size)].name

data class Person(val name: String, val note: String)

@Composable
private fun MorphDots(state: PagerState, vertical: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    @Composable
    fun Dot(i: Int) {
        Box(
            Modifier.size(28.dp).drawWithCache {
                val shape = ShapePath()
                onDrawBehind {
                    val near = (1f - abs(state.away(i))).coerceIn(0f, 1f)
                    drawPath(shape.load(morph, near).fit(size, 0.34f + near * 0.5f, state.away(i) * 180f), lerp(c.outlineVariant, c.primary, near))
                }
            },
        )
    }
    if (vertical) Column { repeat(state.pageCount) { Dot(it) } } else Row { repeat(state.pageCount) { Dot(it) } }
}

internal class ShapePath {
    private val path = Path()
    private val cubic = MutableCubic()
    private val matrix = Matrix()
    private var started = false
    private val add: (Cubic) -> Unit = { c ->
        if (!started) path.moveTo(c.anchor0X, c.anchor0Y)
        started = true
        path.cubicTo(c.control0X, c.control0Y, c.control1X, c.control1Y, c.anchor1X, c.anchor1Y)
    }

    fun load(polygon: RoundedPolygon): ShapePath {
        path.rewind()
        started = false
        polygon.cubics.forEach(add)
        path.close()
        return this
    }

    fun load(morph: Morph, progress: Float): ShapePath {
        path.rewind()
        started = false
        morph.forEachCubic(progress, cubic, add)
        path.close()
        return this
    }

    /** Centres what was loaded in [size], turned by [turn] degrees. */
    fun fit(size: Size, scale: Float = 1f, turn: Float = 0f): Path {
        val side = size.minDimension * scale
        matrix.reset()
        matrix.translate(size.width / 2, size.height / 2)
        matrix.rotateZ(turn)
        matrix.scale(side, side)
        matrix.translate(-0.5f, -0.5f)
        path.transform(matrix)
        return path
    }
}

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
