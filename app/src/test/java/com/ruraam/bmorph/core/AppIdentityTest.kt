package com.ruraam.bmorph.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppIdentityTest {
    @Test
    fun `application identity is stable`() {
        assertEquals("com.ruraam.bmorph", AppIdentity.APPLICATION_ID)
    }

    @Test
    fun `phase zero platform floor and target are pinned`() {
        assertEquals(31, AppIdentity.MIN_SDK)
        assertEquals(37, AppIdentity.TARGET_SDK)
        assertEquals(0, AppIdentity.PHASE)
    }

    @Test
    fun `license is gpl3 only`() {
        assertEquals("GPL-3.0-only", AppIdentity.LICENSE)
    }
}
