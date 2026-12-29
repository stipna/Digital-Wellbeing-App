package com.stephan.screenlock.service

import com.stephan.screenlock.ui.screens.lock.LockReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LockRulesTest {
    private val minute = 60_000L

    @Test
    fun `gesperrte App fragt nach, bis sie freigegeben ist`() {
        assertEquals(LockReason.BLOCKED, LockRules.onOpened(true, null, 0, bypassed = false))
        assertNull(LockRules.onOpened(true, null, 0, bypassed = true))
    }

    @Test
    fun `Freigabe einer gesperrten App endet waehrend der Nutzung`() {
        assertNull(LockRules.whileOpen(true, null, 0, bypassed = true))
        assertEquals(LockReason.BLOCKED, LockRules.whileOpen(true, null, 0, bypassed = false))
    }

    @Test
    fun `App mit Limit fragt beim Oeffnen nach, aber nicht mitten in der Sitzung`() {
        assertEquals(LockReason.LIMIT_REMINDER, LockRules.onOpened(false, 30, 5 * minute, bypassed = false))
        assertNull(LockRules.whileOpen(false, 30, 5 * minute, bypassed = false))
    }

    @Test
    fun `erreichtes Limit sperrt genau ab der Grenze und trotz Freigabe`() {
        assertNull(LockRules.onOpened(false, 30, 30 * minute - 1, bypassed = true))
        assertEquals(LockReason.LIMIT_EXCEEDED, LockRules.onOpened(false, 30, 30 * minute, bypassed = true))
        assertEquals(LockReason.LIMIT_EXCEEDED, LockRules.whileOpen(false, 30, 30 * minute, bypassed = true))
    }

    @Test
    fun `App ohne Regel bleibt offen`() {
        assertNull(LockRules.onOpened(false, null, 500 * minute, bypassed = false))
        assertNull(LockRules.whileOpen(false, null, 500 * minute, bypassed = false))
    }
}
