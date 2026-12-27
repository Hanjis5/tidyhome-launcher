package com.tidyhome.launcher.data

import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.LauncherBackupBundle
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LauncherTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

sealed class BackupImportResult {
    data class Success(
        val bundle: LauncherBackupBundle,
        val restoredLayout: LauncherLayoutState,
        val skippedMissingCount: Int,
        val skippedMissingLabels: List<String>,
    ) : BackupImportResult()

    data class Failure(val reason: String) : BackupImportResult()
}

/**
 * Serializes and restores portable `.tidybackup.json` files (local SAF only, zero cloud/account).
 * Skips and reports missing apps during restore and compacts gaps cleanly.
 */
object LayoutBackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(bundle: LauncherBackupBundle): String = json.encodeToString(bundle)

    fun decodeAndRestore(
        rawJson: String,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        nowMs: Long = System.currentTimeMillis(),
    ): BackupImportResult {
        if (rawJson.isBlank()) {
            return BackupImportResult.Failure("Backup file is empty.")
        }
        val bundle = try {
            json.decodeFromString<LauncherBackupBundle>(rawJson)
        } catch (e: Exception) {
            return BackupImportResult.Failure("Invalid backup JSON: ${e.message?.lineSequence()?.firstOrNull() ?: "parse error"}")
        }
        if (bundle.backupVersion > LauncherBackupBundle.CURRENT_BACKUP_VERSION) {
            return BackupImportResult.Failure("Backup requires newer version v${bundle.backupVersion}.")
        }

        val installedKeys = installedApps.map { it.componentKey }.toSet()
        val missingLabels = linkedSetOf<String>()
        bundle.layout.placements.forEach {
            if (it.componentKey !in installedKeys) missingLabels.add(it.label)
        }
        bundle.layout.dockItems.forEach {
            if (it.componentKey !in installedKeys) missingLabels.add(it.label)
        }
        bundle.layout.folders.forEach { folder ->
            folder.memberComponentKeys.forEach { key ->
                if (key !in installedKeys) {
                    val pkg = key.substringBefore('/')
                    missingLabels.add(pkg)
                }
            }
        }

        // Reconcile drops missing apps/folders and compacts gaps cleanly
        val restored = LayoutOrganizer.reconcile(
            current = bundle.layout,
            installedApps = installedApps,
            grid = grid,
            autoCompact = true,
            keepDockSeparate = bundle.settings.keepDockSeparateFromHome,
            nowMs = nowMs,
        )

        return BackupImportResult.Success(
            bundle = bundle,
            restoredLayout = restored,
            skippedMissingCount = missingLabels.size,
            skippedMissingLabels = missingLabels.toList(),
        )
    }
}
