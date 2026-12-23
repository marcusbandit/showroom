package com.marcusrosado.showroom

import com.marcusrosado.showroom.elements.*
import com.marcusrosado.showroom.scenes.*

/** Every section in the app, in the order it is shown. */
object Catalog {
    val sections: List<Section> = listOf(
        Section("Buttons", Tab.Components, ButtonElements + IconButtonElements),
        Section("Button groups", Tab.Components, GroupElements),
        Section("FABs and toolbars", Tab.Components, FabElements),
        Section("Selection", Tab.Components, SelectionElements),
        Section("Pickers", Tab.Components, PickerElements),
        Section("Menus", Tab.Components, MenuElements),
        Section("Text input", Tab.Components, InputElements),
        Section("Containers", Tab.Components, ContainerElements),
        Section("Dialogs and sheets", Tab.Components, OverlayElements),
        Section("App bars", Tab.Components, BarElements),
        Section("Navigation", Tab.Components, NavigationElements),
        Section("Feedback", Tab.Components, CommunicationElements),

        Section("Shapes", Tab.Shapes, ShapeLibraryElements),
        Section("Morphing", Tab.Shapes, ShapeMotionElements),

        Section("Physics", Tab.Motion, PhysicsElements),
        Section("Transitions", Tab.Motion, TransitionElements),
        Section("Interaction", Tab.Motion, DelightElements),

        Section("Color", Tab.Style, ColorElements),
        Section("Type", Tab.Style, TypeElements),
        Section("Surface", Tab.Style, SurfaceElements),

        Section("Media", Tab.Showcases, MediaScenes),
        Section("People", Tab.Showcases, PeopleScenes),
        Section("Tools", Tab.Showcases, DayScenes),
    )

    private val home: Map<String, Section> = sections.flatMap { s -> s.elements.map { it.id to s } }.toMap()

    val byId: Map<String, Element> = sections.flatMap { it.elements }.associateBy { it.id }

    fun sections(tab: Tab): List<Section> = sections.filter { it.tab == tab }

    fun elements(tab: Tab): List<Element> = sections(tab).flatMap { it.elements }

    fun sectionOf(element: Element): Section = home.getValue(element.id)

    fun tabOf(element: Element): Tab = sectionOf(element).tab

    class Hit(val element: Element, val specimen: Specimen?, val rank: Int)

    /** Finds elements and the library names on their pages. Better matches first. */
    fun search(query: String): List<Hit> {
        val q = query.lowercase().filterNot { it.isWhitespace() }
        if (q.isEmpty()) return emptyList()
        fun rank(text: String): Int? {
            val t = text.lowercase()
            val at = t.filterNot { it.isWhitespace() }.indexOf(q)
            return when {
                at == 0 -> 0
                text.split(' ').any { it.lowercase().startsWith(q) } -> 1
                // The start of a word inside a name such as ElevatedButton.
                at > 0 && text.filterNot { it.isWhitespace() }.getOrNull(at)?.isUpperCase() == true -> 2
                at > 0 -> 3
                else -> null
            }
        }
        val hits = ArrayList<Hit>()
        for (section in sections) for (e in section.elements) {
            val own = rank(e.name)
                ?: e.keywords.split(' ').filter { it.isNotEmpty() }.mapNotNull { rank(it) }.minOrNull()
                ?: rank(section.name)?.plus(6)
            if (own != null) hits += Hit(e, null, own)
            for (s in e.specimens) {
                val r = (listOf(s.name) + s.also).mapNotNull { rank(it) }.minOrNull() ?: continue
                if (s.name != e.name) hits += Hit(e, s, r + 4)
            }
        }
        return hits.sortedBy { it.rank }
    }
}
