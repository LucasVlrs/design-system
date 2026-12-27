package dev.designsystem.button

import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonViewModelTest {
    @Test fun storesModel() {
        val viewModel = ButtonViewModel(ButtonModel("Continuar"))
        assertEquals("Continuar", viewModel.model.text)
    }
}