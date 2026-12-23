package com.marcusrosado.showroom.elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import com.marcusrosado.showroom.ui.wrappable
import com.marcusrosado.showroom.ui.flexFont
import com.marcusrosado.showroom.ui.quietClick
import com.materialkolor.palettes.TonalPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Color

private class Role(val name: String, val color: Color, val on: Color, val onName: String)

private fun Color.hex() = "#%06X".format(toArgb() and 0xFFFFFF)

/** A role with its partner's name written in the partner's colour. A tap trades the two for a moment. */
@Composable
private fun RowScope.RoleBlock(role: Role) {
    var flipped by remember { mutableStateOf(false) }
    var taps by remember { mutableIntStateOf(0) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        flipped = true
        delay(1400)
        flipped = false
    }
    val motion = MaterialTheme.motionScheme
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val swap by animateFloatAsState(if (flipped) 1f else 0f, motion.defaultEffectsSpec(), label = "swap")
    val corner by animateDpAsState(if (pressed) 40.dp else if (flipped) 32.dp else 20.dp, motion.fastSpatialSpec(), label = "corner")
    val back = lerp(role.color, role.on, swap)
    val front = lerp(role.on, role.color, swap)
    val shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))
    // Some surfaces are the very colour of the stage they lie on.
    val edge = if ("urface" in role.name || role.name == "background") MaterialTheme.colorScheme.outlineVariant else Color.Transparent
    Column(
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 104.dp).clip(shape).background(back).border(1.dp, edge, shape)
            .clickable(touch, ripple(color = front)) { taps++ }.padding(14.dp),
        Arrangement.SpaceBetween,
    ) {
        Text((if (flipped) role.onName else role.name).wrappable(), color = front, style = MaterialTheme.typography.labelLargeEmphasized)
        Column {
            Text((if (flipped) role.name else role.onName).wrappable(), color = front, style = MaterialTheme.typography.labelMedium)
            Text((if (flipped) role.on else role.color).hex(), color = front, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Roles(vararg roles: Role) {
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
        roles.toList().chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), Arrangement.spacedBy(6.dp)) { pair.forEach { RoleBlock(it) } }
        }
    }
}

private val ColorRoles = element(
    name = "Color roles",
    icon = R.drawable.sym_palette,
    wide = true,
    keywords = "scheme theme primary secondary tertiary surface fixed container dynamic",
    tile = {
        val c = MaterialTheme.colorScheme
        val columns = listOf(
            Triple(c.primaryContainer, c.primary, c.onPrimary), Triple(c.secondaryContainer, c.secondary, c.onSecondary),
            Triple(c.tertiaryContainer, c.tertiary, c.onTertiary), Triple(c.errorContainer, c.error, c.onError),
            Triple(c.inverseSurface, c.inversePrimary, c.inverseSurface),
        )
        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), Arrangement.spacedBy(8.dp)) {
            columns.forEachIndexed { i, (back, front, dot) ->
                val up = (beat + i) % 2 == 0
                var there by remember { mutableStateOf(up) }
                LaunchedEffect(up) { delay(i * 80L); there = up }
                val at = animateFloatAsState(if (there) 0f else 1f, spring(0.55f, 220f, 0.0005f), label = "at")
                val trail = remember { ShapeTrail(MaterialShapes.Cookie9Sided) }
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(CircleShape).background(back).padding(5.dp),
                    Alignment.TopCenter,
                ) {
                    BoxWithConstraints(Modifier.fillMaxSize(), Alignment.TopCenter) {
                        val run = maxHeight - maxWidth
                        Box(
                            Modifier.size(maxWidth).graphicsLayer { translationY = run.toPx() * at.value }
                                .ink(trail, front) { at.value * 180f }
                                .drawBehind { drawCircle(dot, size.minDimension * 0.14f) },
                        )
                    }
                }
            }
        }
    },
) {
    specimen("primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary") {
        val c = MaterialTheme.colorScheme
        Roles(Role("primary", c.primary, c.onPrimary, "onPrimary"), Role("primaryContainer", c.primaryContainer, c.onPrimaryContainer, "onPrimaryContainer"))
    }
    specimen("secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("secondary", c.secondary, c.onSecondary, "onSecondary"),
            Role("secondaryContainer", c.secondaryContainer, c.onSecondaryContainer, "onSecondaryContainer"),
        )
    }
    specimen("tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("tertiary", c.tertiary, c.onTertiary, "onTertiary"),
            Role("tertiaryContainer", c.tertiaryContainer, c.onTertiaryContainer, "onTertiaryContainer"),
        )
    }
    specimen("error", "onError", "errorContainer", "onErrorContainer") {
        val c = MaterialTheme.colorScheme
        Roles(Role("error", c.error, c.onError, "onError"), Role("errorContainer", c.errorContainer, c.onErrorContainer, "onErrorContainer"))
    }
    specimen(
        "surface", "onSurface", "onSurfaceVariant", "surfaceVariant", "surfaceDim", "surfaceBright", "surfaceContainerLowest", "surfaceContainerLow",
        "surfaceContainer", "surfaceContainerHigh", "surfaceContainerHighest", "background", "onBackground",
    ) {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("surface", c.surface, c.onSurface, "onSurface"),
            Role("surfaceVariant", c.surfaceVariant, c.onSurfaceVariant, "onSurfaceVariant"),
            Role("surfaceDim", c.surfaceDim, c.onSurface, "onSurface"),
            Role("surfaceBright", c.surfaceBright, c.onSurface, "onSurface"),
            Role("surfaceContainerLowest", c.surfaceContainerLowest, c.onSurface, "onSurface"),
            Role("surfaceContainerLow", c.surfaceContainerLow, c.onSurface, "onSurface"),
            Role("surfaceContainer", c.surfaceContainer, c.onSurface, "onSurface"),
            Role("surfaceContainerHigh", c.surfaceContainerHigh, c.onSurface, "onSurface"),
            Role("surfaceContainerHighest", c.surfaceContainerHighest, c.onSurface, "onSurface"),
            Role("background", c.background, c.onBackground, "onBackground"),
        )
    }
    specimen("inverseSurface", "inverseOnSurface", "inversePrimary") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("inverseSurface", c.inverseSurface, c.inverseOnSurface, "inverseOnSurface"),
            Role("inverseSurface", c.inverseSurface, c.inversePrimary, "inversePrimary"),
        )
    }
    specimen("primaryFixed", "primaryFixedDim", "onPrimaryFixed", "onPrimaryFixedVariant") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("primaryFixed", c.primaryFixed, c.onPrimaryFixed, "onPrimaryFixed"),
            Role("primaryFixedDim", c.primaryFixedDim, c.onPrimaryFixedVariant, "onPrimaryFixedVariant"),
        )
    }
    specimen("secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("secondaryFixed", c.secondaryFixed, c.onSecondaryFixed, "onSecondaryFixed"),
            Role("secondaryFixedDim", c.secondaryFixedDim, c.onSecondaryFixedVariant, "onSecondaryFixedVariant"),
        )
    }
    specimen("tertiaryFixed", "tertiaryFixedDim", "onTertiaryFixed", "onTertiaryFixedVariant") {
        val c = MaterialTheme.colorScheme
        Roles(
            Role("tertiaryFixed", c.tertiaryFixed, c.onTertiaryFixed, "onTertiaryFixed"),
            Role("tertiaryFixedDim", c.tertiaryFixedDim, c.onTertiaryFixedVariant, "onTertiaryFixedVariant"),
        )
    }
    specimen("outline", "outlineVariant", "scrim", "surfaceTint") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 20.dp) {
            listOf("outline" to c.outline, "outlineVariant" to c.outlineVariant).forEach { (name, color) ->
                Stack(gap = 8.dp) {
                    Box(Modifier.size(112.dp, 72.dp).border(3.dp, color, RoundedCornerShape(20.dp)), Alignment.Center) { Tag(color.hex()) }
                    Tag(name)
                }
            }
            listOf("scrim" to c.scrim, "surfaceTint" to c.surfaceTint).forEach { (name, color) ->
                Stack(gap = 8.dp) {
                    Box(Modifier.size(112.dp, 72.dp).background(color, RoundedCornerShape(20.dp)), Alignment.Center) {
                        Tag(color.hex(), color = if (name == "scrim") c.primaryFixed else c.onPrimary)
                    }
                    Tag(name)
                }
            }
        }
    }
}

private val Tones = listOf(0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 100)

private class Palette(val name: String, val palette: TonalPalette)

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

private fun Palette.color(tone: Int) = Color(palette.tone(tone))

/** All tones in a row. The one under the finger opens up and says its number. */
@Composable
private fun ToneStrip(palette: Palette) {
    var open by remember { mutableIntStateOf(4) }
    Column(Modifier.widthIn(max = 620.dp).fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().height(96.dp).pointerInput(Unit) {
                fingerAcross { at -> if (at != null) open = (at.x / size.width * Tones.size).toInt().coerceIn(0, Tones.lastIndex) }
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
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
            Tag(palette.color(Tones[open]).hex(), Modifier.weight(1f))
            Tag("Hue ${palette.palette.hue.roundToInt()}")
            Tag("Chroma ${palette.palette.chroma.roundToInt()}")
        }
    }
}

private val TonalPalettes = element(
    name = "Tonal palettes",
    icon = R.drawable.sym_gradient,
    keywords = "tone hct hue chroma key color",
    tile = {
        val list = palettes()
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp), Arrangement.spacedBy(4.dp)) {
            list.take(4).forEachIndexed { row, p ->
                Row(Modifier.weight(1f).fillMaxWidth(), Arrangement.spacedBy(2.dp)) {
                    val tones = Tones.drop(1).dropLast(1)
                    tones.forEachIndexed { i, tone ->
                        val open = i == (beat * 3 + row * 2) % tones.size
                        val weight by animateFloatAsState(if (open) 4.5f else 1f, spring(0.55f, 180f), label = "weight")
                        Box(Modifier.weight(weight.coerceAtLeast(0.2f)).fillMaxHeight().background(p.color(tone), CircleShape))
                    }
                }
            }
        }
    },
) {
    listOf("Primary", "Secondary", "Tertiary", "Neutral", "Neutral variant", "Error").forEachIndexed { i, name ->
        specimen(name, "TonalPalette") { ToneStrip(palettes()[i]) }
    }
    specimen("TonalPalette.tone") {
        var tone by remember { mutableFloatStateOf(40f) }
        val round = rememberInfiniteTransition(label = "round")
            .animateFloat(0f, 360f, infiniteRepeatable(tween(18_000, easing = LinearEasing)), label = "round")
        val shapes = remember {
            listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Cookie6Sided, MaterialShapes.Flower, MaterialShapes.SoftBurst)
                .map { ShapeTrail(it) }
        }
        Stack(gap = 20.dp) {
            Flow(gap = 10.dp) {
                palettes().forEachIndexed { i, p ->
                    val t = tone.roundToInt()
                    val color = remember(p, t) { p.color(t) }
                    Box(Modifier.size(84.dp).ink(shapes[i], color, scale = { 0.96f }) { if (i % 2 == 0) round.value else -round.value })
                }
            }
            Slider(tone, { tone = it }, Modifier.widthIn(max = 460.dp), valueRange = 0f..100f)
            Tag("${tone.roundToInt()}")
        }
    }
}

val ColorElements = listOf(ColorRoles, TonalPalettes)

// Type

private class Style(val name: String, val pick: (Typography) -> TextStyle, val strong: (Typography) -> TextStyle)

private val Styles: List<List<Style>> = listOf(
    listOf(
        Style("displayLarge", { it.displayLarge }, { it.displayLargeEmphasized }),
        Style("displayMedium", { it.displayMedium }, { it.displayMediumEmphasized }),
        Style("displaySmall", { it.displaySmall }, { it.displaySmallEmphasized }),
    ),
    listOf(
        Style("headlineLarge", { it.headlineLarge }, { it.headlineLargeEmphasized }),
        Style("headlineMedium", { it.headlineMedium }, { it.headlineMediumEmphasized }),
        Style("headlineSmall", { it.headlineSmall }, { it.headlineSmallEmphasized }),
    ),
    listOf(
        Style("titleLarge", { it.titleLarge }, { it.titleLargeEmphasized }),
        Style("titleMedium", { it.titleMedium }, { it.titleMediumEmphasized }),
        Style("titleSmall", { it.titleSmall }, { it.titleSmallEmphasized }),
    ),
    listOf(
        Style("bodyLarge", { it.bodyLarge }, { it.bodyLargeEmphasized }),
        Style("bodyMedium", { it.bodyMedium }, { it.bodyMediumEmphasized }),
        Style("bodySmall", { it.bodySmall }, { it.bodySmallEmphasized }),
    ),
    listOf(
        Style("labelLarge", { it.labelLarge }, { it.labelLargeEmphasized }),
        Style("labelMedium", { it.labelMedium }, { it.labelMediumEmphasized }),
        Style("labelSmall", { it.labelSmall }, { it.labelSmallEmphasized }),
    ),
)

private fun TextStyle.numbers() = "${fontSize.value.roundToInt()} / ${lineHeight.value.roundToInt()}  ${fontWeight?.weight ?: 400}"

private fun example(group: Int) = when (group) {
    0 -> Sample.people[0].name
    1 -> Sample.pangrams[1]
    2 -> Sample.pangrams[2]
    3 -> Sample.paragraph
    else -> Sample.actions.take(4).joinToString("  ")
}

private val TypeScale = element(
    name = "Type scale",
    icon = R.drawable.sym_format_size,
    keywords = "typography font text display headline title body label",
    tile = {
        val sizes = listOf(57, 45, 36, 32, 24, 16)
        val size = sizes[beat % sizes.size]
        val scale = animateFloatAsState(size / 57f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "size")
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text(
                "Aa", Modifier.graphicsLayer { scaleX = scale.value * 1.45f; scaleY = scale.value * 1.45f },
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.displayLarge,
            )
            Tag("$size", Modifier.align(Alignment.TopEnd).padding(14.dp))
        }
    },
) {
    listOf("Display", "Headline", "Title", "Body", "Label").forEachIndexed { g, _ ->
        val group = Styles[g]
        specimen(group[0].name, group[1].name, group[2].name) {
            val type = MaterialTheme.typography
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(20.dp)) {
                group.forEach { s ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(example(g), style = s.pick(type))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Tag(s.name, color = MaterialTheme.colorScheme.primary)
                            Tag(s.pick(type).numbers())
                        }
                    }
                }
            }
        }
    }
}

private val EmphasizedType = element(
    name = "Emphasized type",
    icon = R.drawable.sym_format_bold,
    keywords = "typography bold weight font expressive",
    tile = {
        // The same letters swelling from the plain weight to the emphasized one and back.
        val level = animateFloatAsState(if (on) 11f else 3f, spring(0.6f, 90f), label = "level")
        val step by remember { derivedStateOf { level.value.roundToInt().coerceIn(0, WaveSteps - 1) } }
        Text(
            "Aa", color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.displayLarge.copy(fontFamily = waveFont(step), fontWeight = waveWeight(step), fontSize = 76.sp, lineHeight = 84.sp),
        )
    },
) {
    listOf("Display", "Headline", "Title", "Body", "Label").forEachIndexed { g, _ ->
        val group = Styles[g]
        specimen("${group[0].name}Emphasized", "${group[1].name}Emphasized", "${group[2].name}Emphasized") {
            val type = MaterialTheme.typography
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(24.dp)) {
                group.forEach { s ->
                    var swapped by remember { mutableStateOf(false) }
                    val words = if (g == 3) Sample.mails[2].snippet else example(g)
                    Column(Modifier.fillMaxWidth().quietClick { swapped = !swapped }, Arrangement.spacedBy(2.dp)) {
                        listOf(swapped, !swapped).forEach { strong ->
                            val style = if (strong) s.strong(type) else s.pick(type)
                            val color by animateColorAsState(
                                if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                MaterialTheme.motionScheme.defaultEffectsSpec(), label = "color",
                            )
                            Text(words, color = color, style = style)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Tag(if (strong) "${s.name}Emphasized" else s.name)
                                Tag("${style.fontWeight?.weight ?: 400}")
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Axes(val weight: Int, val width: Int, val round: Int, val slant: Int, val size: Int)

/** Families already made. Building one loads the font again, so each setting is made once. */
private object Families {
    private val made = object : LinkedHashMap<Axes, FontFamily>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Axes, FontFamily>?) = size > 160
    }

    operator fun get(a: Axes): FontFamily = made.getOrPut(a) {
        flexFont(a.round.toFloat(), a.width.toFloat(), a.size.toFloat(), a.slant.toFloat(), listOf(a.weight))
    }
}

private const val WaveSteps = 13

private fun waveWeight(step: Int) = FontWeight(160 + step * 65)

/** Thin and narrow at step 0, black and wide at the last. */
private fun waveFont(step: Int) = Families[Axes(160 + step * 65, 72 + step * 5, 100, 0, 60)]

/** One letter of a word whose weight follows [level], from 0 to 1. It is laid out again only when the step changes. */
@Composable
private fun WaveLetter(letter: Char, size: Float, color: Color, level: () -> Float) {
    val now by rememberUpdatedState(level)
    val step by remember { derivedStateOf { (now() * (WaveSteps - 1)).roundToInt().coerceIn(0, WaveSteps - 1) } }
    Text(
        letter.toString(), color = color, softWrap = false,
        style = TextStyle(fontFamily = waveFont(step), fontWeight = waveWeight(step), fontSize = size.sp, lineHeight = (size * 1.2f).sp),
    )
}

@Composable
private fun WavingWord(word: String, size: Float, color: Color) {
    val at = rememberInfiniteTransition(label = "wave")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "wave")
    Row(Modifier.clearAndSetSemantics { contentDescription = word }) {
        word.forEachIndexed { i, letter ->
            WaveLetter(letter, size, color) { 0.5f + 0.5f * sin((at.value - i * 0.11f) * 2f * PI.toFloat()) }
        }
    }
}

/** Letters that grow heavy and wide under the finger. */
@Composable
private fun TouchWord(word: String, size: Float) {
    var touch by remember { mutableStateOf<Offset?>(null) }
    var width by remember { mutableFloatStateOf(1f) }
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 120.dp).pointerInput(Unit) { fingerAcross { touch = it; width = this.size.width.toFloat() } }
            .clearAndSetSemantics { contentDescription = word },
        Arrangement.Center, Alignment.CenterVertically,
    ) {
        word.forEachIndexed { i, letter ->
            val at = touch
            val near = if (at == null) 0.16f else {
                val d = at.x / width * word.length - (i + 0.5f)
                0.1f + 0.9f * exp(-d * d / 2.2f)
            }
            val level = animateFloatAsState(near, spring(0.5f, 260f), label = "near")
            val color by animateColorAsState(if (near > 0.5f) c.primary else c.onSurface, label = "color")
            WaveLetter(letter, size, color) { level.value }
        }
    }
}

@Composable
private fun AxisSlider(name: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Tag(name, Modifier.width(72.dp))
        Slider(value, onChange, Modifier.weight(1f), valueRange = range)
        Tag("${value.roundToInt()}", Modifier.padding(start = 12.dp).width(36.dp))
    }
}

@Composable
private fun FlexLab() {
    var weight by remember { mutableFloatStateOf(700f) }
    var width by remember { mutableFloatStateOf(120f) }
    var round by remember { mutableFloatStateOf(100f) }
    var slant by remember { mutableFloatStateOf(0f) }
    var optical by remember { mutableFloatStateOf(60f) }
    val word = Sample.pangrams[0].substringBefore(' ')
    fun Float.near(step: Int) = (this / step).roundToInt() * step
    val axes = Axes(weight.near(20).coerceIn(1, 1000), width.near(3).coerceIn(25, 151), round.near(5), slant.roundToInt(), optical.near(6).coerceIn(6, 144))
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 12.dp), Alignment.Center) {
            val size = with(LocalDensity.current) { (maxWidth / 4.3f).coerceAtMost(128.dp).toSp() }
            Text(
                word, color = MaterialTheme.colorScheme.primary, softWrap = false, maxLines = 1,
                style = TextStyle(fontFamily = Families[axes], fontWeight = FontWeight(axes.weight), fontSize = size, lineHeight = size * 1.2f),
            )
        }
        AxisSlider("Weight", weight, 1f..1000f) { weight = it }
        AxisSlider("Width", width, 25f..151f) { width = it }
        AxisSlider("Roundness", round, 0f..100f) { round = it }
        AxisSlider("Slant", slant, -10f..0f) { slant = it }
        AxisSlider("Optical", optical, 6f..144f) { optical = it }
    }
}

@Composable
private fun AxisRows() {
    val base = Axes(500, 100, 0, 0, 48)
    val rows = listOf(
        "wght" to listOf(100, 300, 500, 700, 1000).map { base.copy(weight = it) to it },
        "wdth" to listOf(25, 60, 100, 125, 151).map { base.copy(weight = 700, width = it) to it },
        "ROND" to listOf(0, 25, 50, 75, 100).map { base.copy(weight = 800, round = it) to it },
        "slnt" to listOf(0, -3, -5, -8, -10).map { base.copy(weight = 600, slant = it) to it },
        "opsz" to listOf(6, 18, 48, 96, 144).map { base.copy(weight = 600, size = it) to it },
    )
    val c = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
        rows.forEachIndexed { r, (axis, cells) ->
            Column {
                Tag(axis)
                Row(Modifier.fillMaxWidth()) {
                    cells.forEach { (axes, value) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Rg", color = listOf(c.primary, c.tertiary, c.secondary)[r % 3], softWrap = false,
                                style = TextStyle(fontFamily = Families[axes], fontWeight = FontWeight(axes.weight), fontSize = 34.sp, lineHeight = 44.sp),
                            )
                            Tag("$value")
                        }
                    }
                }
            }
        }
    }
}

private val FlexibleType = element(
    name = "Flexible type",
    icon = R.drawable.sym_text_fields,
    wide = true,
    keywords = "variable font google sans flex axis weight width roundness slant optical",
    tile = { WavingWord("Flexible", 58f, MaterialTheme.colorScheme.primary) },
) {
    specimen("FontVariation.Settings", "flexFont", "wght", "wdth", "ROND", "slnt", "opsz") { FlexLab() }
    specimen("rememberInfiniteTransition", "FontVariation") {
        BoxWithConstraints {
            val size = with(LocalDensity.current) { (maxWidth / 6.4f).coerceAtMost(88.dp).toSp().value }
            WavingWord(Sample.pangrams[3].substringBefore(" by"), size, MaterialTheme.colorScheme.tertiary)
        }
    }
    specimen("pointerInput", "FontVariation") {
        BoxWithConstraints {
            val size = with(LocalDensity.current) { (maxWidth / 6.6f).coerceAtMost(88.dp).toSp().value }
            TouchWord(Sample.tabs[2], size)
        }
    }
    specimen("FontVariation.Setting", "wght", "wdth", "ROND", "slnt", "opsz") { AxisRows() }
}

val TypeElements = listOf(TypeScale, EmphasizedType, FlexibleType)

// Surfaces

private val Levels = listOf(0.dp, 1.dp, 3.dp, 6.dp, 8.dp, 12.dp)

@Composable
private fun LevelBlock(level: Int, shadow: Dp, tonal: Dp, color: Color) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val push = animateFloatAsState(if (pressed) 0.92f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "push")
    Surface(
        {}, Modifier.size(84.dp).graphicsLayer { scaleX = push.value; scaleY = push.value }, shape = RoundedCornerShape(24.dp),
        color = color, tonalElevation = tonal, shadowElevation = shadow, interactionSource = touch,
    ) {
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$level", style = MaterialTheme.typography.titleLargeEmphasized)
            Tag("${maxOf(shadow, tonal).value.roundToInt()} dp")
        }
    }
}

/** Comes up towards the finger that presses it, and settles when it lets go. */
@Composable
private fun LiftingPhoto(person: Int, modifier: Modifier) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val lift = animateFloatAsState(if (pressed) 1f else 0f, spring(0.42f, 340f), label = "lift")
    val corner = RoundedCornerShape(32.dp)
    PersonPhoto(
        person,
        modifier.clickable(touch, null) {}.graphicsLayer {
            val s = 1f + lift.value * 0.07f
            scaleX = s
            scaleY = s
            translationY = -lift.value * 8.dp.toPx()
            shadowElevation = (1f + lift.value.coerceAtLeast(0f) * 15f).dp.toPx()
            shape = corner
            clip = true
        },
        zoom = 0.2f, contentDescription = Sample.people[person].name,
    )
}

private val Elevation = element(
    name = "Elevation",
    icon = R.drawable.sym_layers,
    keywords = "shadow tonal level depth surface lift",
    tile = {
        val lift = animateFloatAsState(if (on) 1f else 0f, spring(0.5f, 160f), label = "lift")
        val c = MaterialTheme.colorScheme
        Box(contentAlignment = Alignment.Center) {
            listOf(c.surfaceContainerHighest, c.secondaryContainer, c.primary).forEachIndexed { i, color ->
                Box(
                    Modifier.size(92.dp, 58.dp).graphicsLayer {
                        translationY = (10f - i * (10f + lift.value * 14f) + lift.value * 14f).dp.toPx()
                        shadowElevation = (1f + i * lift.value.coerceAtLeast(0f) * 7f).dp.toPx()
                        shape = RoundedCornerShape(20.dp)
                        clip = true
                    }.background(color),
                )
            }
        }
    },
) {
    specimen("shadowElevation", "Surface") {
        // Lighter than the stage, so the shadow has something to fall from in the dark.
        Flow(gap = 20.dp) { Levels.forEachIndexed { i, dp -> LevelBlock(i, dp, 0.dp, MaterialTheme.colorScheme.surfaceContainerHigh) } }
    }
    specimen("tonalElevation", "surfaceColorAtElevation") {
        Flow(gap = 20.dp) { Levels.forEachIndexed { i, dp -> LevelBlock(i, 0.dp, dp, MaterialTheme.colorScheme.surface) } }
    }
    specimen("graphicsLayer", "collectIsPressedAsState") {
        Flow(gap = 20.dp) { repeat(3) { i -> LiftingPhoto(i + 1, Modifier.size(124.dp, 156.dp)) } }
    }
    specimen("CardDefaults.elevatedCardElevation", "ElevatedCard") {
        ElevatedCard(
            {}, Modifier.widthIn(max = 360.dp).fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp, pressedElevation = 14.dp),
        ) {
            Row(Modifier.padding(20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                PersonPhoto(4, Modifier.size(56.dp).clip(CircleShape), zoom = 0.8f)
                Column {
                    Text(Sample.people[4].name, style = MaterialTheme.typography.titleMediumEmphasized)
                    Tag(Sample.people[4].note)
                }
            }
        }
    }
}

private val IconPairs = listOf(
    Triple(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite"),
    Triple(R.drawable.sym_star, R.drawable.sym_star_fill, "Star"),
    Triple(R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, "Bookmark"),
    Triple(R.drawable.sym_notifications, R.drawable.sym_notifications_fill, "Notifications"),
    Triple(R.drawable.sym_home, R.drawable.sym_home_fill, "Home"),
    Triple(R.drawable.sym_mail, R.drawable.sym_mail_fill, "Mail"),
    Triple(R.drawable.sym_photo_camera, R.drawable.sym_photo_camera_fill, "Camera"),
    Triple(R.drawable.sym_cloud, R.drawable.sym_cloud_fill, "Cloud"),
    Triple(R.drawable.sym_bolt, R.drawable.sym_bolt_fill, "Bolt"),
    Triple(R.drawable.sym_pets, R.drawable.sym_pets_fill, "Pets"),
    Triple(R.drawable.sym_cake, R.drawable.sym_cake_fill, "Cake"),
    Triple(R.drawable.sym_mood, R.drawable.sym_mood_fill, "Mood"),
    Triple(R.drawable.sym_headphones, R.drawable.sym_headphones_fill, "Headphones"),
    Triple(R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill, "Light"),
    Triple(R.drawable.sym_rocket_launch, R.drawable.sym_rocket_launch_fill, "Rocket"),
    Triple(R.drawable.sym_local_cafe, R.drawable.sym_local_cafe_fill, "Coffee"),
)

/** The outline with the filled one growing out of its middle. */
@Composable
private fun FillingIcon(icon: Triple<Int, Int, String>, filled: Boolean, size: Dp, tint: Color, wait: Long = 0) {
    val fill = remember { Animatable(if (filled) 1f else 0f) }
    val hop = remember { Animatable(1f) }
    LaunchedEffect(filled) {
        val to = if (filled) 1f else 0f
        if (fill.targetValue == to) return@LaunchedEffect
        delay(wait)
        launch { fill.animateTo(to, spring(0.7f, 420f)) }
        hop.squash(0.62f)
    }
    Box(Modifier.size(size).graphicsLayer { scaleX = hop.value; scaleY = hop.value }) {
        Sym(icon.first, Modifier.fillMaxSize(), icon.third, tint)
        Sym(
            icon.second,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = fill.value
                scaleY = fill.value
                alpha = (fill.value * 3f).coerceIn(0f, 1f)
            },
            tint = tint,
        )
    }
}

private val Icons = element(
    name = "Icons",
    icon = R.drawable.sym_emoji_symbols,
    keywords = "material symbols outline filled glyph size",
    tile = {
        Stack(gap = 14.dp) {
            repeat(2) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(3) { col ->
                        val i = row * 3 + col
                        FillingIcon(
                            IconPairs[i], (beat + i) % 2 == 1, 34.dp,
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)[i % 2], i * 70L,
                        )
                    }
                }
            }
        }
    },
) {
    specimen("Icon", "Material Symbols", "FILL") {
        val filled = remember { mutableStateListOf<Boolean>().apply { repeat(IconPairs.size) { add(it % 3 == 0) } } }
        val c = MaterialTheme.colorScheme
        Flow(Modifier.widthIn(max = 420.dp), gap = 8.dp) {
            IconPairs.forEachIndexed { i, icon ->
                val on = filled[i]
                val back by animateColorAsState(if (on) c.primaryContainer else c.surfaceContainerHighest, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "back")
                val corner by animateDpAsState(if (on) 32.dp else 18.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))).background(back).clickable { filled[i] = !on },
                    Alignment.Center,
                ) { FillingIcon(icon, on, 30.dp, if (on) c.onPrimaryContainer else c.onSurfaceVariant) }
            }
        }
    }
    specimen("Outlined", "Filled") {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            listOf(R.drawable.sym_rocket_launch to "0", R.drawable.sym_rocket_launch_fill to "1").forEach { (icon, fill) ->
                Stack(gap = 8.dp) {
                    Sym(icon, Modifier.size(96.dp), "Rocket", MaterialTheme.colorScheme.primary)
                    Tag("FILL $fill")
                }
            }
        }
    }
    specimen("Modifier.size", "smallIconSize", "mediumIconSize", "largeIconSize") {
        Row(Modifier.widthIn(max = 300.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) {
            listOf(20, 24, 32, 40, 64).forEach { dp ->
                Stack(gap = 8.dp) {
                    Sym(R.drawable.sym_mood, Modifier.size(dp.dp), "Mood", MaterialTheme.colorScheme.tertiary)
                    Tag("$dp dp")
                }
            }
        }
    }
}

val SurfaceElements = listOf(Elevation, Icons)
