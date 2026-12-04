package com.ruraam.bmorph.core

/**
 * Stable identity of a launchable activity. The component alone is not enough: the same
 * package can expose several activities and the same component can exist in several user
 * profiles. Keeping the profile in the key prevents cross-profile collisions.
 */
data class AppKey(val packageName: String, val className: String, val userSerial: Long) : Comparable<AppKey> {
    override fun compareTo(other: AppKey): Int = compareValuesBy(
        this,
        other,
        { it.packageName },
        { it.className },
        { it.userSerial },
    )
}

/**
 * Domain view of one launchable application activity. It contains no Android types so the
 * catalog rules can be tested on the JVM.
 */
data class AppEntry(val key: AppKey, val label: String, val enabled: Boolean = true)
