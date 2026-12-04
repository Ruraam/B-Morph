package com.ruraam.bmorph.apps

import android.graphics.drawable.Drawable
import com.ruraam.bmorph.core.AppEntry
import com.ruraam.bmorph.core.AppKey

data class AppSnapshot(
    val packageName: String,
    val className: String,
    val label: String,
    val enabled: Boolean,
    val userSerial: Long,
)

/**
 * Thin seam around the platform launcher APIs. The production implementation uses
 * `LauncherApps`; unit tests provide a deterministic fake without touching Android.
 */
interface LauncherAppsSource {
    fun userSerials(): List<Long>

    fun query(packageName: String?, userSerial: Long): List<AppSnapshot>

    fun registerListener(listener: Listener)

    fun unregisterListener(listener: Listener)

    fun launch(packageName: String, className: String, userSerial: Long)

    fun icon(packageName: String, className: String, userSerial: Long): Drawable?

    interface Listener {
        fun onPackageChanged(packageName: String, userSerial: Long)

        fun onProfilesChanged()
    }
}

internal fun AppSnapshot.toAppEntry(): AppEntry = AppEntry(
    key = AppKey(packageName, className, userSerial),
    label = label.ifBlank { packageName },
    enabled = enabled,
)
