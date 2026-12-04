package com.ruraam.bmorph.apps

import android.content.ActivityNotFoundException
import android.graphics.drawable.Drawable
import com.ruraam.bmorph.core.AppEntry
import com.ruraam.bmorph.core.AppKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherAppsRepositoryTest {
    @Test
    fun `loadAll normalizes and sorts apps across profiles`() = runBlocking {
        val source = FakeSource().apply {
            apps[0] = mutableListOf(
                snapshot("com.b", "Main", "Beta"),
                snapshot("com.a", "Main", "café"),
            )
            apps[10] = mutableListOf(snapshot("com.a", "Main", "café"))
        }
        val snapshot = repository(source).loadAll()

        assertEquals(3, snapshot.apps.size)
        assertEquals(listOf("Beta", "café", "café"), snapshot.apps.map { it.label })
        assertTrue(snapshot.failures.isEmpty())
    }

    @Test
    fun `loadAll keeps partial results when one profile fails`() = runBlocking {
        val source = FakeSource().apply {
            apps[0] = mutableListOf(snapshot("com.a", "Main", "Alpha"))
            apps[10] = mutableListOf(snapshot("com.b", "Main", "Beta"))
            failingProfiles += 10L
        }
        val snapshot = repository(source).loadAll()

        assertEquals(listOf("Alpha"), snapshot.apps.map { it.label })
        assertEquals(listOf(10L), snapshot.failures.map { it.userSerial })
        assertEquals("SecurityException", snapshot.failures.single().reason)
    }

    @Test
    fun `loadAll reports a profile list failure without throwing`() = runBlocking {
        val source = FakeSource().apply { failProfileList = true }
        val snapshot = repository(source).loadAll()

        assertTrue(snapshot.apps.isEmpty())
        assertNull(snapshot.failures.single().userSerial)
        assertEquals("IllegalStateException", snapshot.failures.single().reason)
    }

    @Test
    fun `loadPackage returns only the requested package and profile`() = runBlocking {
        val source = FakeSource().apply {
            apps[0] = mutableListOf(
                snapshot("com.a", "Main", "Alpha"),
                snapshot("com.b", "Main", "Beta"),
            )
            apps[10] = mutableListOf(snapshot("com.a", "Main", "Alpha work"))
        }

        val apps = repository(source).loadPackage("com.a", 0)

        assertEquals(1, apps.size)
        assertEquals("com.a", apps.single().key.packageName)
        assertEquals(0L, apps.single().key.userSerial)
    }

    @Test
    fun `package and profile changes are emitted while registered`() = runBlocking {
        val source = FakeSource()
        val repository = repository(source)
        val events = async(Dispatchers.Unconfined) { repository.changes.take(2).toList() }

        repository.register()
        source.registered?.onPackageChanged("com.a", 7L)
        source.registered?.onProfilesChanged()

        assertEquals(
            listOf(CatalogChange.PackageChanged("com.a", 7L), CatalogChange.ProfilesChanged),
            events.await(),
        )

        repository.unregister()
        assertNull(source.registered)
    }

    @Test
    fun `launch returns success when the platform accepts the component`() = runBlocking {
        val result = repository(FakeSource()).launch(entry("com.a"))

        assertEquals(LaunchResult.Success, result)
    }

    @Test
    fun `launch maps a missing activity to unavailable`() = runBlocking {
        val source = FakeSource().apply { launchFailure = ActivityNotFoundException() }

        val result = repository(source).launch(entry("com.a"))

        assertTrue(result is LaunchResult.Unavailable)
        assertEquals("ActivityNotFoundException", (result as LaunchResult.Unavailable).reason)
    }

    @Test
    fun `launch maps a security error to permission denied`() = runBlocking {
        val source = FakeSource().apply { launchFailure = SecurityException("denied") }

        val result = repository(source).launch(entry("com.a"))

        assertTrue(result is LaunchResult.PermissionDenied)
        assertEquals("SecurityException", (result as LaunchResult.PermissionDenied).reason)
    }

    @Test
    fun `launch maps an unavailable profile to unavailable`() = runBlocking {
        val source = FakeSource().apply { launchFailure = IllegalStateException("gone") }

        val result = repository(source).launch(entry("com.a"))

        assertTrue(result is LaunchResult.Unavailable)
        assertEquals("IllegalStateException", (result as LaunchResult.Unavailable).reason)
    }

    @Test
    fun `launch maps a malformed component to failed`() = runBlocking {
        val source = FakeSource().apply { launchFailure = IllegalArgumentException("bad") }

        val result = repository(source).launch(entry("com.a"))

        assertTrue(result is LaunchResult.Failed)
        assertEquals("IllegalArgumentException", (result as LaunchResult.Failed).reason)
    }

    @Test
    fun `blank platform labels fall back to the package name`() {
        val app = snapshot("com.example", "Main", "").toAppEntry()

        assertEquals("com.example", app.label)
        assertEquals(AppKey("com.example", "Main", 0), app.key)
    }

    private fun repository(source: FakeSource): LauncherAppsRepository = LauncherAppsRepository(
        source = source,
        iconCache = BoundedIconCache(),
        ioDispatcher = Dispatchers.Unconfined,
    )

    private fun entry(packageName: String): AppEntry = AppSnapshot(
        packageName = packageName,
        className = "Main",
        label = "Example",
        enabled = true,
        userSerial = 0,
    ).toAppEntry()

    private fun snapshot(packageName: String, className: String, label: String): AppSnapshot = AppSnapshot(
        packageName = packageName,
        className = className,
        label = label,
        enabled = true,
        userSerial = 0,
    )

    private class FakeSource : LauncherAppsSource {
        val apps = linkedMapOf<Long, MutableList<AppSnapshot>>()
        val failingProfiles = mutableSetOf<Long>()
        var failProfileList = false
        var launchFailure: RuntimeException? = null
        var registered: LauncherAppsSource.Listener? = null

        override fun userSerials(): List<Long> {
            check(!failProfileList) { "profiles unavailable" }
            return apps.keys.toList()
        }

        override fun query(packageName: String?, userSerial: Long): List<AppSnapshot> {
            if (userSerial in failingProfiles) {
                throw SecurityException("profile denied")
            }
            return apps[userSerial].orEmpty()
                .filter { packageName == null || it.packageName == packageName }
                .map { it.copy(userSerial = userSerial) }
        }

        override fun registerListener(listener: LauncherAppsSource.Listener) {
            registered = listener
        }

        override fun unregisterListener(listener: LauncherAppsSource.Listener) {
            registered = null
        }

        override fun launch(packageName: String, className: String, userSerial: Long) {
            launchFailure?.let { throw it }
        }

        override fun icon(packageName: String, className: String, userSerial: Long): Drawable? = null
    }
}
