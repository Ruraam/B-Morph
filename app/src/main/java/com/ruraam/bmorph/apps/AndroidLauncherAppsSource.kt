package com.ruraam.bmorph.apps

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import androidx.core.content.ContextCompat

/**
 * Production source built only on public launcher APIs. It does not request
 * `QUERY_ALL_PACKAGES`: `LauncherApps` exposes the activities that are actually
 * launchable for the current and accessible profiles.
 */
class AndroidLauncherAppsSource(context: Context) : LauncherAppsSource {
    private val appContext = context.applicationContext
    private val launcherApps = appContext.getSystemService(LauncherApps::class.java)
    private val userManager = appContext.getSystemService(UserManager::class.java)
    private val callbackHandler = Handler(Looper.getMainLooper())
    private var registeredCallback: LauncherApps.Callback? = null
    private var registeredProfileReceiver: BroadcastReceiver? = null

    override fun userSerials(): List<Long> =
        launcherApps?.profiles.orEmpty().map(::serialFor).filter { it >= 0L }.distinct()

    override fun query(packageName: String?, userSerial: Long): List<AppSnapshot> = launcherApps?.let { launcher ->
        userFor(userSerial)?.let { user ->
            launcher.getActivityList(packageName, user).map { activity ->
                AppSnapshot(
                    packageName = activity.componentName.packageName,
                    className = activity.componentName.className,
                    label = activity.label?.toString().orEmpty(),
                    enabled = activity.applicationInfo.enabled && activity.activityInfo.enabled,
                    userSerial = userSerial,
                )
            }
        }
    }.orEmpty()

    override fun registerListener(listener: LauncherAppsSource.Listener) {
        if (registeredCallback != null) {
            return
        }
        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String, user: UserHandle) {
                notifyPackageChanged(packageName, user, listener)
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                notifyPackageChanged(packageName, user, listener)
            }

            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                notifyPackageChanged(packageName, user, listener)
            }

            override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                packageNames.forEach { notifyPackageChanged(it, user, listener) }
            }

            override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                packageNames.forEach { notifyPackageChanged(it, user, listener) }
            }

            override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) {
                packageNames.forEach { notifyPackageChanged(it, user, listener) }
            }

            override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) {
                packageNames.forEach { notifyPackageChanged(it, user, listener) }
            }
        }
        registeredCallback = callback
        launcherApps?.registerCallback(callback, callbackHandler)
        registerProfileReceiver(listener)
    }

    override fun unregisterListener(listener: LauncherAppsSource.Listener) {
        registeredCallback?.let { launcherApps?.unregisterCallback(it) }
        registeredCallback = null
        registeredProfileReceiver?.let(appContext::unregisterReceiver)
        registeredProfileReceiver = null
    }

    override fun launch(packageName: String, className: String, userSerial: Long) {
        val launcher = checkNotNull(launcherApps) { "LauncherApps is unavailable" }
        val user = checkNotNull(userFor(userSerial)) { "User profile is unavailable" }
        launcher.startMainActivity(ComponentName(packageName, className), user, null, null)
    }

    override fun icon(packageName: String, className: String, userSerial: Long): Drawable? =
        launcherApps?.let { launcher ->
            userFor(userSerial)?.let { user ->
                launcher.getActivityList(packageName, user)
                    .firstOrNull { it.componentName.className == className }
                    ?.getBadgedIcon(0)
            }
        }

    private fun registerProfileReceiver(listener: LauncherAppsSource.Listener) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                listener.onProfilesChanged()
            }
        }
        val filter = IntentFilter().apply {
            addAction(ACTION_PROFILE_ADDED)
            addAction(ACTION_PROFILE_REMOVED)
            addAction(ACTION_PROFILE_ACCESSIBLE)
            addAction(ACTION_PROFILE_INACCESSIBLE)
        }
        ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        registeredProfileReceiver = receiver
    }

    private fun notifyPackageChanged(packageName: String, user: UserHandle, listener: LauncherAppsSource.Listener) {
        val serial = serialFor(user)
        if (serial >= 0L) {
            listener.onPackageChanged(packageName, serial)
        } else {
            listener.onProfilesChanged()
        }
    }

    private fun userFor(serial: Long): UserHandle? = launcherApps?.profiles?.firstOrNull { serialFor(it) == serial }

    private fun serialFor(user: UserHandle): Long =
        userManager?.getSerialNumberForUser(user) ?: user.hashCode().toLong()

    private companion object {
        // String literals avoid InlinedApi lint on minSdk 31; values match Intent constants.
        const val ACTION_PROFILE_ADDED = "android.intent.action.PROFILE_ADDED"
        const val ACTION_PROFILE_REMOVED = "android.intent.action.PROFILE_REMOVED"
        const val ACTION_PROFILE_ACCESSIBLE = "android.intent.action.PROFILE_ACCESSIBLE"
        const val ACTION_PROFILE_INACCESSIBLE = "android.intent.action.PROFILE_INACCESSIBLE"
    }
}
