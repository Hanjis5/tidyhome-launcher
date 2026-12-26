package com.tidyhome.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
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
import com.tidyhome.launcher.model.WidgetPlacement
import com.tidyhome.launcher.ui.LauncherEvent
import com.tidyhome.launcher.ui.LauncherViewModel
import com.tidyhome.launcher.ui.TidyHomeRoot
import com.tidyhome.launcher.ui.components.WidgetProviderOption
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()
    private lateinit var packageMonitor: PackageChangeMonitor
    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost

    private var pendingWidgetPlacement: PendingWidget? = null

    private data class PendingWidget(
        val appWidgetId: Int,
        val option: WidgetProviderOption,
        val page: Int,
        val row: Int,
        val col: Int,
    )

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

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val pending = pendingWidgetPlacement ?: return@registerForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            configureOrPlaceWidget(pending)
        } else {
            runCatching { appWidgetHost.deleteAppWidgetId(pending.appWidgetId) }
            pendingWidgetPlacement = null
        }
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val pending = pendingWidgetPlacement ?: return@registerForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            commitWidget(pending)
        } else {
            runCatching { appWidgetHost.deleteAppWidgetId(pending.appWidgetId) }
        }
        pendingWidgetPlacement = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        appWidgetManager = AppWidgetManager.getInstance(applicationContext)
        appWidgetHost = AppWidgetHost(applicationContext, APPWIDGET_HOST_ID)

        packageMonitor = PackageChangeMonitor(applicationContext) { changedPackage ->
            runOnUiThread {
                viewModel.refreshAll(changedPackage = changedPackage)
            }
        }
        packageMonitor.start()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is LauncherEvent.ShareThemeFile -> shareThemeFile(event.file, event.themeName)
                        is LauncherEvent.DeleteAppWidgetId -> {
                            runCatching { appWidgetHost.deleteAppWidgetId(event.appWidgetId) }
                        }
                        is LauncherEvent.Toast -> Unit
                    }
                }
            }
        }

        updateDefaultLauncherStatus()

        setContent {
            val providers = runCatching { appWidgetManager.installedProviders }.getOrDefault(emptyList())
            TidyHomeRoot(
                viewModel = viewModel,
                widgetProviders = providers,
                widgetViewFactory = ::createWidgetView,
                onBindWidgetRequested = ::startBindWidget,
                onRequestDefaultLauncher = ::requestDefaultLauncherRole,
                onRequestUsageAccess = ::openUsageAccessSettings,
                onImportThemeClick = {
                    importThemeLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Pressing Home while inside the launcher delivers ACTION_MAIN + CATEGORY_HOME here (singleTask)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.onHomeButtonPressed()
        } else if (intent.action == Intent.ACTION_MAIN) {
            viewModel.onHomeButtonPressed()
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
    }

    override fun onResume() {
        super.onResume()
        updateDefaultLauncherStatus()
        viewModel.refreshAll()
    }

    override fun onStop() {
        runCatching { appWidgetHost.stopListening() }
        super.onStop()
    }

    override fun onDestroy() {
        packageMonitor.stop()
        super.onDestroy()
    }

    private fun startBindWidget(option: WidgetProviderOption, page: Int, row: Int, col: Int) {
        val widgetId = appWidgetHost.allocateAppWidgetId()
        val pending = PendingWidget(widgetId, option, page, row, col)
        pendingWidgetPlacement = pending

        val allowed = appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, option.info.provider)
        if (allowed) {
            configureOrPlaceWidget(pending)
        } else {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, option.info.provider)
            }
            bindWidgetLauncher.launch(bindIntent)
        }
    }

    private fun configureOrPlaceWidget(pending: PendingWidget) {
        val info: AppWidgetProviderInfo = appWidgetManager.getAppWidgetInfo(pending.appWidgetId) ?: pending.option.info
        if (info.configure != null) {
            val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = info.configure
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pending.appWidgetId)
            }
            runCatching {
                configureWidgetLauncher.launch(configIntent)
            }.onFailure {
                commitWidget(pending)
                pendingWidgetPlacement = null
            }
        } else {
            commitWidget(pending)
            pendingWidgetPlacement = null
        }
    }

    private fun commitWidget(pending: PendingWidget) {
        val provider = pending.option.info.provider
        viewModel.addWidget(
            WidgetPlacement(
                appWidgetId = pending.appWidgetId,
                packageName = provider.packageName,
                providerClass = provider.className,
                label = pending.option.label,
                page = pending.page,
                row = pending.row,
                col = pending.col,
                colSpan = pending.option.defaultColSpan,
                rowSpan = pending.option.defaultRowSpan,
            ),
        )
    }

    private fun createWidgetView(widget: WidgetPlacement): AppWidgetHostView? {
        val info = appWidgetManager.getAppWidgetInfo(widget.appWidgetId) ?: return null
        return runCatching {
            appWidgetHost.createView(applicationContext, widget.appWidgetId, info).apply {
                setAppWidget(widget.appWidgetId, info)
            }
        }.getOrNull()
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

    private fun openUsageAccessSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }.onFailure {
            Toast.makeText(this, "Open Settings → Apps → Special app access → Usage access", Toast.LENGTH_LONG).show()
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

    companion object {
        private const val APPWIDGET_HOST_ID = 1024
    }
}
