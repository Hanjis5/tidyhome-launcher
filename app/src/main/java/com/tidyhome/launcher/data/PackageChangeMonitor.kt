package com.tidyhome.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import androidx.core.content.ContextCompat

/**
 * Monitors app installs, uninstalls, and updates via both LauncherApps.Callback
 * and package BroadcastReceiver so dead icons are removed immediately.
 */
class PackageChangeMonitor(
    private val context: Context,
    private val onPackageChanged: (packageName: String?) -> Unit,
) {
    private var registered = false
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            onPackageChanged(packageName)
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            onPackageChanged(packageName)
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            onPackageChanged(packageName)
        }

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            onPackageChanged(null)
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            onPackageChanged(null)
        }
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val pkg = intent.data?.schemeSpecificPart
            onPackageChanged(pkg)
        }
    }

    fun start() {
        if (registered) return
        registered = true

        runCatching { launcherApps?.registerCallback(launcherCallback) }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(broadcastReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(broadcastReceiver, filter)
        }
    }

    fun stop() {
        if (!registered) return
        registered = false
        runCatching { launcherApps?.unregisterCallback(launcherCallback) }
        runCatching { context.unregisterReceiver(broadcastReceiver) }
    }
}
