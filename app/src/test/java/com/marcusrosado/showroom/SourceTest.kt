package com.marcusrosado.showroom

import com.marcusrosado.showroom.data.Code
import com.marcusrosado.showroom.data.Source
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Holds the app to showing the code of every example. */
class SourceTest {
    private val home = File("src/main/java/com/marcusrosado/showroom")
    private val source = Source(
        (home.resolve("elements").listFiles()!!.toList() + listOf("Sample.kt", "ui/Kit.kt", "ui/PersonPhoto.kt", "ui/Theme.kt").map(home::resolve))
            .associate { it.name to it.readText() },
    )
    private val all = Catalog.sections.flatMap { it.elements }.flatMap { e -> e.specimens.map { e to it } }

    private fun code(element: String, name: String): Code {
        val (e, s) = all.first { (e, s) -> e.name == element && s.name == name }
        return source.code(e.name, s.name, s.index, e.specimens.size)
    }

    @Test
    fun `every example has code, and none of the app's own is left out of it`() {
        // scripts/check-code.sh compiles what lands here.
        val out = File("build/examples").apply { deleteRecursively(); mkdirs() }
        all.forEachIndexed { i, (e, s) ->
            val code = source.code(e.name, s.name, s.index, e.specimens.size)
            assertTrue("${e.name}, ${s.name}", code.body.isNotBlank())
            assertFalse("${e.name}, ${s.name}", "com.marcusrosado" in code.file)
            val names = code.parts.map { it.name to it.text }
            assertEquals("${e.name}, ${s.name}", names.size, names.toSet().size)
            out.resolve("Example$i.kt").writeText(
                code.file.replaceFirst("\n\n", "\n\npackage examples.e$i\n\nimport com.marcusrosado.showroom.R\n"),
            )
        }
    }

    @Test
    fun `words from the samples are written out`() {
        assertEquals("Button({}, enabled = false) { Text(\"Save\") }", code("Button", "Button").body.lines()[7].trim())
        assertTrue(code("Button", "Button").parts.none { it.name == "Sample" })
    }

    @Test
    fun `an example made in a loop knows its turn`() {
        assertEquals("val i = 2\nToneStrip(palettes()[i])", code("Tonal palettes", "Tertiary").body)
        assertTrue(code("Tonal palettes", "TonalPalette.tone").body.startsWith("var tone by"))
        assertTrue(code("Type scale", "titleLarge").body.startsWith("val g = 2\nval group = Styles[g]\n"))
        assertTrue(code("Surface", "shape").body.startsWith("Flow(gap = 16.dp) {"))
    }

    @Test
    fun `a value shared by the examples of a page comes along`() {
        assertTrue(code("Segmented button", "SingleChoiceSegmentedButtonRow").body.startsWith("val padding = PaddingValues("))
    }

    @Test
    fun `helpers come along with what they call`() {
        val parts = code("Card", "Card").parts.map { it.name }
        assertTrue(parts.toString(), parts.containsAll(listOf("HeroCard", "PersonPhoto", "Nobody", "Sym", "springyShape", "Sample", "Person")))
        assertFalse(parts.toString(), "LocalPeople" in parts)
    }
}
