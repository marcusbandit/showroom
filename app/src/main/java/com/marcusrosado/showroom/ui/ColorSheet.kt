package com.marcusrosado.showroom.ui

import android.util.Size
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.data.Brightness
import com.marcusrosado.showroom.data.ColorStore
import com.marcusrosado.showroom.data.Shot
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.ktx.themeColorOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Seeds = listOf(
    "Red" to 25, "Orange" to 45, "Amber" to 75, "Olive" to 105, "Green" to 140, "Jade" to 170,
    "Teal" to 200, "Sky" to 230, "Blue" to 262, "Violet" to 290, "Magenta" to 320, "Pink" to 350,
).map { (name, hue) -> name to Color(Hct.from(hue.toDouble(), 60.0, 55.0).toInt()) }

/** The only settings in the app. The page behind stays bright, so every change shows on it. */
@Composable
fun ColorSheet(colors: ColorStore, seam: Seam?, onDismiss: () -> Unit) {
    val choice by colors.choice.collectAsStateWithLifecycle()
    val people = LocalPeople.current
    val current = MaterialTheme.colorScheme.primary
    val dark = choice.isDark()

    // On a bent phone it keeps to one half: under the crease, or on the list's side of it.
    val window = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val low = seam?.takeIf { !it.vertical }?.let { with(density) { (window.height - it.bounds.bottom).toDp() } - 56.dp } ?: Dp.Infinity
    val side = seam?.takeIf { it.vertical }?.bounds?.left
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.offset { IntOffset(if (side != null) (side - window.width) / 2 else 0, 0) },
        sheetMaxWidth = minOf(BottomSheetDefaults.SheetMaxWidth, side?.let { with(density) { it.toDp() } } ?: Dp.Infinity),
        scrimColor = Color.Transparent,
    ) {
        Column(
            Modifier.heightIn(max = low).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                Brightness.entries.forEachIndexed { i, b ->
                    ToggleButton(
                        checked = choice.brightness == b,
                        onCheckedChange = { colors.set { it.copy(brightness = b) } },
                        modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                        shapes = when (i) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            1 -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            else -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        },
                        icon = {
                            Sym(
                                when (b) {
                                    Brightness.System -> R.drawable.sym_brightness_auto
                                    Brightness.Light -> R.drawable.sym_light_mode
                                    Brightness.Dark -> R.drawable.sym_dark_mode
                                },
                                Modifier.size(20.dp),
                            )
                        },
                    ) { Text(b.name) }
                }
            }

            Swatches {
                Swatch(
                    current.takeIf { choice.wallpaper } ?: Color(0xFF8E8E93), choice.style, dark, choice.wallpaper, "Wallpaper",
                    icon = R.drawable.sym_wallpaper,
                ) { colors.set { it.copy(wallpaper = true) } }
                Seeds.forEach { (name, seed) ->
                    Swatch(seed, choice.style, dark, !choice.wallpaper && choice.seed == seed, name) {
                        colors.set { it.copy(wallpaper = false, seed = seed) }
                    }
                }
            }
            if (people.isNotEmpty()) {
                Swatches {
                    people.take(12).forEachIndexed { i, shot ->
                        val seed = rememberSeed(shot)
                        PhotoSwatch(i, seed, !choice.wallpaper && seed == choice.seed) {
                            if (seed != null) colors.set { it.copy(wallpaper = false, seed = seed) }
                        }
                    }
                }
            }

            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HueSlider(if (choice.wallpaper) current else choice.seed) { c -> colors.set { it.copy(wallpaper = false, seed = c) } }
                Text("Contrast", style = MaterialTheme.typography.titleSmall)
                val contrast = rememberSliderState(choice.contrast, trackRange = -1f..1f)
                contrast.value = choice.contrast
                Slider(
                    state = contrast,
                    onValueChange = { v ->
                        val snapped = if (kotlin.math.abs(v) < 0.06f) 0f else v
                        colors.set { (if (it.wallpaper) it.copy(wallpaper = false, seed = current) else it).copy(contrast = snapped) }
                    },
                    modifier = Modifier.semantics { contentDescription = "Contrast" },
                    track = { SliderDefaults.CenteredTrack(it) },
                )
            }

            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                Arrangement.spacedBy(8.dp),
            ) {
                PaletteStyle.entries.forEach { style ->
                    StyleCard(
                        style, if (choice.wallpaper) current else choice.seed, dark, !choice.wallpaper && choice.style == style,
                    ) { colors.set { (if (it.wallpaper) it.copy(wallpaper = false, seed = current) else it).copy(style = style) } }
                }
            }

            AnimatedVisibility(dark) {
                Row(
                    Modifier.fillMaxWidth()
                        .toggleable(choice.black, role = Role.Switch) { on -> colors.set { it.copy(black = on) } }
                        .heightIn(min = 48.dp).padding(horizontal = 24.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically,
                ) {
                    Text("Black background", style = MaterialTheme.typography.titleSmall)
                    Switch(choice.black, null)
                }
            }
        }
    }
}

@Composable
private fun Swatches(content: @Composable () -> Unit) = Row(
    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    Arrangement.spacedBy(4.dp), Alignment.CenterVertically,
) { content() }

private val Picked = Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)

/** Three tones of the scheme a seed gives, in a shape that turns into a cookie when picked. */
@Composable
private fun Swatch(
    seed: Color, style: PaletteStyle, dark: Boolean, picked: Boolean, name: String,
    icon: Int? = null, onClick: () -> Unit,
) {
    val scheme = remember(seed, style, dark) {
        dynamicColorScheme(seed, dark, style = style, specVersion = ColorSpec.SpecVersion.SPEC_2025)
    }
    val p by animateFloatAsState(if (picked) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "pick")
    Box(
        Modifier.size(64.dp).semantics { contentDescription = name; selected = picked; role = Role.RadioButton }.quietClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(56.dp)) {
            val path = Picked.toPath(p.coerceIn(0f, 1f))
            path.transform(Matrix().apply { scale(size.width, size.height) })
            clipPath(path) {
                drawRect(scheme.primary, size = size.copy(height = size.height / 2))
                translate(0f, size.height / 2) { drawRect(scheme.secondaryContainer, size = size / 2f) }
                translate(size.width / 2, size.height / 2) { drawRect(scheme.tertiary, size = size / 2f) }
            }
        }
        if (picked || icon != null) {
            Box(Modifier.size(28.dp).background(MaterialTheme.colorScheme.surface, CircleShape), contentAlignment = Alignment.Center) {
                Sym(if (picked) R.drawable.sym_check else icon!!, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun PhotoSwatch(index: Int, seed: Color?, picked: Boolean, onClick: () -> Unit) {
    val ring = seed ?: MaterialTheme.colorScheme.outlineVariant
    Box(
        Modifier.size(64.dp).semantics { contentDescription = "Color from photo ${index + 1}"; selected = picked; role = Role.RadioButton }.quietClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(56.dp).border(if (picked) 6.dp else 3.dp, ring, CircleShape).padding(if (picked) 8.dp else 5.dp)) {
            PersonPhoto(index, Modifier.fillMaxSize().clip(CircleShape), zoom = 0.6f)
        }
    }
}

@Composable
private fun rememberSeed(shot: Shot): Color? {
    val context = LocalContext.current
    val seed by produceState<Color?>(null, shot.id) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                context.contentResolver.loadThumbnail(shot.uri, Size(128, 128), null).asImageBitmap().themeColorOrNull()
            }.getOrNull()
        }
    }
    return seed
}

@Composable
private fun HueSlider(seed: Color, onSeed: (Color) -> Unit) {
    val hue = remember(seed) { Hct.fromInt(seed.toArgb()).hue.toFloat() }
    var dragged by remember { mutableFloatStateOf(-1f) }
    val state = rememberSliderState(hue, trackRange = 0f..360f)
    state.value = if (dragged >= 0f) dragged else hue
    val rainbow = remember { Brush.horizontalGradient(List(25) { Color(Hct.from(it * 15.0, 70.0, 65.0).toInt()) }) }
    Slider(
        state = state,
        onValueChange = {
            dragged = it
            onSeed(Color(Hct.from(it.toDouble(), 60.0, 55.0).toInt()))
        },
        onValueChangeFinished = { dragged = -1f },
        modifier = Modifier.semantics { contentDescription = "Hue" },
        track = {
            Canvas(Modifier.fillMaxWidth().height(16.dp)) { drawRoundRect(rainbow, cornerRadius = CornerRadius(size.height / 2)) }
        },
    )
}

@Composable
private fun StyleCard(style: PaletteStyle, seed: Color, dark: Boolean, picked: Boolean, onClick: () -> Unit) {
    val scheme = remember(seed, style, dark) { dynamicColorScheme(seed, dark, style = style, specVersion = ColorSpec.SpecVersion.SPEC_2025) }
    val name = style.name.replace(Regex("(?<=[a-z])([A-Z])")) { " " + it.value.lowercase() }
    ToggleButton(
        checked = picked,
        onCheckedChange = { onClick() },
        icon = {
            Row(Modifier.clip(CircleShape)) {
                listOf(scheme.primary, scheme.secondary, scheme.tertiary).forEach { Box(Modifier.size(10.dp, 20.dp).background(it)) }
            }
        },
    ) { Text(name) }
}
