package com.ruraam.bmorph.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTextTest {
    @Test
    fun `normalize removes diacritics and collapses whitespace`() {
        assertEquals("cafe au lait", SearchText.normalize("  Café   au lait "))
    }

    @Test
    fun `normalize is locale independent for dotted capital i`() {
        assertEquals("istanbul", SearchText.normalize("İstanbul"))
    }

    @Test
    fun `matches ignores accents and case`() {
        assertTrue(SearchText.matches("cafe", "Café au lait"))
        assertTrue(SearchText.matches("AU CAFE", "Café au lait"))
    }

    @Test
    fun `matches requires every query token`() {
        assertTrue(SearchText.matches("cafe lait", "Café au lait"))
        assertFalse(SearchText.matches("cafe pizza", "Café au lait"))
    }

    @Test
    fun `empty query matches every label`() {
        assertTrue(SearchText.matches("", "Café au lait"))
        assertTrue(SearchText.matches("   ", "Café au lait"))
    }
}
