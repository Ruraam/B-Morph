package com.ruraam.bmorph.core

import java.text.Normalizer
import java.util.Locale

/**
 * Locale-independent text normalization used by the Phase 0 diagnostic and intended as a
 * foundation for launcher search. It deliberately performs no I/O and no Android calls.
 */
object SearchText {
    private val combiningMarks = Regex("\\p{M}+")
    private val whitespace = Regex("\\s+")

    fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(combiningMarks, "")
        .lowercase(Locale.ROOT)
        .trim()
        .replace(whitespace, " ")

    fun matches(query: String, label: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) {
            return true
        }
        val normalizedLabel = normalize(label)
        return normalizedQuery.split(' ').all(normalizedLabel::contains)
    }
}
