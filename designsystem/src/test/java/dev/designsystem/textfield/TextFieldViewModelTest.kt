package dev.designsystem.textfield

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TextFieldViewModelTest {
    @Test fun formatsSpecialValuesAndExposesRawValue() {
        val model = TextFieldViewModel(
            TextFieldModel(type = TextFieldType.SPECIAL, mask = "000.000.000-00")
        )
        model.update("12345678901")
        assertEquals("123.456.789-01", model.model.value)
        assertEquals("12345678901", model.rawValue)
        assertFalse(model.update("123.456.789-01"))
    }

    @Test fun numericValuesContainOnlyDigits() {
        val model = TextFieldViewModel(TextFieldModel(type = TextFieldType.NUMERIC))
        model.update("a12b3")
        assertEquals("123", model.model.value)
    }
}
