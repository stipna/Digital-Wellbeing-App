package com.stephan.screenlock.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class TypeTest {
    @Test
    fun `Zahlenstile nutzen Tabellenziffern`() {
        with(ScreenLockType) { listOf(display, hero, rowValue, secondary) }.forEach {
            assertEquals(TABULAR_FIGURES, it.fontFeatureSettings)
        }
    }
}
