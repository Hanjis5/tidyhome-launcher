package com.tidyhome.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import com.tidyhome.launcher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.FileOutputStream
import java.io.StringReader
import java.util.Locale
import java.util.zip.ZipInputStream

data class InstalledIconPack(
    val packageName: String,
    val label: String,
)

/**
 * Pure JVM-testable helpers for custom icon imports (.png, .webp, .jpg, .gif, .bmp, .zip)
 * and standard Android icon pack appfilter.xml parsing.
 */
object CustomIconParser {
    private val supportedExtensions = setOf("png", "webp", "jpg", "jpeg", "gif", "bmp")

    fun isSupportedImageName(name: String): Boolean {
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in supportedExtensions
    }

    fun safeKey(componentKey: String): String =
        componentKey.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun normalizeMatchName(raw: String): String =
        raw.substringAfterLast('/')
            .substringBeforeLast('.')
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]"), "")

    fun isSafeZipEntryName(entryName: String): Boolean {
        if (entryName.isBlank()) return false
        if (entryName.startsWith("/") || entryName.startsWith("\\")) return false
        return !entryName.split('/', '\\').any { it == ".." }
    }

    /**
     * Parses standard ADW/Nova appfilter.xml items:
     * <item component="ComponentInfo{com.pkg/com.pkg.Activity}" drawable="ic_name" />
     * Returns map of "com.pkg/com.pkg.Activity" -> "ic_name".
     */
    fun parseAppFilterXml(xml: String): Map<String, String> {
        if (xml.isBlank()) return emptyMap()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val map = mutableMapOf<String, String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name.equals("item", ignoreCase = true)) {
                val component = parser.getAttributeValue(null, "component").orEmpty().trim()
                val drawable = parser.getAttributeValue(null, "drawable").orEmpty().trim()
                if (component.startsWith("ComponentInfo{") && component.endsWith("}") && drawable.isNotBlank()) {
                    val key = component.removePrefix("ComponentInfo{").removeSuffix("}")
                    map[key] = drawable
                }
            }
            event = parser.next()
        }
        return map
    }
}

/**
 * Manages user-imported custom app icons on-device (no network, zero extra permissions):
 * - Single image files via SAF: PNG, WebP, JPEG, GIF (first frame), BMP
 * - ZIP icon packs (.zip) matched by app label or package name
 * - Installed third-party Android icon packs (Nova / ADW / Go appfilter.xml)
 */
class CustomIconRepository(private val context: Context) {
    private val overridesDir: File
        get() = File(context.filesDir, "custom_icons/overrides").apply { mkdirs() }

    private fun overrideFileFor(componentKey: String): File =
        File(overridesDir, "${CustomIconParser.safeKey(componentKey)}.png")

    fun hasCustomIcon(componentKey: String): Boolean =
        overrideFileFor(componentKey).exists()

    fun customIconCount(): Int =
        overridesDir.listFiles { f -> f.isFile && f.extension == "png" }?.size ?: 0

    fun loadCustomIconBitmap(componentKey: String): Bitmap? {
        val file = overrideFileFor(componentKey)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun clearCustomIcon(componentKey: String): Boolean =
        overrideFileFor(componentKey).delete()

    fun clearAllCustomIcons(): Int {
        val files = overridesDir.listFiles { f -> f.isFile && f.extension == "png" }.orEmpty()
        var removed = 0
        files.forEach { if (it.delete()) removed++ }
        return removed
    }

    suspend fun importSingleIcon(uri: Uri, componentKey: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not read selected image")
            val bitmap = decodeNormalizedBitmap(bytes)
                ?: error("Unsupported image format (use PNG, WebP, JPEG, GIF, or BMP)")
            saveOverridePng(componentKey, bitmap)
            bitmap.recycle()
        }
    }

    /**
     * Imports a .zip icon pack and auto-matches icons against installed apps by filename
     * (matches normalized app label or package suffix / full package name).
     * Returns number of apps matched and updated.
     */
    suspend fun importZipIconPack(uri: Uri, apps: List<AppInfo>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val byLabel = apps.groupBy { CustomIconParser.normalizeMatchName(it.label) }
            val byPkgSuffix = apps.groupBy { CustomIconParser.normalizeMatchName(it.packageName.substringAfterLast('.')) }
            val byFullPkg = apps.groupBy { CustomIconParser.normalizeMatchName(it.packageName) }

            var matchedApps = 0
            var entriesRead = 0
            context.contentResolver.openInputStream(uri)?.use { raw ->
                ZipInputStream(raw).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null && entriesRead < MAX_ZIP_ENTRIES) {
                        val name = entry.name
                        if (!entry.isDirectory &&
                            CustomIconParser.isSafeZipEntryName(name) &&
                            CustomIconParser.isSupportedImageName(name)
                        ) {
                            entriesRead++
                            val norm = CustomIconParser.normalizeMatchName(name)
                            val targets = byFullPkg[norm]
                                ?: byLabel[norm]
                                ?: byPkgSuffix[norm]
                            if (!targets.isNullOrEmpty()) {
                                val bytes = zip.readBytesBounded(MAX_ICON_BYTES)
                                val bmp = decodeNormalizedBitmap(bytes)
                                if (bmp != null) {
                                    targets.forEach { app ->
                                        saveOverridePng(app.componentKey, bmp)
                                        matchedApps++
                                    }
                                    bmp.recycle()
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: error("Could not open selected .zip file")

            if (entriesRead == 0) error("No PNG/WebP/JPG/GIF/BMP icons found inside zip")
            matchedApps
        }
    }

    fun listInstalledIconPacks(): List<InstalledIconPack> {
        val pm = context.packageManager
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
        )
        val found = linkedMapOf<String, InstalledIconPack>()
        for (action in actions) {
            val intent = Intent(action)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            resolved.forEach { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@forEach
                if (pkg == context.packageName || pkg in found) return@forEach
                val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
                found[pkg] = InstalledIconPack(pkg, label)
            }
        }
        return found.values.sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    suspend fun applyInstalledIconPack(packPackageName: String, apps: List<AppInfo>): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val pm = context.packageManager
                val res = pm.getResourcesForApplication(packPackageName)
                val xmlMap = readAppFilterFromResources(res, packPackageName)
                if (xmlMap.isEmpty()) error("Icon pack does not provide appfilter.xml")

                var applied = 0
                for (app in apps) {
                    val drawableName = xmlMap[app.componentKey]
                        ?: xmlMap.entries.firstOrNull { it.key.startsWith("${app.packageName}/") }?.value
                        ?: continue
                    val resId = res.getIdentifier(drawableName, "drawable", packPackageName)
                    if (resId == 0) continue
                    val drawable = runCatching { res.getDrawable(resId, null) }.getOrNull() ?: continue
                    val bmp = renderDrawable(drawable)
                    saveOverridePng(app.componentKey, bmp)
                    bmp.recycle()
                    applied++
                }
                applied
            }
        }

    private fun readAppFilterFromResources(res: android.content.res.Resources, pkg: String): Map<String, String> {
        // 1. Try res/xml/appfilter.xml
        val xmlId = res.getIdentifier("appfilter", "xml", pkg)
        if (xmlId != 0) {
            runCatching {
                val parser = res.getXml(xmlId)
                val map = mutableMapOf<String, String>()
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name.equals("item", ignoreCase = true)) {
                        val component = parser.getAttributeValue(null, "component").orEmpty().trim()
                        val drawable = parser.getAttributeValue(null, "drawable").orEmpty().trim()
                        if (component.startsWith("ComponentInfo{") && component.endsWith("}") && drawable.isNotBlank()) {
                            map[component.removePrefix("ComponentInfo{").removeSuffix("}")] = drawable
                        }
                    }
                    event = parser.next()
                }
                parser.close()
                if (map.isNotEmpty()) return map
            }
        }
        // 2. Fallback to assets/appfilter.xml
        return runCatching {
            val xml = res.assets.open("appfilter.xml").bufferedReader().use { it.readText() }
            CustomIconParser.parseAppFilterXml(xml)
        }.getOrDefault(emptyMap())
    }

    private fun decodeNormalizedBitmap(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > MAX_ICON_PX * 2 || bounds.outHeight / sample > MAX_ICON_PX * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        return if (decoded.width > MAX_ICON_PX || decoded.height > MAX_ICON_PX) {
            val scale = MAX_ICON_PX.toFloat() / maxOf(decoded.width, decoded.height)
            val w = (decoded.width * scale).toInt().coerceAtLeast(1)
            val h = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, w, h, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else decoded
    }

    private fun renderDrawable(drawable: Drawable): Bitmap {
        val bitmap = Bitmap.createBitmap(MAX_ICON_PX, MAX_ICON_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, MAX_ICON_PX, MAX_ICON_PX)
        drawable.draw(canvas)
        return bitmap
    }

    private fun saveOverridePng(componentKey: String, bitmap: Bitmap) {
        val file = overrideFileFor(componentKey)
        val tmp = File(file.parentFile, "${file.name}.tmp")
        FileOutputStream(tmp).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        tmp.renameTo(file)
    }

    private fun ZipInputStream.readBytesBounded(maxBytes: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (total < maxBytes) {
            val n = read(buf, 0, minOf(buf.size, maxBytes - total))
            if (n <= 0) break
            out.write(buf, 0, n)
            total += n
        }
        return out.toByteArray()
    }

    companion object {
        private const val MAX_ICON_PX = 256
        private const val MAX_ICON_BYTES = 4 * 1024 * 1024
        private const val MAX_ZIP_ENTRIES = 600
    }
}
