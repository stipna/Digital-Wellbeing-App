package com.stephan.screenlock.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class TypeTest {
    @Test
    fun `Zahlenstile nutzen Tabellenziffern`() {
        with(ScreenLockType) { listOf(displayNumber, heroNumber, streakNumber) }.forEach {
            assertEquals("tnum", it.fontFeatureSettings)
        }
    }
}
