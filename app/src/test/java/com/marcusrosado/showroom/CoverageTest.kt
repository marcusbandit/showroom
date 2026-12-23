package com.marcusrosado.showroom

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** The app claims to show every Material 3 component. This holds it to that. */
class CoverageTest {
    private val source = File("src/main/java").walk().filter { it.extension == "kt" }.joinToString("\n") { it.readText() }

    @Test
    fun `every public composable of the library is used`() {
        val names = File("src/test/resources/material3-composables.txt").readLines().filter { it.isNotBlank() }
        val missing = names.filterNot { Regex("""(?<![A-Za-z])$it\s*[({]""").containsMatchIn(source) }
        assertEquals("Not shown anywhere", emptyList<String>(), missing)
    }

    @Test
    fun `every shape of the library is used`() {
        val shapes = listOf(
            "Circle", "Square", "Slanted", "Arch", "Fan", "Arrow", "SemiCircle", "Oval", "Pill", "Triangle",
            "Diamond", "ClamShell", "Pentagon", "Gem", "Sunny", "VerySunny", "Cookie4Sided", "Cookie6Sided",
            "Cookie7Sided", "Cookie9Sided", "Cookie12Sided", "Ghostish", "Clover4Leaf", "Clover8Leaf", "Burst",
            "SoftBurst", "Boom", "SoftBoom", "Flower", "Puffy", "PuffyDiamond", "PixelCircle", "PixelTriangle",
            "Bun", "Heart",
        )
        val missing = shapes.filterNot { Regex("""MaterialShapes\.$it\b""").containsMatchIn(source) }
        assertEquals("Not shown anywhere", emptyList<String>(), missing)
    }

    @Test
    fun `ids are unique and every tile has something behind it`() {
        val all = Catalog.sections.flatMap { it.elements }
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(emptyList<String>(), all.filter { it.scene == null && it.specimens.isEmpty() }.map { it.name })
    }
}
