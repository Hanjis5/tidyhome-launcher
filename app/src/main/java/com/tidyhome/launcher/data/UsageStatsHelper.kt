package com.tidyhome.launcher.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.tidyhome.launcher.model.AppInfo

/**
 * Optional on-device helper for the Most-Used row.
 * Never transmits any data off-device, and returns gracefully if Usage Access is not granted.
 */
object UsageStatsHelper {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getMostUsedApps(
        context: Context,
        installedApps: List<AppInfo>,
        limit: Int = 4,
    ): List<AppInfo> {
        if (!hasUsageAccess(context) || installedApps.isEmpty() || limit <= 0) return emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return emptyList()
        val now = System.currentTimeMillis()
        val weekAgo = now - 7L * 24L * 60L * 60L * 1000L
        val stats = runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, weekAgo, now)
        }.getOrNull().orEmpty()

        val totalsByPkg = mutableMapOf<String, Long>()
        for (entry in stats) {
            if (entry.packageName == context.packageName) continue
            val time = entry.totalTimeInForeground
            if (time > 0L) {
                totalsByPkg[entry.packageName] = (totalsByPkg[entry.packageName] ?: 0L) + time
            }
        }

        val appByPkg = installedApps.groupBy { it.packageName }.mapValues { it.value.first() }
        return totalsByPkg.entries
            .sortedByDescending { it.value }
            .mapNotNull { appByPkg[it.key] }
            .take(limit)
    }
}
