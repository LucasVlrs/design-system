package dev.designsystem.topbar

import org.junit.Assert.assertEquals
import org.junit.Test

class TopBarViewModelTest {
    @Test fun storesModel() {
        val viewModel = TopBarViewModel(TopBarModel("Página inicial"))
        assertEquals("Página inicial", viewModel.model.title)
    }
}
