package com.galaxypulse.optimizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.galaxypulse.optimizer.data.i18n.LocalStrings
import com.galaxypulse.optimizer.data.i18n.stringsFor
import com.galaxypulse.optimizer.ui.OptimizerViewModel
import com.galaxypulse.optimizer.ui.screens.AppsScreen
import com.galaxypulse.optimizer.ui.screens.CleanerScreen
import com.galaxypulse.optimizer.ui.screens.DashboardScreen
import com.galaxypulse.optimizer.ui.screens.SettingsScreen
import com.galaxypulse.optimizer.ui.screens.ToolsScreen
import com.galaxypulse.optimizer.ui.theme.GalaxyPulseTheme
import com.galaxypulse.optimizer.ui.theme.LocalPulseSurface

private enum class MainTab(val icon: ImageVector) {
    HOME(Icons.Rounded.Dashboard),
    TOOLS(Icons.Rounded.Tune),
    CLEANER(Icons.Rounded.CleaningServices),
    APPS(Icons.Rounded.Apps),
    SETTINGS(Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GalaxyPulseRoot()
        }
    }
}

@Composable
private fun GalaxyPulseRoot(vm: OptimizerViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val localized = remember(state.language) { stringsFor(state.language) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    CompositionLocalProvider(LocalStrings provides localized) {
        GalaxyPulseTheme(
            mode = state.themeMode,
            style = state.themeStyle,
            accent = state.accentPreset,
            glassOpacity = state.glassOpacity,
            glassWallpaperUri = state.glassWallpaperUri
        ) {
            val surfaceStyle = LocalPulseSurface.current
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(containerColor = surfaceStyle.navBarColor) {
                        MainTab.entries.forEach { tab ->
                            val label = when (tab) {
                                MainTab.HOME -> localized.tabHome
                                MainTab.TOOLS -> "${state.tools.size} ${localized.tabTools}"
                                MainTab.CLEANER -> localized.tabCleaner
                                MainTab.APPS -> localized.tabApps
                                MainTab.SETTINGS -> localized.tabSettings
                            }
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(text = label, fontSize = 10.5.sp, maxLines = 1) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (activeTab) {
                        MainTab.HOME -> DashboardScreen(
                            state = state,
                            onSelectMode = vm::selectPrivilegeMode,
                            onRequestShizuku = vm::requestShizuku,
                            onRequestRoot = vm::requestRoot,
                            onRefresh = vm::refreshPrivileges,
                            onSmartBoost = vm::runSmartBoost,
                            onApplyProfile = vm::applyProfile,
                            onApplyRefreshRate = vm::applyRefreshRate,
                            onOpenCategory = { cat ->
                                vm.setSelectedCategory(cat)
                                activeTab = MainTab.TOOLS
                            },
                            onOpenAllTools = {
                                vm.setSelectedCategory(null)
                                activeTab = MainTab.TOOLS
                            }
                        )

                        MainTab.TOOLS -> ToolsScreen(
                            state = state,
                            canRunTool = vm::canRunTool,
                            onSelectCategory = vm::setSelectedCategory,
                            onSearchChange = vm::setToolSearch,
                            onToggleCompatible = vm::toggleOnlyCompatible,
                            onToggleSafe = vm::toggleOnlySafe,
                            onRunTool = vm::runTool
                        )

                        MainTab.CLEANER -> CleanerScreen(
                            state = state,
                            canRunTool = vm::canRunTool,
                            onRunTool = vm::runTool,
                            onRunBatch = vm::runBatchTools
                        )

                        MainTab.APPS -> AppsScreen(
                            state = state,
                            onFilterChange = vm::setAppFilter,
                            onSearchChange = vm::setAppSearch,
                            onRefresh = vm::loadApps,
                            onForceStop = vm::forceStopApp,
                            onClearCache = vm::clearAppCache,
                            onSetEnabled = vm::setAppEnabled,
                            onSetStandbyBucket = vm::setAppStandbyBucket,
                            onCompileApp = vm::compileApp,
                            onSetBgRestricted = vm::setAppBackgroundRestricted,
                            onSetGameDriver = vm::setAppGameDriver,
                            onBatchFreeze = vm::batchFreezePackages,
                            onBatchRestore = vm::batchRestorePackages
                        )

                        MainTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onThemeModeChange = vm::setThemeMode,
                            onThemeStyleChange = vm::setThemeStyle,
                            onAccentChange = vm::setAccentPreset,
                            onGlassOpacityChange = vm::setGlassOpacity,
                            onGlassWallpaperChange = vm::setGlassWallpaperUri,
                            onLanguageChange = vm::setLanguage,
                            onApplyRefreshRate = vm::applyRefreshRate,
                            onInspectRefreshRate = vm::inspectCurrentRefreshRate,
                            onApplyRenderer = vm::applyRenderer,
                            onInspectRenderer = vm::inspectCurrentRenderer,
                            onToggleOverlay = vm::toggleOverlay,
                            onCreateSnapshot = vm::createSnapshot,
                            onRestoreSnapshot = vm::restoreSnapshot,
                            onDeleteSnapshot = vm::deleteSnapshot,
                            onExportSnapshotJson = vm::exportSnapshotJson,
                            onImportSnapshotJson = vm::importSnapshotJson,
                            onSelectPrivilegeMode = vm::selectPrivilegeMode,
                            onConfirmAdvancedChange = vm::setConfirmAdvanced,
                            onShowCommandsChange = vm::setShowShellCommands,
                            onRunCustomCommand = vm::runCustomCommand,
                            onClearLogs = vm::clearLogs
                        )
                    }
                }
            }
        }
    }
}
