// Neutral variant, from the Tonal palettes page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// Needs com.materialkolor:material-kolor:5.0.1.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tonalpalettes.neutralvariant

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.materialkolor.palettes.TonalPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun NeutralVariantExample() {
    val i = 4
    ToneStrip(palettes()[i])
}

@Composable
private fun ToneStrip(palette: Palette) {
    var open by remember { mutableIntStateOf(4) }
    var touched by remember { mutableStateOf(false) }
    Column(Modifier.widthIn(max = 620.dp).fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(96.dp).pointerInput(Unit) {
                fingerAcross(onMeant = { touched = true }) { at ->
                    if (at == null) return@fingerAcross
                    open = (at.x / size.width * Tones.size).toInt().coerceIn(0, Tones.lastIndex)
                }
            },
            Arrangement.spacedBy(3.dp),
        ) {
            Tones.forEachIndexed { i, tone ->
                val far = abs(i - open)
                val weight by animateFloatAsState(if (far == 0) 4f else if (far == 1) 1.3f else 1f, spring(0.55f, 420f), label = "weight")
                val corner by animateDpAsState(if (far == 0) 28.dp else 8.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
                Box(
                    Modifier.weight(weight.coerceAtLeast(0.2f)).fillMaxHeight().clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))).background(palette.color(tone)),
                    Alignment.Center,
                ) {
                    if (far == 0) Text(
                        "$tone", color = palette.color(if (tone < 60) 100 else 10), style = MaterialTheme.typography.titleLargeEmphasized,
                        softWrap = false,
                    )
                }
            }
        }
        AnimatedVisibility(touched) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), Arrangement.spacedBy(16.dp)) {
                Tag(palette.color(Tones[open]).hex(), Modifier.weight(1f))
                Tag("Hue ${palette.palette.hue.roundToInt()}")
                Tag("Chroma ${palette.palette.chroma.roundToInt()}")
            }
        }
    }
}

private class Palette(val name: String, val palette: TonalPalette)

internal suspend fun PointerInputScope.fingerAcross(onMeant: () -> Unit = {}, move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    var start: PointerInputChange? = null
    val decided = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
        true
    }
    if (decided == null) {
        onMeant()
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
    }
    val across = start
    if (across != null) {
        onMeant()
        move(across.position)
        horizontalDrag(across.id) { it.consume(); move(it.position) }
    } else if (currentEvent.changes.none { it.pressed || it.isConsumed }) {
        onMeant()
    }
    move(null)
}

private fun Palette.color(tone: Int) = Color(palette.tone(tone))

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

internal fun Color.hex() = "#%06X".format(toArgb() and 0xFFFFFF)

@Composable
private fun palettes(): List<Palette> {
    val c = MaterialTheme.colorScheme
    // The inverse surface keeps the neutral's hue where a black theme has thrown it away.
    val keys = listOf("Primary" to c.primary, "Secondary" to c.secondary, "Tertiary" to c.tertiary, "Neutral" to c.inverseSurface, "Neutral variant" to c.outline, "Error" to c.error)
    return keys.map { (name, color) ->
        val argb = color.toArgb()
        remember(argb) { Palette(name, TonalPalette.fromInt(argb)) }
    }
}

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Tones = listOf(0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 100)
