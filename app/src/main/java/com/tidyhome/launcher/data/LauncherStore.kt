package com.tidyhome.launcher.data

import android.content.Context
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LauncherTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Atomic on-device persistence for layout, settings, and imported/custom themes.
 * Writes to temp files and atomically renames so state survives crashes, restarts, and reboots.
 */
class LauncherStore(private val context: Context) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val mutex = Mutex()
    private val stateDir: File get() = File(context.filesDir, "tidyhome_state").apply { mkdirs() }
    private val themesDir: File get() = File(context.filesDir, "themes").apply { mkdirs() }
    private val layoutFile: File get() = File(stateDir, "layout.json")
    private val settingsFile: File get() = File(stateDir, "settings.json")

    suspend fun loadLayout(): LauncherLayoutState? = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = layoutFile
            if (!file.exists()) return@withLock null
            runCatching {
                json.decodeFromString<LauncherLayoutState>(file.readText())
            }.getOrNull()
        }
    }

    suspend fun saveLayout(layout: LauncherLayoutState) = withContext(Dispatchers.IO) {
        mutex.withLock {
            atomicWrite(layoutFile, json.encodeToString(layout))
        }
    }

    suspend fun loadSettings(): LauncherSettings = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = settingsFile
            if (!file.exists()) return@withLock LauncherSettings()
            runCatching {
                val raw = file.readText()
                    .replace("\"WIDGET_PAGE\"", "\"LOCAL_PANEL\"")
                    .replace("\"NEWS_FEED\"", "\"LOCAL_PANEL\"")
                json.decodeFromString<LauncherSettings>(raw)
            }.getOrDefault(LauncherSettings())
        }
    }

    suspend fun saveSettings(settings: LauncherSettings) = withContext(Dispatchers.IO) {
        mutex.withLock {
            atomicWrite(settingsFile, json.encodeToString(settings))
        }
    }

    suspend fun loadCustomThemes(): List<LauncherTheme> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val dir = themesDir
            dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
                ?.sortedBy { it.name }
                ?.mapNotNull { file ->
                    when (val result = ThemeSerializer.decodeAndValidate(runCatching { file.readText() }.getOrDefault(""))) {
                        is ThemeImportResult.Success -> result.theme
                        is ThemeImportResult.Failure -> null
                    }
                }
                .orEmpty()
        }
    }

    suspend fun saveCustomTheme(theme: LauncherTheme) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val safeId = theme.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(themesDir, "$safeId${LauncherTheme.FILE_EXTENSION}")
            atomicWrite(file, ThemeSerializer.encode(theme))
        }
    }

    suspend fun deleteCustomTheme(themeId: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val safeId = themeId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            File(themesDir, "$safeId${LauncherTheme.FILE_EXTENSION}").delete()
        }
    }

    suspend fun writeShareableThemeFile(theme: LauncherTheme): File = withContext(Dispatchers.IO) {
        val shareDir = File(context.cacheDir, "themes").apply { mkdirs() }
        val file = File(shareDir, ThemeSerializer.suggestedFileName(theme))
        atomicWrite(file, ThemeSerializer.encode(theme))
        file
    }

    suspend fun writeShareableBackupFile(bundle: com.tidyhome.launcher.model.LauncherBackupBundle): File = withContext(Dispatchers.IO) {
        val shareDir = File(context.cacheDir, "themes").apply { mkdirs() }
        val file = File(shareDir, "tidyhome-backup${com.tidyhome.launcher.model.LauncherBackupBundle.FILE_EXTENSION}")
        atomicWrite(file, LayoutBackupSerializer.encode(bundle))
        file
    }

    private fun atomicWrite(target: File, content: String) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(content)
        if (!temp.renameTo(target)) {
            target.writeText(content)
            temp.delete()
        }
    }
}
