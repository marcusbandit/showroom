package com.marcusrosado.showroom.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

enum class Brightness { System, Light, Dark }

/** Everything the user can set in the app. [wallpaper] true takes the colours from Android itself. */
data class ColorChoice(
    val wallpaper: Boolean = true,
    val seed: Color = Color(0xFF6750A4),
    val style: PaletteStyle = PaletteStyle.Expressive,
    val contrast: Float = 0f,
    val brightness: Brightness = Brightness.System,
    val black: Boolean = false,
)

private val Context.store by preferencesDataStore("colors")

class ColorStore(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val state: MutableStateFlow<ColorChoice>

    /** The current choice. Read from disk once, before the first frame, so the app never flashes. */
    val choice: StateFlow<ColorChoice>

    init {
        state = MutableStateFlow(runBlocking(Dispatchers.IO) { load() })
        choice = state.asStateFlow()
        scope.launch {
            // A slider sends a new value every frame; only the one it stops on reaches the disk.
            state.drop(1).collectLatest { delay(300); save(it) }
        }
    }

    fun set(change: (ColorChoice) -> ColorChoice) {
        state.value = change(state.value)
    }

    private suspend fun load(): ColorChoice {
        val p = runCatching { context.store.data.first() }.getOrNull() ?: return ColorChoice()
        val d = ColorChoice()
        return ColorChoice(
            wallpaper = p[Wallpaper] ?: d.wallpaper,
            seed = p[Seed]?.let(::Color) ?: d.seed,
            style = PaletteStyle.entries.firstOrNull { it.name == p[Style] } ?: d.style,
            contrast = p[Contrast] ?: d.contrast,
            brightness = Brightness.entries.firstOrNull { it.name == p[Bright] } ?: d.brightness,
            black = p[Black] ?: d.black,
        )
    }

    private suspend fun save(c: ColorChoice) {
        context.store.edit {
            it[Wallpaper] = c.wallpaper
            it[Seed] = c.seed.toArgb()
            it[Style] = c.style.name
            it[Contrast] = c.contrast
            it[Bright] = c.brightness.name
            it[Black] = c.black
        }
    }

    private companion object {
        val Wallpaper = booleanPreferencesKey("wallpaper")
        val Seed = intPreferencesKey("seed")
        val Style = stringPreferencesKey("style")
        val Contrast = floatPreferencesKey("contrast")
        val Bright = stringPreferencesKey("brightness")
        val Black = booleanPreferencesKey("black")
    }
}
