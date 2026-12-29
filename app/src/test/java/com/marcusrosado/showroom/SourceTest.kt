package com.marcusrosado.showroom

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Holds examples/, where agents read the code of an example, to what the app shows. */
class SourceTest {
    private val home = File("src/main/java/com/marcusrosado/showroom")
    private val source = Source(
        (home.resolve("elements").listFiles()!!.toList() + listOf("Sample.kt", "ui/Kit.kt", "ui/PersonPhoto.kt", "ui/Theme.kt").map(home::resolve))
            .associate { it.name to it.readText() },
        Regex("""(?m)^(\w+) = "([^"]+)"$""").findAll(File("../gradle/libs.versions.toml").readText()).associate { it.groupValues[1] to it.groupValues[2] },
    )
    private val all = Catalog.sections.flatMap { it.elements }.flatMap { e -> e.specimens.map { e to it } }

    private fun code(element: String, name: String): Code {
        val (e, s) = all.first { (e, s) -> e.name == element && s.name == name }
        return source.code(e, s)
    }

    @Test
    fun `every example is written out as it is now`() {
        val files = all.associate { (e, s) -> e.file(s) to source.code(e, s) }
        assertEquals("Two examples share a file", all.size, files.size)
        for ((path, code) in files) {
            assertTrue(path, code.body.isNotBlank())
            assertEquals(path, code.parts.size, code.parts.distinctBy { it.name to it.text }.size)
        }
        val folder = File("../examples")
        if (System.getenv("WRITE_EXAMPLES") == "1") {
            folder.deleteRecursively()
            for ((path, code) in files) File("..", path).apply { parentFile!!.mkdirs() }.writeText(code.file)
        }
        val there = folder.walk().filter { it.isFile }.associate { it.relativeTo(File("..")).invariantSeparatorsPath to it.readText() }
        val stale = files.filter { (path, code) -> there[path] != code.file }.keys + (there.keys - files.keys)
        assertEquals("Run scripts/examples.sh", emptySet<String>(), stale)
    }

    @Test
    fun `what a hold copies fits in a sentence`() {
        val bar = Catalog.byId.getValue("floating-tab-bar")
        assertEquals(
            "the \"Four tabs\" example of Showroom\u2019s Floating tab bar " +
                "(https://raw.githubusercontent.com/marcusbandit/showroom/v1.8.0/examples/floating-tab-bar/Four-tabs.kt)",
            bar.reference(bar.specimens.first(), "1.8.0"),
        )
        val button = Catalog.byId.getValue("button")
        assertTrue(button.reference(button.specimens.first(), "1.8.0").startsWith("Showroom\u2019s Button (https://"))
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
    fun `a name from a library is not the one the app has`() {
        assertFalse("Role" in code("Checkbox", "Checkbox").parts.map { it.name })
        assertTrue(code("Adaptive panes", "ListDetailPaneScaffold").file.lines().any { it.startsWith("// Needs adaptive, ") })
    }

    @Test
    fun `helpers come along with what they call`() {
        val parts = code("Card", "Card").parts.map { it.name }
        assertTrue(parts.toString(), parts.containsAll(listOf("HeroCard", "PersonPhoto", "Nobody", "Sym", "springyShape", "Sample", "Person")))
        assertFalse(parts.toString(), "LocalPeople" in parts)
    }
}
