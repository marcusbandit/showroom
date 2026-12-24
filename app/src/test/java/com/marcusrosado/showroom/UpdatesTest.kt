package com.marcusrosado.showroom

import com.marcusrosado.showroom.data.isNewer
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdatesTest {
    @Test
    fun `versions compare number by number`() {
        val newer = listOf("v1.2.1" to "1.2.0", "v1.10.0" to "1.9.9", "v2.0.0" to "1.9.9", "v1.2.0.1" to "1.2.0")
        val not = listOf("v1.2.0" to "1.2.0", "v1.1.9" to "1.2.0", "v1.2" to "1.2.0", "v1.9.9" to "1.10.0", "v1.2.0-rc1" to "1.2.0")
        assertEquals(newer.map { true }, newer.map { (a, b) -> isNewer(a, b) })
        assertEquals(not.map { false }, not.map { (a, b) -> isNewer(a, b) })
    }
}
