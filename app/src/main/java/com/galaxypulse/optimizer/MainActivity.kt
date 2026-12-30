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
import com.galaxypulse.optimizer.ui.OptimizerViewModel
import com.galaxypulse.optimizer.ui.screens.AppsScreen
import com.galaxypulse.optimizer.ui.screens.CleanerScreen
import com.galaxypulse.optimizer.ui.screens.DashboardScreen
import com.galaxypulse.optimizer.ui.screens.SettingsScreen
import com.galaxypulse.optimizer.ui.screens.ToolsScreen
import com.galaxypulse.optimizer.ui.theme.GalaxyPulseTheme
import com.galaxypulse.optimizer.ui.theme.LocalPulseSurface

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Dashboard),
    TOOLS("Tools", Icons.Rounded.Tune),
    CLEANER("Cleaner", Icons.Rounded.CleaningServices),
    APPS("Apps", Icons.Rounded.Apps),
    SETTINGS("Settings", Icons.Rounded.Settings)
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

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    GalaxyPulseTheme(
        mode = state.themeMode,
        style = state.themeStyle,
        accent = state.accentPreset,
        glassOpacity = state.glassOpacity
    ) {
        val surfaceStyle = LocalPulseSurface.current
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(containerColor = surfaceStyle.navBarColor) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = if (tab == MainTab.TOOLS) "${state.tools.size} Tools" else tab.label,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    MainTab.HOME -> DashboardScreen(
                        state = state,
                        onSelectMode = vm::selectPrivilegeMode,
                        onRequestShizuku = vm::requestShizuku,
                        onRequestRoot = vm::requestRoot,
                        onRefresh = vm::refreshPrivileges,
                        onSmartBoost = vm::runSmartBoost,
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
                        onSetStandbyBucket = vm::setAppStandbyBucket
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onThemeModeChange = vm::setThemeMode,
                        onThemeStyleChange = vm::setThemeStyle,
                        onAccentChange = vm::setAccentPreset,
                        onGlassOpacityChange = vm::setGlassOpacity,
                        onApplyRenderer = vm::applyRenderer,
                        onInspectRenderer = vm::inspectCurrentRenderer,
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
