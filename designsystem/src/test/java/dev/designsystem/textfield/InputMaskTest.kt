package dev.designsystem.textfield

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class InputMaskTest {
    @Test fun formatsCpf() {
        val mask = InputMask("000.000.000-00")
        val result = mask.format("12345678901")
        assertEquals("123.456.789-01", result.text)
        assertEquals("12345678901", result.raw)
        assertEquals(result, mask.format(result.text))
    }

    @Test fun formatsPhoneAndLetters() {
        assertEquals("(71)9999-1234", InputMask("(00)0000-0000").format("7199991234").text)
        assertEquals("AB/CD", InputMask("XX/XX").format("ABCD").text)
        assertEquals("AB", InputMask("XX/XX").format("AB").text)
    }

    @Test fun ignoresInvalidAndExtraCharacters() {
        assertEquals("12-34", InputMask("00-00").format("a12b345").text)
        assertEquals("A0B", InputMask("X\\0X").format("AB").text)
    }

    @Test fun requiresAtLeastOneSlot() {
        assertThrows(IllegalArgumentException::class.java) { InputMask("---") }
    }
}