package io.github.plateinput

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlateValidatorTest {
    @Test
    fun `normalizes spaces and lower-case latin letters`() {
        assertEquals("粤B12345", PlateValidator.normalize(" 粤b 12345 "))
    }

    @Test
    fun `validates standard civil plate`() {
        val result = PlateValidator.validate("京A12345")
        assertTrue(result.isValid)
        assertEquals(PlateType.CIVIL_STANDARD, result.detectedType)
    }

    @Test
    fun `validates both new energy layouts`() {
        assertTrue(PlateValidator.validate("粤BD12345", PlateType.CIVIL_NEW_ENERGY).isValid)
        assertTrue(PlateValidator.validate("粤B12345D", PlateType.CIVIL_NEW_ENERGY).isValid)
    }

    @Test
    fun `rejects I and O`() {
        assertFalse(PlateValidator.validate("京I12345").isValid)
        assertFalse(PlateValidator.validate("京O12345").isValid)
    }

    @Test
    fun `recognizes special plates`() {
        assertEquals(PlateType.HONG_KONG_MACAO, PlateValidator.validate("粤A1234港").detectedType)
        assertEquals(PlateType.POLICE, PlateValidator.validate("京A1234警").detectedType)
        assertEquals(PlateType.DIPLOMATIC, PlateValidator.validate("使123456").detectedType)
        assertEquals(PlateType.CIVIL_AVIATION, PlateValidator.validate("民航A1234").detectedType)
    }

    @Test
    fun `reports an unfinished plausible plate`() {
        assertEquals(PlateValidationState.INCOMPLETE, PlateValidator.validate("沪A12").state)
    }
}
