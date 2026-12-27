package com.tidyhome.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import com.tidyhome.launcher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads launchable apps from Android PackageManager, caches rendered icon bitmaps,
 * and launches activities safely without dead-icon crashes.
 */
class AppRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, Bitmap>()
    private val selfPackage = context.packageName
    private val customIconRepo = CustomIconRepository(context)

    fun clearAllIconCache() {
        iconCache.clear()
    }

    suspend fun loadLaunchableApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val apps = resolveInfos.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName ?: return@mapNotNull null
            // Hide TidyHome itself from its own app grid to avoid clutter
            if (pkg == selfPackage) return@mapNotNull null

            val cls = activityInfo.name ?: return@mapNotNull null
            val key = "$pkg/$cls"
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
            val rawDrawable = runCatching { info.loadIcon(pm) }.getOrNull()
            val bitmap = iconCache[key] ?: (
                customIconRepo.loadCustomIconBitmap(key) ?: rawDrawable?.let {
                    runCatching { renderIconBitmap(it) }.getOrNull()
                }
                )?.also { iconCache[key] = it }
            val monoBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !customIconRepo.hasCustomIcon(key) &&
                rawDrawable is android.graphics.drawable.AdaptiveIconDrawable
            ) {
                rawDrawable.monochrome?.let { mono ->
                    runCatching { renderIconBitmap(mono) }.getOrNull()
                }
            } else null

            val installTime = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).lastUpdateTime
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0).lastUpdateTime
                }
            }.getOrDefault(0L)

            val apkSize = runCatching {
                val src = activityInfo.applicationInfo?.sourceDir
                if (src != null) java.io.File(src).length() else 0L
            }.getOrDefault(0L)

            AppInfo(
                packageName = pkg,
                activityName = cls,
                label = label,
                icon = bitmap,
                monochromeIcon = monoBitmap,
                accentColorArgb = sampleAccentColor(bitmap, pkg),
                installTimeMs = installTime,
                sizeBytes = apkSize,
            )
        }

        // Prune icon cache entries for uninstalled components
        val liveKeys = apps.map { it.componentKey }.toSet()
        iconCache.keys.removeAll { it !in liveKeys }

        apps.distinctBy { it.componentKey }
    }

    fun launchApp(packageName: String, activityName: String): Boolean {
        return try {
            val component = ComponentName(packageName, activityName)
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                this.component = component
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            val fallback = pm.getLaunchIntentForPackage(packageName) ?: return false
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestUninstall(packageName: String): Boolean {
        val packageUri = android.net.Uri.fromParts("package", packageName, null)
        val deleteIntent = Intent(Intent.ACTION_DELETE, packageUri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        if (runCatching { context.startActivity(deleteIntent) }.isSuccess) {
            return true
        }
        @Suppress("DEPRECATION")
        val legacyUninstall = Intent(Intent.ACTION_UNINSTALL_PACKAGE, packageUri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        if (runCatching { context.startActivity(legacyUninstall) }.isSuccess) {
            return true
        }
        openAppInfo(packageName)
        return false
    }

    fun clearIconCacheForPackage(packageName: String) {
        iconCache.keys.removeAll { it.startsWith("$packageName/") }
    }

    private fun renderIconBitmap(drawable: Drawable, sizePx: Int = 144): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun sampleAccentColor(bitmap: Bitmap?, fallbackSeed: String): Int {
        if (bitmap != null && !bitmap.isRecycled) {
            val cx = bitmap.width / 2
            val cy = bitmap.height / 2
            val pixel = bitmap.getPixel(cx, cy)
            if ((pixel ushr 24) > 128) return pixel
        }
        val palette = listOf(
            0xFF6366F1.toInt(),
            0xFF0EA5E9.toInt(),
            0xFF10B981.toInt(),
            0xFFF59E0B.toInt(),
            0xFFEC4899.toInt(),
            0xFF8B5CF6.toInt(),
        )
        return palette[(fallbackSeed.hashCode().and(0x7fffffff)) % palette.size]
    }
}
