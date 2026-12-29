package com.marcusrosado.showroom

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State

/** The places in the navigation bar. */
enum class Tab(val label: String, @DrawableRes val icon: Int, @DrawableRes val iconFill: Int) {
    Controls("Controls", R.drawable.sym_toggle_on, R.drawable.sym_toggle_on_fill),
    Layout("Layout", R.drawable.sym_dashboard, R.drawable.sym_dashboard_fill),
    Motion("Motion", R.drawable.sym_animation, R.drawable.sym_animation_fill),
    Style("Style", R.drawable.sym_style, R.drawable.sym_style_fill),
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
    /** A setting or a rarer form. The page keeps it closed under the others until it is tapped. */
    val extra: Boolean = false,
    /** Its place among all of the element's, as they were written. */
    val index: Int,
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

/** One thing to look at: a tile in the gallery, a row in the list, and a page of its own. */
class Element(
    val name: String,
    @DrawableRes val icon: Int,
    /** Takes a full row in the gallery. */
    val wide: Boolean,
    /** Words people search for that are not in any name, such as "fab". */
    val keywords: String,
    val tile: @Composable TileScope.() -> Unit,
    specimens: List<Specimen>,
) {
    /** What the page shows, then the extras it keeps closed. */
    val specimens = specimens.sortedBy { it.extra }
    val id: String = name.lowercase().replace(' ', '-')
}

/** The file with everything [specimen] is made of, for an agent to read. scripts/examples.sh writes them all. */
fun Element.file(specimen: Specimen): String = "examples/$id/${specimen.name.replace(Regex("[^A-Za-z0-9.]+"), "-")}.kt"

/** Stands for [specimen] in a message such as "Please use ... where the light rail is". */
fun Element.reference(specimen: Specimen, version: String): String {
    val what = if (specimen.name == name) "Showroom\u2019s $name" else "the \"${specimen.name}\" example of Showroom\u2019s $name"
    return "$what (https://raw.githubusercontent.com/marcusbandit/showroom/v$version/${file(specimen)})"
}

class Section(
    val name: String,
    val tab: Tab,
    /** What the library has. */
    val primitives: List<Element>,
    /** What apps often build out of it. They stand under the primitives, with a heading of their own. */
    val composites: List<Element> = emptyList(),
) {
    val elements = primitives + composites
}

class Specimens {
    internal val all = ArrayList<Specimen>()

    fun specimen(
        name: String,
        vararg also: String,
        bleed: Boolean = false,
        raised: Boolean = false,
        content: @Composable BoxScope.() -> Unit,
    ) {
        all += Specimen(name, bleed, raised, also.toList(), index = all.size, content = content)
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
        all += Specimen(name, bleed = true, raised = false, also = also.toList(), screen = true, ownBar = ownBar, index = all.size, content = content)
    }

    /** A [specimen] that waits closed until someone wants it: sizes, colour overrides, disabled states. */
    fun extra(
        name: String,
        vararg also: String,
        bleed: Boolean = false,
        raised: Boolean = false,
        content: @Composable BoxScope.() -> Unit,
    ) {
        all += Specimen(name, bleed, raised, also.toList(), extra = true, index = all.size, content = content)
    }

    /** A [screen] the page only names. A tap opens it over the whole pane. */
    fun extraScreen(
        name: String,
        vararg also: String,
        ownBar: Boolean = false,
        content: @Composable BoxScope.() -> Unit,
    ) {
        all += Specimen(name, bleed = true, raised = false, also = also.toList(), screen = true, ownBar = ownBar, extra = true, index = all.size, content = content)
    }
}

fun element(
    name: String,
    @DrawableRes icon: Int,
    wide: Boolean = false,
    keywords: String = "",
    tile: @Composable TileScope.() -> Unit,
    specimens: Specimens.() -> Unit,
) = Element(name, icon, wide, keywords, tile, Specimens().apply(specimens).all)
