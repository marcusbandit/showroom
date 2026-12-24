package com.marcusrosado.showroom

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State

/** The places in the navigation bar. */
enum class Tab(val label: String, @DrawableRes val icon: Int, @DrawableRes val iconFill: Int) {
    Components("Components", R.drawable.sym_widgets, R.drawable.sym_widgets_fill),
    Shapes("Shapes", R.drawable.sym_interests, R.drawable.sym_interests_fill),
    Motion("Motion", R.drawable.sym_animation, R.drawable.sym_animation_fill),
    Style("Style", R.drawable.sym_style, R.drawable.sym_style_fill),
    Showcases("Apps", R.drawable.sym_smartphone, R.drawable.sym_smartphone_fill),
}

/** One live example on an element's page. [name] is what it is called in the library. */
class Specimen(
    val name: String,
    /** Edge to edge in its stage, for whole bars, sheets and small screens. */
    val bleed: Boolean,
    /** Drawn on the colour of a dialog, for parts made to sit in one. */
    val raised: Boolean,
    /** Other library names this example uses, so search finds it by them. */
    val also: List<String>,
    /** Needs up and down for itself, so the page only shows it and a tap opens it over the whole pane. */
    val screen: Boolean = false,
    /** A [screen] that brings its own app bar, with a `BackButton` in it. */
    val ownBar: Boolean = false,
    val content: @Composable BoxScope.() -> Unit,
)

/** What a gallery tile gets to draw with. */
@Stable
class TileScope(private val ticks: State<Int>) {
    /** Goes up by one about every two seconds while the tile is on screen and nothing scrolls. */
    val beat: Int get() = ticks.value

    /** Flips on every beat: hand it to a switch, a toggle, anything with two states. */
    val on: Boolean get() = beat % 2 == 1
}

/** One thing to look at: a tile in the gallery, a group in the list, and a page of its own. */
class Element(
    val name: String,
    @DrawableRes val icon: Int,
    /** Takes a full row in the gallery. */
    val wide: Boolean,
    /** Words people search for that are not in any name, such as "fab". */
    val keywords: String,
    val tile: @Composable TileScope.() -> Unit,
    val specimens: List<Specimen>,
    /** A whole small app instead of a page of specimens. */
    val scene: (@Composable () -> Unit)?,
) {
    val id: String = name.lowercase().replace(' ', '-')
}

class Section(val name: String, val tab: Tab, val elements: List<Element>)

class Specimens {
    internal val all = ArrayList<Specimen>()

    fun specimen(
        name: String,
        vararg also: String,
        bleed: Boolean = false,
        raised: Boolean = false,
        content: @Composable BoxScope.() -> Unit,
    ) {
        all += Specimen(name, bleed, raised, also.toList(), content = content)
    }

    /**
     * An example that scrolls, or is dragged up and down. The page itself is the only thing that
     * scrolls on an element's page, so this one is a still picture there and opens full screen.
     */
    fun screen(
        name: String,
        vararg also: String,
        ownBar: Boolean = false,
        content: @Composable BoxScope.() -> Unit,
    ) {
        all += Specimen(name, bleed = true, raised = false, also = also.toList(), screen = true, ownBar = ownBar, content = content)
    }
}

fun element(
    name: String,
    @DrawableRes icon: Int,
    wide: Boolean = false,
    keywords: String = "",
    tile: @Composable TileScope.() -> Unit,
    specimens: Specimens.() -> Unit,
) = Element(name, icon, wide, keywords, tile, Specimens().apply(specimens).all, null)

fun scene(
    name: String,
    @DrawableRes icon: Int,
    keywords: String = "",
    tile: @Composable TileScope.() -> Unit,
    content: @Composable () -> Unit,
) = Element(name, icon, true, keywords, tile, emptyList(), content)
