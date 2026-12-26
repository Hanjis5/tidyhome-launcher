package com.tidyhome.launcher

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tidyhome.launcher.data.PackageChangeMonitor
import com.tidyhome.launcher.ui.LauncherEvent
import com.tidyhome.launcher.ui.LauncherViewModel
import com.tidyhome.launcher.ui.TidyHomeRoot
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()
    private lateinit var packageMonitor: PackageChangeMonitor

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        updateDefaultLauncherStatus()
    }

    private val importThemeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importThemeFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        packageMonitor = PackageChangeMonitor(applicationContext) { changedPackage ->
            runOnUiThread {
                viewModel.refreshAll(changedPackage = changedPackage)
            }
        }
        packageMonitor.start()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    if (event is LauncherEvent.ShareThemeFile) {
                        shareThemeFile(event.file, event.themeName)
                    }
                }
            }
        }

        updateDefaultLauncherStatus()

        setContent {
            TidyHomeRoot(
                viewModel = viewModel,
                onRequestDefaultLauncher = ::requestDefaultLauncherRole,
                onImportThemeClick = {
                    importThemeLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        updateDefaultLauncherStatus()
        // Reconcile on every resume so any uninstall/install while backgrounded is caught immediately
        viewModel.refreshAll()
    }

    override fun onDestroy() {
        packageMonitor.stop()
        super.onDestroy()
    }

    private fun updateDefaultLauncherStatus() {
        val isDefault = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        } else {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName == packageName
        }
        viewModel.setIsDefaultLauncher(isDefault)
    }

    private fun requestDefaultLauncherRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                roleRequestLauncher.launch(intent)
                return
            }
        }
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }.onFailure {
            Toast.makeText(this, "Open Settings → Apps → Default apps → Home app", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareThemeFile(file: File, themeName: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "TidyHome Theme: $themeName")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share theme \"$themeName\""))
        }.onFailure {
            Toast.makeText(this, "Could not share theme file.", Toast.LENGTH_SHORT).show()
        }
    }
}
