package com.ruraam.bmorph.apps

import android.content.ActivityNotFoundException
import android.content.res.Resources
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.ruraam.bmorph.core.AppCatalog
import com.ruraam.bmorph.core.AppEntry
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

data class ProfileFailure(val userSerial: Long?, val reason: String)

data class CatalogSnapshot(val apps: List<AppEntry>, val failures: List<ProfileFailure> = emptyList())

sealed interface CatalogChange {
    data class PackageChanged(val packageName: String, val userSerial: Long) : CatalogChange

    data object ProfilesChanged : CatalogChange
}

sealed interface LaunchResult {
    data object Success : LaunchResult

    data class Unavailable(val reason: String) : LaunchResult

    data class PermissionDenied(val reason: String) : LaunchResult

    data class Failed(val reason: String) : LaunchResult
}

/**
 * Coordinates catalog queries, incremental updates, launching, and icon loading.
 * Android calls happen off the main thread; the repository only exposes data and results.
 */
class LauncherAppsRepository(
    private val source: LauncherAppsSource,
    private val iconCache: BoundedIconCache = BoundedIconCache(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _changes = MutableSharedFlow<CatalogChange>(extraBufferCapacity = 32)
    val changes: SharedFlow<CatalogChange> = _changes.asSharedFlow()

    private val listener = object : LauncherAppsSource.Listener {
        override fun onPackageChanged(packageName: String, userSerial: Long) {
            iconCache.removePackage(packageName, userSerial)
            _changes.tryEmit(CatalogChange.PackageChanged(packageName, userSerial))
        }

        override fun onProfilesChanged() {
            iconCache.clear()
            _changes.tryEmit(CatalogChange.ProfilesChanged)
        }
    }

    fun register() {
        source.registerListener(listener)
    }

    fun unregister() {
        source.unregisterListener(listener)
    }

    suspend fun loadAll(): CatalogSnapshot = withContext(ioDispatcher) {
        val profiles = try {
            source.userSerials()
        } catch (e: SecurityException) {
            return@withContext failureSnapshot(e)
        } catch (e: IllegalStateException) {
            return@withContext failureSnapshot(e)
        }

        val failures = mutableListOf<ProfileFailure>()
        val apps = mutableListOf<AppEntry>()
        profiles.forEach { serial ->
            try {
                apps += source.query(null, serial).map(AppSnapshot::toAppEntry)
            } catch (e: SecurityException) {
                failures += ProfileFailure(serial, e.javaClass.simpleName)
            } catch (e: IllegalStateException) {
                failures += ProfileFailure(serial, e.javaClass.simpleName)
            } catch (e: IllegalArgumentException) {
                failures += ProfileFailure(serial, e.javaClass.simpleName)
            }
        }
        CatalogSnapshot(AppCatalog.normalize(apps), failures)
    }

    suspend fun loadPackage(packageName: String, userSerial: Long): List<AppEntry> = withContext(ioDispatcher) {
        source.query(packageName, userSerial).map(AppSnapshot::toAppEntry)
    }

    suspend fun launch(entry: AppEntry): LaunchResult = withContext(ioDispatcher) {
        try {
            source.launch(entry.key.packageName, entry.key.className, entry.key.userSerial)
            LaunchResult.Success
        } catch (e: ActivityNotFoundException) {
            LaunchResult.Unavailable(e.javaClass.simpleName)
        } catch (e: SecurityException) {
            LaunchResult.PermissionDenied(e.javaClass.simpleName)
        } catch (e: IllegalStateException) {
            LaunchResult.Unavailable(e.javaClass.simpleName)
        } catch (e: IllegalArgumentException) {
            LaunchResult.Failed(e.javaClass.simpleName)
        }
    }

    suspend fun icon(entry: AppEntry): ImageBitmap? {
        iconCache.get(entry.key)?.let { return it }
        return withContext(ioDispatcher) {
            iconCache.get(entry.key) ?: loadIcon(entry)
        }
    }

    private fun loadIcon(entry: AppEntry): ImageBitmap? {
        val drawable = try {
            source.icon(entry.key.packageName, entry.key.className, entry.key.userSerial)
        } catch (ignored: SecurityException) {
            null
        } catch (ignored: Resources.NotFoundException) {
            null
        } ?: return null
        val bitmap = drawable.toBitmap(ICON_SIZE_PX, ICON_SIZE_PX).asImageBitmap()
        iconCache.put(entry.key, bitmap)
        return bitmap
    }

    private fun failureSnapshot(error: RuntimeException): CatalogSnapshot = CatalogSnapshot(
        apps = emptyList(),
        failures = listOf(ProfileFailure(null, error.javaClass.simpleName)),
    )

    private companion object {
        const val ICON_SIZE_PX = 192
    }
}
