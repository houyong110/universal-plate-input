package io.github.plateinput

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlateKeyboardLayoutTest {
    private fun values(type: PlateType, value: String, position: Int): Set<String> =
        PlateKeyboardLayout.keysFor(type, value, position)
            .filterIsInstance<PlateKey.Character>()
            .mapTo(mutableSetOf(), PlateKey.Character::value)

    @Test
    fun `first civil position contains provinces`() {
        val keys = values(PlateType.CIVIL_STANDARD, "", 0)
        assertTrue("京" in keys)
        assertTrue("粤" in keys)
        assertFalse("A" in keys)
    }

    @Test
    fun `second civil position excludes I and O`() {
        val keys = values(PlateType.CIVIL_STANDARD, "粤", 1)
        assertTrue("A" in keys)
        assertFalse("I" in keys)
        assertFalse("O" in keys)
    }

    @Test
    fun `hong kong macao final position is constrained`() {
        val keys = values(PlateType.HONG_KONG_MACAO, "粤A1234", 6)
        assertTrue(keys == setOf("港", "澳"))
    }
}
