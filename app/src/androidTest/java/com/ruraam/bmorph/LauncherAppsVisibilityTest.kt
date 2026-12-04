package com.ruraam.bmorph

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression test for the launcher package-visibility declaration.
 *
 * Without the LAUNCHER `<queries>` entry in `AndroidManifest.xml`, PackageManager
 * filters this query down to the system shell on API 31+, which also starves
 * `LauncherApps.getActivityList()`. The exact count is device-dependent, but a
 * real launcher must see more than the two packages that remain visible when the
 * query is filtered.
 */
@RunWith(AndroidJUnit4::class)
class LauncherAppsVisibilityTest {
    @Test
    fun launcherIntentQuerySeesInstalledLauncherActivities() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = context.packageManager.queryIntentActivities(intent, 0)
        assertTrue(
            "Expected the launcher query to see more than 2 launchable activities, got ${activities.size}",
            activities.size > 2,
        )
    }
}
