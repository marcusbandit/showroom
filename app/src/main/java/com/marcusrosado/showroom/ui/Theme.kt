package com.marcusrosado.showroom.ui

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.data.Brightness
import com.marcusrosado.showroom.data.ColorChoice
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.ktx.animateColorScheme

/**
 * Google Sans Flex at one setting of its axes. [round] goes from 0 to 100, [width] from 25 to
 * 151, [size] is the optical size the letters are drawn for.
 */
fun flexFont(
    round: Float = 100f,
    width: Float = 100f,
    size: Float = 18f,
    slant: Float = 0f,
    weights: List<Int> = listOf(400, 500, 600, 700, 800),
): FontFamily = FontFamily(
    weights.map { weight ->
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("wght", weight.toFloat()),
                FontVariation.Setting("wdth", width),
                FontVariation.Setting("ROND", round),
                FontVariation.Setting("opsz", size),
                FontVariation.Setting("slnt", slant),
            ),
        )
    },
)

private val DisplayFont = flexFont(round = 100f, size = 57f)
private val HeadlineFont = flexFont(round = 100f, size = 28f)
private val LabelFont = flexFont(round = 100f, size = 14f)
private val BodyFont = flexFont(round = 0f, size = 14f)

private val ShowroomType: Typography = Typography().let { t ->
    fun TextStyle.display(w: Int = 400) = copy(fontFamily = DisplayFont, fontWeight = FontWeight(w))
    fun TextStyle.headline(w: Int = 500) = copy(fontFamily = HeadlineFont, fontWeight = FontWeight(w))
    fun TextStyle.label(w: Int = 500) = copy(fontFamily = LabelFont, fontWeight = FontWeight(w))
    fun TextStyle.body(w: Int = 400) = copy(fontFamily = BodyFont, fontWeight = FontWeight(w))
    Typography(
        displayLarge = t.displayLarge.display(),
        displayMedium = t.displayMedium.display(),
        displaySmall = t.displaySmall.display(),
        headlineLarge = t.headlineLarge.headline(400),
        headlineMedium = t.headlineMedium.headline(400),
        headlineSmall = t.headlineSmall.headline(400),
        titleLarge = t.titleLarge.headline(400),
        titleMedium = t.titleMedium.label(),
        titleSmall = t.titleSmall.label(),
        bodyLarge = t.bodyLarge.body(),
        bodyMedium = t.bodyMedium.body(),
        bodySmall = t.bodySmall.body(),
        labelLarge = t.labelLarge.label(),
        labelMedium = t.labelMedium.label(),
        labelSmall = t.labelSmall.label(),
        displayLargeEmphasized = t.displayLargeEmphasized.display(700),
        displayMediumEmphasized = t.displayMediumEmphasized.display(700),
        displaySmallEmphasized = t.displaySmallEmphasized.display(700),
        headlineLargeEmphasized = t.headlineLargeEmphasized.headline(700),
        headlineMediumEmphasized = t.headlineMediumEmphasized.headline(700),
        headlineSmallEmphasized = t.headlineSmallEmphasized.headline(700),
        titleLargeEmphasized = t.titleLargeEmphasized.headline(600),
        titleMediumEmphasized = t.titleMediumEmphasized.label(700),
        titleSmallEmphasized = t.titleSmallEmphasized.label(700),
        bodyLargeEmphasized = t.bodyLargeEmphasized.body(500),
        bodyMediumEmphasized = t.bodyMediumEmphasized.body(500),
        bodySmallEmphasized = t.bodySmallEmphasized.body(500),
        labelLargeEmphasized = t.labelLargeEmphasized.label(700),
        labelMediumEmphasized = t.labelMediumEmphasized.label(700),
        labelSmallEmphasized = t.labelSmallEmphasized.label(700),
    )
}

@Composable
fun ColorChoice.isDark(): Boolean = when (brightness) {
    Brightness.System -> isSystemInDarkTheme()
    Brightness.Light -> false
    Brightness.Dark -> true
}

@Composable
fun ColorChoice.scheme(): ColorScheme {
    val dark = isDark()
    val context = LocalContext.current
    return remember(this, dark, context) {
        if (wallpaper) {
            val s = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (dark && black) s.copy(background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black) else s
        } else {
            dynamicColorScheme(
                seedColor = seed,
                isDark = dark,
                isAmoled = black,
                style = style,
                contrastLevel = contrast.toDouble(),
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
            )
        }
    }
}

/**
 * What the app itself is drawn on. Tiles and stages are plain surface, the colour components are
 * made to sit on, so elevated and low containers still show. A black theme keeps the page black.
 */
val ColorScheme.page: Color get() = if (surface == Color.Black) surface else surfaceContainer

/** A black tile on a black page needs an edge. */
val ColorScheme.edge: BorderStroke? get() = if (surface == Color.Black) BorderStroke(1.dp, outlineVariant) else null

@Composable
fun ShowroomTheme(choice: ColorChoice, content: @Composable () -> Unit) {
    val dark = choice.isDark()
    val activity = LocalActivity.current as? ComponentActivity
    // Again after every fold: the new screen comes up with the icons the system would pick.
    LaunchedEffect(dark, activity, LocalConfiguration.current) {
        val bars = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark }
        activity?.enableEdgeToEdge(bars, bars)
    }
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(choice.scheme()),
        motionScheme = MotionScheme.expressive(),
        typography = ShowroomType,
        content = content,
    )
}
