package com.stephan.screenlock.ui.screens.lock

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownTest {
    @Test
    fun `zaehlt im Sekundentakt bis null`() = runTest {
        assertEquals(listOf(3, 2, 1, 0), countdown(3).toList())
        assertEquals(3_000L, currentTime)
    }

    @Test
    fun `Aktionen sind erst nach dem Laden und bei null frei`() {
        assertFalse(LockScreenUiState(isReady = false, secondsRemaining = 0).countdownFinished)
        assertFalse(LockScreenUiState(isReady = true, secondsRemaining = 1).countdownFinished)
        assertTrue(LockScreenUiState(isReady = true, secondsRemaining = 0).countdownFinished)
    }
}
