package com.hypermile.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hypermile.app.data.preferences.AppUiStyle
import com.hypermile.app.ui.AppViewModel
import com.hypermile.app.ui.UiEvent
import com.hypermile.app.ui.components.FloatingGlassDock
import com.hypermile.app.ui.components.GlassDockTab
import com.hypermile.app.ui.craft.CraftBottomBar
import com.hypermile.app.ui.craft.CraftEditorScreen
import com.hypermile.app.ui.craft.CraftHomeScreen
import com.hypermile.app.ui.craft.CraftSettingsScreen
import com.hypermile.app.ui.craft.CraftStatsScreen
import com.hypermile.app.ui.editor.ChargingEditorScreen
import com.hypermile.app.ui.home.HomeScreen
import com.hypermile.app.ui.settings.SettingsScreen
import com.hypermile.app.ui.stats.StatsScreen
import com.hypermile.app.ui.theme.HyperMileTheme
import com.hypermile.app.ui.theme.LocalAppPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as HyperMileApplication
        val openEditorFullCharge = intent?.getBooleanExtra(EXTRA_OPEN_EDITOR_FULL_CHARGE, false) == true

        setContent {
            val viewModel: AppViewModel = viewModel(
                factory = AppViewModel.Factory(
                    appContext = applicationContext,
                    repository = app.repository,
                    backupManager = app.backupManager
                )
            )
            val uiState by viewModel.uiState.collectAsState()

            HyperMileTheme(
                palette = uiState.settings.colorPalette,
                themeMode = uiState.settings.themeMode,
                uiStyle = uiState.settings.uiStyle
            ) {
                HyperMileAppRoot(
                    viewModel = viewModel,
                    openEditorFullChargeOnLaunch = openEditorFullCharge
                )
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_EDITOR_FULL_CHARGE = "extra_open_editor_full_charge"
    }
}

private val DOCK_TABS = listOf(
    GlassDockTab("home", "概览", Icons.Rounded.Bolt),
    GlassDockTab("stats", "统计", Icons.Rounded.AutoGraph),
    GlassDockTab("settings", "设置", Icons.Rounded.Tune)
)

@Composable
private fun HyperMileAppRoot(
    viewModel: AppViewModel,
    openEditorFullChargeOnLaunch: Boolean
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val pendingRestore by viewModel.pendingRestoreSnapshot.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val palette = LocalAppPalette.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelTab = DOCK_TABS.any { it.route == currentRoute }

    // SAF & Permission Launchers
    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportJsonToUri(uri)
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportCsvToUri(uri)
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.prepareRestoreFromUri(uri)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.sendTestNotification()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.LaunchShareIntent -> {
                    runCatching { context.startActivity(event.intent) }
                        .onFailure {
                            snackbarHostState.showSnackbar("未找到可接收备份文件的应用")
                        }
                }
            }
        }
    }

    LaunchedEffect(openEditorFullChargeOnLaunch) {
        if (openEditorFullChargeOnLaunch) {
            navController.navigate("editor/0?fullCharge=true")
        }
    }

    val isCraftStyle = uiState.settings.uiStyle == AppUiStyle.CRAFT

    val onNavigateTab: (GlassDockTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.weight(1f)
            ) {
                composable("home") {
                    if (isCraftStyle) {
                        CraftHomeScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::setRecordFilter,
                            onSwitchVehicle = viewModel::switchActiveVehicle,
                            onAddNormal = { navController.navigate("editor/0?fullCharge=false") },
                            onQuickFullCharge = { navController.navigate("editor/0?fullCharge=true") },
                            onRecordClick = { record ->
                                navController.navigate("editor/${record.id}?fullCharge=false")
                            }
                        )
                    } else {
                        HomeScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::setRecordFilter,
                            onSwitchVehicle = viewModel::switchActiveVehicle,
                            onQuickFullCharge = { navController.navigate("editor/0?fullCharge=true") },
                            onRecordClick = { record ->
                                navController.navigate("editor/${record.id}?fullCharge=false")
                            },
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                }

                composable("stats") {
                    if (isCraftStyle) {
                        CraftStatsScreen(
                            stats = uiState.statistics,
                            selectedPeriod = uiState.statsPeriod,
                            onSelectPeriod = viewModel::setStatsPeriod,
                            onAddClick = { navController.navigate("editor/0?fullCharge=false") }
                        )
                    } else {
                        StatsScreen(
                            stats = uiState.statistics,
                            selectedPeriod = uiState.statsPeriod,
                            onSelectPeriod = viewModel::setStatsPeriod,
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                }

                composable("settings") {
                    val onRequestNotif = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    if (isCraftStyle) {
                        CraftSettingsScreen(
                            uiState = uiState,
                            onUpdateUiStyle = viewModel::updateUiStyle,
                            onUpdateThemeMode = viewModel::updateThemeMode,
                            onUpdateHomeUnitPrice = viewModel::updateDefaultHomeUnitPrice,
                            onUpdateDefaultChargeDateMode = viewModel::updateDefaultChargeDateMode,
                            onUpdateReminderEnabled = viewModel::updateReminderEnabled,
                            onUpdateReminderTime = viewModel::updateReminderTime,
                            onUpdateReminderDays = viewModel::updateReminderDays,
                            onRequestNotificationPermission = onRequestNotif,
                            onSendTestNotification = viewModel::sendTestNotification,
                            onAddLocation = viewModel::addLocationPreset,
                            onRenameOrMergeLocation = viewModel::renameOrMergeLocation,
                            onDeleteLocation = viewModel::deleteLocationPreset,
                            onAddVehicle = viewModel::addVehicle,
                            onRenameVehicle = viewModel::renameVehicle,
                            onSwitchVehicle = viewModel::switchActiveVehicle,
                            onDeleteVehicle = viewModel::deleteVehicle,
                            onBackupJsonSaf = {
                                createJsonLauncher.launch(viewModel.backupManager.suggestJsonFileName())
                            },
                            onUploadGoogleDrive = viewModel::uploadBackupToGoogleDrive,
                            onRestoreJsonSaf = {
                                openBackupLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            onExportCsvSaf = {
                                createCsvLauncher.launch(viewModel.backupManager.suggestCsvFileName())
                            }
                        )
                    } else {
                        SettingsScreen(
                            uiState = uiState,
                            onUpdateUiStyle = viewModel::updateUiStyle,
                            onUpdateColorPalette = viewModel::updateColorPalette,
                            onUpdateThemeMode = viewModel::updateThemeMode,
                            onUpdateHomeUnitPrice = viewModel::updateDefaultHomeUnitPrice,
                            onUpdateDefaultChargeDateMode = viewModel::updateDefaultChargeDateMode,
                            onUpdateReminderEnabled = viewModel::updateReminderEnabled,
                            onUpdateReminderTime = viewModel::updateReminderTime,
                            onUpdateReminderDays = viewModel::updateReminderDays,
                            onRequestNotificationPermission = onRequestNotif,
                            onSendTestNotification = viewModel::sendTestNotification,
                            onAddLocation = viewModel::addLocationPreset,
                            onRenameOrMergeLocation = viewModel::renameOrMergeLocation,
                            onDeleteLocation = viewModel::deleteLocationPreset,
                            onAddVehicle = viewModel::addVehicle,
                            onRenameVehicle = viewModel::renameVehicle,
                            onSwitchVehicle = viewModel::switchActiveVehicle,
                            onDeleteVehicle = viewModel::deleteVehicle,
                            onBackupJsonSaf = {
                                createJsonLauncher.launch(viewModel.backupManager.suggestJsonFileName())
                            },
                            onUploadGoogleDrive = viewModel::uploadBackupToGoogleDrive,
                            onRestoreJsonSaf = {
                                openBackupLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            onExportCsvSaf = {
                                createCsvLauncher.launch(viewModel.backupManager.suggestCsvFileName())
                            },
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                }

                composable(
                    route = "editor/{recordId}?fullCharge={fullCharge}",
                    arguments = listOf(
                        navArgument("recordId") { type = NavType.LongType },
                        navArgument("fullCharge") {
                            type = NavType.BoolType
                            defaultValue = false
                        }
                    )
                ) { entry ->
                    val recordId = entry.arguments?.getLong("recordId") ?: 0L
                    val presetFull = entry.arguments?.getBoolean("fullCharge") ?: false
                    if (isCraftStyle) {
                        CraftEditorScreen(
                            editingRecordId = recordId.takeIf { it > 0L },
                            presetFullCharge = presetFull,
                            defaultHomeUnitPrice = uiState.settings.defaultHomeUnitPrice,
                            defaultChargeDateMode = uiState.settings.defaultChargeDateMode,
                            existingRecords = uiState.records,
                            locations = uiState.locations,
                            latestOdometerKm = uiState.latestOdometerKm,
                            loadRecord = { id -> viewModel.getRecordById(id) },
                            onSave = { rec ->
                                viewModel.saveRecord(rec) { navController.popBackStack() }
                            },
                            onDelete = { rec ->
                                viewModel.deleteRecord(rec) { navController.popBackStack() }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        ChargingEditorScreen(
                            editingRecordId = recordId.takeIf { it > 0L },
                            presetFullCharge = presetFull,
                            defaultHomeUnitPrice = uiState.settings.defaultHomeUnitPrice,
                            defaultChargeDateMode = uiState.settings.defaultChargeDateMode,
                            existingRecords = uiState.records,
                            locations = uiState.locations,
                            latestOdometerKm = uiState.latestOdometerKm,
                            loadRecord = { id -> viewModel.getRecordById(id) },
                            onSave = { rec ->
                                viewModel.saveRecord(rec) { navController.popBackStack() }
                            },
                            onDelete = { rec ->
                                viewModel.deleteRecord(rec) { navController.popBackStack() }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            // Craft Mode: Flush hairline bottom bar
            if (isTopLevelTab && isCraftStyle) {
                CraftBottomBar(
                    tabs = DOCK_TABS,
                    currentRoute = currentRoute,
                    onSelectTab = onNavigateTab
                )
            }
        }

        // Classic Mode: 2026 Floating Frosted-Glass Pill Dock + Detached Circle '+' Button
        if (isTopLevelTab && !isCraftStyle) {
            FloatingGlassDock(
                tabs = DOCK_TABS,
                currentRoute = currentRoute,
                showAddButton = currentRoute != "settings",
                onSelectTab = onNavigateTab,
                onAddClick = { navController.navigate("editor/0?fullCharge=false") },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Floating Snackbar gracefully above dock
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isTopLevelTab) 84.dp else 18.dp, start = 16.dp, end = 16.dp)
        )
    }

    pendingRestore?.let { snapshot ->
        AlertDialog(
            onDismissRequest = viewModel::cancelRestore,
            title = { Text("确认从备份恢复？", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "将使用该备份覆盖当前本地数据：\n" +
                        "• 车辆：${snapshot.vehicles.size} 辆\n" +
                        "• 常用地点：${snapshot.locations.size} 个\n" +
                        "• 充电记录：${snapshot.records.size} 条\n\n" +
                        "建议确认无误后再继续。"
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestore) {
                    Text("确认恢复", color = palette.accentText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelRestore) {
                    Text("取消", color = palette.textSecondary)
                }
            }
        )
    }
}
