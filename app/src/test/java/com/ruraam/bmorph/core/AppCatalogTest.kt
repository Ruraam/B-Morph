package com.ruraam.bmorph.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCatalogTest {
    @Test
    fun `identity includes component and user profile`() {
        val personal = entry("com.example", "Main", 0)
        val work = entry("com.example", "Main", 10)
        val otherActivity = entry("com.example", "Settings", 0)

        assertEquals(3, listOf(personal, work, otherActivity).distinct().size)
        assertFalse(personal.key == work.key)
        assertFalse(personal.key == otherActivity.key)
    }

    @Test
    fun `same component in two profiles is kept`() {
        val catalog = AppCatalog.normalize(
            listOf(
                entry("com.example", "Main", 0, "Example"),
                entry("com.example", "Main", 10, "Example"),
            ),
        )

        assertEquals(2, catalog.size)
        assertEquals(listOf(0L, 10L), catalog.map { it.key.userSerial })
    }

    @Test
    fun `multiple activities from one package are kept`() {
        val catalog = AppCatalog.normalize(
            listOf(
                entry("com.example", "Main", 0, "Example"),
                entry("com.example", "Settings", 0, "Example settings"),
            ),
        )

        assertEquals(2, catalog.size)
        assertEquals(
            setOf("Main", "Settings"),
            catalog.map { it.key.className }.toSet(),
        )
    }

    @Test
    fun `duplicate keys are deduplicated`() {
        val catalog = AppCatalog.normalize(
            listOf(
                entry("com.example", "Main", 0, "Example"),
                entry("com.example", "Main", 0, "Example"),
            ),
        )

        assertEquals(1, catalog.size)
    }

    @Test
    fun `ordering is accent and case insensitive with a stable tie break`() {
        val catalog = AppCatalog.normalize(
            listOf(
                entry("com.z", "Main", 0, "zebra"),
                entry("com.c", "Main", 0, "Café"),
                entry("com.a", "Main", 0, "cafe"),
                entry("com.b", "Main", 0, "Beta"),
            ),
        )

        assertEquals(
            listOf("Beta", "cafe", "Café", "zebra"),
            catalog.map { it.label },
        )
    }

    @Test
    fun `mergePackage replaces only the matching package and profile`() {
        val catalog = AppCatalog.mergePackage(
            current = listOf(
                entry("com.example", "Main", 0, "Example"),
                entry("com.example", "Main", 10, "Work example"),
                entry("com.other", "Main", 0, "Other"),
            ),
            packageName = "com.example",
            userSerial = 0,
            replacements = listOf(
                entry("com.example", "Main", 0, "Example updated"),
                entry("com.example", "Settings", 0, "Example settings"),
            ),
        )

        assertEquals(
            listOf("Example settings", "Example updated", "Other", "Work example"),
            catalog.map { it.label },
        )
        assertEquals(2, catalog.count { it.key.packageName == "com.example" && it.key.userSerial == 0L })
    }

    @Test
    fun `mergePackage removes an uninstalled package for one profile`() {
        val catalog = AppCatalog.mergePackage(
            current = listOf(
                entry("com.example", "Main", 0, "Example"),
                entry("com.example", "Main", 10, "Work example"),
            ),
            packageName = "com.example",
            userSerial = 0,
            replacements = emptyList(),
        )

        assertEquals(1, catalog.size)
        assertEquals(10L, catalog.single().key.userSerial)
    }

    @Test
    fun `disabled entries survive normalization`() {
        val catalog = AppCatalog.normalize(
            listOf(entry("com.example", "Main", 0, "Example", enabled = false)),
        )

        assertEquals(1, catalog.size)
        assertFalse(catalog.single().enabled)
        assertTrue(catalog.single().key.packageName == "com.example")
    }

    private fun entry(
        packageName: String,
        className: String,
        userSerial: Long,
        label: String = "Example",
        enabled: Boolean = true,
    ): AppEntry = AppEntry(
        key = AppKey(packageName, className, userSerial),
        label = label,
        enabled = enabled,
    )
}
