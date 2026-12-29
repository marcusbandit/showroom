// HorizontalFloatingToolbar, from the Floating toolbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.floatingtoolbar.horizontalfloatingtoolbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun HorizontalFloatingToolbarExample() {
    MiniScreen(260.dp) { Writing() }
}

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

@Composable
private fun BoxScope.Writing() {
    var bold by remember { mutableStateOf(true) }
    var italic by remember { mutableStateOf(false) }
    var underline by remember { mutableStateOf(false) }
    var line by remember { mutableIntStateOf(0) }
    Text(
        Sample.pangrams[line],
        Modifier.align(Alignment.TopCenter).padding(horizontal = 24.dp).padding(top = 40.dp),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (underline) TextDecoration.Underline else null,
        textAlign = TextAlign.Center,
    )
    HorizontalFloatingToolbar(
        expanded = true,
        floatingActionButton = { BarFab(true, R.drawable.sym_refresh, "Next") { line = (line + 1) % Sample.pangrams.size } },
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        colors = barColors(true),
    ) {
        BarToggle(Act("Bold", R.drawable.sym_format_bold), bold, true) { bold = it }
        BarToggle(Act("Italic", R.drawable.sym_format_italic), italic, true) { italic = it }
        BarToggle(Act("Underline", R.drawable.sym_format_underlined), underline, true) { underline = it }
    }
}

@Composable
private fun BarFab(vibrant: Boolean, icon: Int, description: String, onClick: () -> Unit) {
    if (vibrant) FloatingToolbarDefaults.VibrantFloatingActionButton(onClick) { Sym(icon, description = description) }
    else FloatingToolbarDefaults.StandardFloatingActionButton(onClick) { Sym(icon, description = description) }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun barColors(vibrant: Boolean) =
    if (vibrant) FloatingToolbarDefaults.vibrantFloatingToolbarColors() else FloatingToolbarDefaults.standardFloatingToolbarColors()

@Composable
private fun BarToggle(act: Act, on: Boolean, vibrant: Boolean, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    FilledIconToggleButton(
        checked = on,
        onCheckedChange = onChange,
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = LocalContentColor.current,
            checkedContainerColor = if (vibrant) c.surfaceContainer else c.secondaryContainer,
            checkedContentColor = if (vibrant) c.onSurface else c.onSecondaryContainer,
        ),
    ) { Sym(if (on) act.fill else act.icon, description = act.label) }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

val LocalNavBar = compositionLocalOf { 0.dp }

object Sample {
    val pangrams: List<String> = listOf(
        "Quick notes for today",
        "Early flight on Monday",
        "Open daily nine to five",
        "One hour by train",
        "Next bus at twelve"
    )
}
