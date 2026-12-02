package com.ruraam.bmorph.core

/**
 * Pure catalog rules shared by the initial load and incremental package updates.
 *
 * Ordering is deterministic and independent of the device locale: labels are compared on
 * their accent-folded, lower-cased form, then on the original label, then on the stable
 * component/profile key. This avoids reordering when the same label appears twice.
 */
object AppCatalog {
    private val ordering: Comparator<AppEntry> =
        compareBy<AppEntry> { SearchText.normalize(it.label) }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            .thenBy { it.key }

    fun normalize(entries: List<AppEntry>): List<AppEntry> = entries.distinctBy(AppEntry::key).sortedWith(ordering)

    /**
     * Replaces every entry of one package in one profile with the freshly queried
     * activities. An empty [replacements] list therefore removes a package that was
     * uninstalled or disabled, without reloading the other packages or profiles.
     */
    fun mergePackage(
        current: List<AppEntry>,
        packageName: String,
        userSerial: Long,
        replacements: List<AppEntry>,
    ): List<AppEntry> {
        val retained = current.filterNot {
            it.key.packageName == packageName && it.key.userSerial == userSerial
        }
        return normalize(retained + replacements)
    }
}
