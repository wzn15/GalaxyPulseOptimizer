package com.galaxypulse.optimizer.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galaxypulse.optimizer.data.backup.SnapshotRepository
import com.galaxypulse.optimizer.data.catalog.OptimizationCatalog
import com.galaxypulse.optimizer.data.catalog.ProfilesAndPresets
import com.galaxypulse.optimizer.data.device.AppManagerRepository
import com.galaxypulse.optimizer.data.device.DeviceInfoProvider
import com.galaxypulse.optimizer.data.model.AccentPreset
import com.galaxypulse.optimizer.data.model.AccessLevel
import com.galaxypulse.optimizer.data.model.AppFilter
import com.galaxypulse.optimizer.data.model.AppLanguage
import com.galaxypulse.optimizer.data.model.CommandResult
import com.galaxypulse.optimizer.data.model.DeviceMetrics
import com.galaxypulse.optimizer.data.model.GameDriverMode
import com.galaxypulse.optimizer.data.model.GraphicsRenderer
import com.galaxypulse.optimizer.data.model.InstalledAppInfo
import com.galaxypulse.optimizer.data.model.LogEntry
import com.galaxypulse.optimizer.data.model.OptimizationProfile
import com.galaxypulse.optimizer.data.model.OptimizationTool
import com.galaxypulse.optimizer.data.model.PrivilegeMode
import com.galaxypulse.optimizer.data.model.PrivilegeStatus
import com.galaxypulse.optimizer.data.model.RefreshRatePreset
import com.galaxypulse.optimizer.data.model.StandbyBucket
import com.galaxypulse.optimizer.data.model.SystemSnapshot
import com.galaxypulse.optimizer.data.model.TelemetrySample
import com.galaxypulse.optimizer.data.model.ThemeMode
import com.galaxypulse.optimizer.data.model.ThemeStyle
import com.galaxypulse.optimizer.data.model.ToolCategory
import com.galaxypulse.optimizer.data.privilege.PrivilegeBridge
import com.galaxypulse.optimizer.service.PerformanceOverlayService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BoostSummary(
    val running: Boolean = false,
    val progress: Float = 0f,
    val currentStep: String = "",
    val ramBeforeUsedMb: Long = 0,
    val ramAfterUsedMb: Long = 0,
    val actionsCompleted: Int = 0,
    val actionsSucceeded: Int = 0,
    val lastRunSummary: String? = null
)

data class OptimizerUiState(
    val deviceMetrics: DeviceMetrics = DeviceMetrics(),
    val telemetryHistory: List<TelemetrySample> = emptyList(),
    val privilegeStatus: PrivilegeStatus = PrivilegeStatus(),
    val tools: List<OptimizationTool> = OptimizationCatalog.allTools,
    val profiles: List<OptimizationProfile> = ProfilesAndPresets.profiles,
    val activeProfileId: String? = null,
    val profileBusy: Boolean = false,
    val toolOutputs: Map<String, CommandResult> = emptyMap(),
    val runningToolIds: Set<String> = emptySet(),
    val appliedToggleIds: Set<String> = emptySet(),
    val selectedCategory: ToolCategory? = null,
    val toolSearchQuery: String = "",
    val onlyCompatibleTools: Boolean = false,
    val onlySafeTools: Boolean = false,
    val boostSummary: BoostSummary = BoostSummary(),
    val logs: List<LogEntry> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val appsLoading: Boolean = false,
    val appFilter: AppFilter = AppFilter.SAMSUNG,
    val appSearchQuery: String = "",
    val customCommandOutput: CommandResult? = null,
    val customCommandRunning: Boolean = false,
    val snackbarMessage: String? = null,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val themeStyle: ThemeStyle = ThemeStyle.MATERIAL_3,
    val accentPreset: AccentPreset = AccentPreset.SAPPHIRE,
    val glassOpacity: Float = 0.42f,
    val glassWallpaperUri: String? = null,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val activeRenderer: GraphicsRenderer = GraphicsRenderer.DEFAULT,
    val detectedRendererProp: String = "checking...",
    val rendererBusy: Boolean = false,
    val activeRefreshRate: RefreshRatePreset = RefreshRatePreset.ADAPTIVE,
    val detectedRefreshProp: String = "Adaptive",
    val refreshBusy: Boolean = false,
    val overlayRunning: Boolean = false,
    val snapshots: List<SystemSnapshot> = emptyList(),
    val snapshotBusy: Boolean = false,
    val confirmAdvancedActions: Boolean = true,
    val showShellCommands: Boolean = true
)

class OptimizerViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs = application.getSharedPreferences("galaxypulse_ui_prefs", Context.MODE_PRIVATE)
    private val privilegeManager = PrivilegeBridge.get(application)
    private val deviceInfoProvider = DeviceInfoProvider(application)
    private val appManagerRepository = AppManagerRepository(application)
    private val snapshotRepository = SnapshotRepository(application)

    private val _uiState = MutableStateFlow(
        OptimizerUiState(
            deviceMetrics = deviceInfoProvider.snapshot(),
            themeMode = loadEnum("theme_mode", ThemeMode.DARK),
            themeStyle = loadEnum("theme_style", ThemeStyle.MATERIAL_3),
            accentPreset = loadEnum("accent_preset", AccentPreset.SAPPHIRE),
            glassOpacity = prefs.getFloat("glass_opacity", 0.42f).coerceIn(0.22f, 0.80f),
            glassWallpaperUri = prefs.getString("glass_wallpaper_uri", null),
            language = loadEnum("app_language", AppLanguage.ENGLISH),
            activeRenderer = loadEnum("graphics_renderer", GraphicsRenderer.DEFAULT),
            activeRefreshRate = loadEnum("refresh_rate_preset", RefreshRatePreset.ADAPTIVE),
            activeProfileId = prefs.getString("active_profile", null),
            snapshots = snapshotRepository.loadSnapshots(),
            overlayRunning = PerformanceOverlayService.isRunning,
            confirmAdvancedActions = prefs.getBoolean("confirm_advanced", true),
            showShellCommands = prefs.getBoolean("show_commands", true),
            appliedToggleIds = prefs.getStringSet("applied_toggles", emptySet()) ?: emptySet()
        )
    )
    val uiState: StateFlow<OptimizerUiState> = _uiState.asStateFlow()

    private var logCounter = 1L

    init {
        viewModelScope.launch {
            privilegeManager.status.collect { status ->
                _uiState.update { it.copy(privilegeStatus = status) }
            }
        }
        viewModelScope.launch {
            privilegeManager.refreshAll()
            refreshDeviceMetrics()
            inspectCurrentRenderer()
            inspectCurrentRefreshRate()
            loadApps()
        }
        // Live telemetry sampler every 2.5 seconds for Sparkline charts
        viewModelScope.launch {
            val bm = appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            while (isActive) {
                val snap = deviceInfoProvider.snapshot()
                val rawMa = runCatching { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) }.getOrDefault(0)
                val currentMa = (if (kotlin.math.abs(rawMa) > 10_000) rawMa / 1000f else rawMa.toFloat())
                val sample = TelemetrySample(
                    timestampMs = System.currentTimeMillis(),
                    ramPercent = snap.ramUsageFraction * 100f,
                    batteryTempC = snap.batteryTempC,
                    batteryCurrentMa = currentMa
                )
                _uiState.update { state ->
                    state.copy(
                        deviceMetrics = snap,
                        overlayRunning = PerformanceOverlayService.isRunning,
                        telemetryHistory = (state.telemetryHistory + sample).takeLast(28)
                    )
                }
                delay(2500L)
            }
        }
    }

    private inline fun <reified T : Enum<T>> loadEnum(key: String, default: T): T {
        val raw = prefs.getString(key, default.name)
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setThemeStyle(style: ThemeStyle) {
        prefs.edit().putString("theme_style", style.name).apply()
        _uiState.update { it.copy(themeStyle = style, snackbarMessage = "Theme switched to ${style.label}") }
    }

    fun setAccentPreset(accent: AccentPreset) {
        prefs.edit().putString("accent_preset", accent.name).apply()
        _uiState.update { it.copy(accentPreset = accent) }
    }

    fun setGlassOpacity(value: Float) {
        val clamped = value.coerceIn(0.22f, 0.80f)
        prefs.edit().putFloat("glass_opacity", clamped).apply()
        _uiState.update { it.copy(glassOpacity = clamped) }
    }

    fun setGlassWallpaperUri(uri: String?) {
        prefs.edit().putString("glass_wallpaper_uri", uri).apply()
        _uiState.update {
            it.copy(
                glassWallpaperUri = uri,
                themeStyle = if (uri != null) ThemeStyle.FROSTED_GLASS else it.themeStyle,
                snackbarMessage = if (uri != null) "Custom wallpaper applied behind Frosted Glass." else "Glass wallpaper cleared."
            )
        }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("app_language", lang.name).apply()
        _uiState.update { it.copy(language = lang, snackbarMessage = "Language: ${lang.label}") }
    }

    fun setConfirmAdvanced(value: Boolean) {
        prefs.edit().putBoolean("confirm_advanced", value).apply()
        _uiState.update { it.copy(confirmAdvancedActions = value) }
    }

    fun setShowShellCommands(value: Boolean) {
        prefs.edit().putBoolean("show_commands", value).apply()
        _uiState.update { it.copy(showShellCommands = value) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun refreshDeviceMetrics() {
        _uiState.update { it.copy(deviceMetrics = deviceInfoProvider.snapshot()) }
    }

    // ============================================================
    // Refresh Rate Lock Controller
    // ============================================================
    fun inspectCurrentRefreshRate() {
        viewModelScope.launch {
            val res = privilegeManager.execute(
                "echo \"min=$(settings get system min_refresh_rate) peak=$(settings get system peak_refresh_rate) mode=$(settings get secure refresh_rate_mode)\"",
                AccessLevel.INFO
            )
            val txt = res.stdout.trim().ifBlank { "default" }
            val preset = when {
                txt.contains("min=120") && txt.contains("peak=120") -> RefreshRatePreset.LOCK_120
                txt.contains("min=96") && txt.contains("peak=96") -> RefreshRatePreset.LOCK_96
                txt.contains("min=60") && txt.contains("peak=60") -> RefreshRatePreset.LOCK_60
                txt.contains("min=48") && txt.contains("peak=48") -> RefreshRatePreset.LOCK_48
                else -> RefreshRatePreset.ADAPTIVE
            }
            _uiState.update { it.copy(detectedRefreshProp = txt, activeRefreshRate = preset) }
        }
    }

    fun applyRefreshRate(preset: RefreshRatePreset) {
        viewModelScope.launch {
            _uiState.update { it.copy(refreshBusy = true) }
            val res = privilegeManager.execute(preset.toShellCommand(), AccessLevel.BOTH)
            appendLog("Refresh Rate → ${preset.label}", res)
            if (res.isSuccess) {
                prefs.edit().putString("refresh_rate_preset", preset.name).apply()
                _uiState.update {
                    it.copy(
                        refreshBusy = false,
                        activeRefreshRate = preset,
                        snackbarMessage = "✓ Refresh rate set to ${preset.label}"
                    )
                }
                inspectCurrentRefreshRate()
            } else {
                _uiState.update {
                    it.copy(
                        refreshBusy = false,
                        snackbarMessage = "✗ Failed: ${res.stderr.ifBlank { "Connect Shizuku or Root" }.take(80)}"
                    )
                }
            }
        }
    }

    // ============================================================
    // GPU / HWUI Renderer Switcher
    // ============================================================
    fun inspectCurrentRenderer() {
        viewModelScope.launch {
            val res = privilegeManager.execute("echo \"$(getprop debug.hwui.renderer)\"", AccessLevel.INFO)
            val prop = res.stdout.trim()
            val resolved = when {
                prop.equals("skiavk", ignoreCase = true) -> GraphicsRenderer.SKIA_VK
                prop.equals("skiagl", ignoreCase = true) -> GraphicsRenderer.SKIA_GL
                prop.equals("opengl", ignoreCase = true) -> GraphicsRenderer.OPENGL
                else -> GraphicsRenderer.DEFAULT
            }
            _uiState.update {
                it.copy(
                    detectedRendererProp = prop.ifBlank { "default (factory)" },
                    activeRenderer = resolved
                )
            }
        }
    }

    fun applyRenderer(renderer: GraphicsRenderer) {
        viewModelScope.launch {
            _uiState.update { it.copy(rendererBusy = true) }
            val result = privilegeManager.execute(renderer.command, AccessLevel.BOTH)
            appendLog("Renderer → ${renderer.label}", result)
            if (result.isSuccess) {
                prefs.edit().putString("graphics_renderer", renderer.name).apply()
                _uiState.update {
                    it.copy(
                        rendererBusy = false,
                        activeRenderer = renderer,
                        detectedRendererProp = renderer.propValue.ifBlank { "default (factory)" },
                        snackbarMessage = "✓ Renderer set to ${renderer.label}. Newly opened apps use it immediately."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        rendererBusy = false,
                        snackbarMessage = "✗ Renderer change failed: ${result.stderr.ifBlank { "Connect Shizuku or Root" }.take(80)}"
                    )
                }
            }
        }
    }

    // ============================================================
    // One-Tap Optimization Profiles
    // ============================================================
    fun applyProfile(profile: OptimizationProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileBusy = true) }
            var ok = 0
            profile.steps.forEach { (stepLabel, cmd) ->
                val res = privilegeManager.execute(cmd, AccessLevel.BOTH)
                if (res.isSuccess) ok++
                appendLog("[${profile.title}] $stepLabel", res)
            }
            prefs.edit().putString("active_profile", profile.id).apply()
            _uiState.update {
                it.copy(
                    profileBusy = false,
                    activeProfileId = profile.id,
                    snackbarMessage = "${profile.title}: $ok/${profile.steps.size} steps applied"
                )
            }
            inspectCurrentRenderer()
            inspectCurrentRefreshRate()
            refreshDeviceMetrics()
        }
    }

    // ============================================================
    // Backup & Restore Snapshots
    // ============================================================
    fun createSnapshot(name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(snapshotBusy = true) }
            val snap = snapshotRepository.captureSnapshot(name, privilegeManager)
            _uiState.update {
                it.copy(
                    snapshotBusy = false,
                    snapshots = snapshotRepository.loadSnapshots(),
                    snackbarMessage = "✓ Saved snapshot \"${snap.name}\" (${snap.values.size} settings, ${snap.disabledPackages.size} disabled apps)"
                )
            }
        }
    }

    fun restoreSnapshot(snapshot: SystemSnapshot) {
        viewModelScope.launch {
            _uiState.update { it.copy(snapshotBusy = true) }
            val (ok, msg) = snapshotRepository.restoreSnapshot(snapshot, privilegeManager)
            _uiState.update {
                it.copy(
                    snapshotBusy = false,
                    snackbarMessage = if (ok) "✓ Restored \"${snapshot.name}\"" else "✗ Restore error: ${msg.take(80)}"
                )
            }
            inspectCurrentRenderer()
            inspectCurrentRefreshRate()
            loadApps()
        }
    }

    fun deleteSnapshot(id: String) {
        snapshotRepository.deleteSnapshot(id)
        _uiState.update { it.copy(snapshots = snapshotRepository.loadSnapshots(), snackbarMessage = "Snapshot deleted.") }
    }

    fun exportSnapshotJson(snapshot: SystemSnapshot): String = snapshotRepository.exportJson(snapshot)

    fun importSnapshotJson(rawJson: String) {
        val snap = snapshotRepository.importJson(rawJson)
        if (snap != null) {
            _uiState.update {
                it.copy(
                    snapshots = snapshotRepository.loadSnapshots(),
                    snackbarMessage = "✓ Imported snapshot \"${snap.name}\""
                )
            }
        } else {
            showMessage("✗ Invalid snapshot JSON.")
        }
    }

    // ============================================================
    // Floating Performance HUD Overlay
    // ============================================================
    fun toggleOverlay(context: Context) {
        if (PerformanceOverlayService.isRunning) {
            context.stopService(Intent(context, PerformanceOverlayService::class.java))
            _uiState.update { it.copy(overlayRunning = false, snackbarMessage = "Floating HUD stopped.") }
            return
        }
        if (!Settings.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
            showMessage("Allow 'Display over other apps' permission, then tap toggle again.")
            return
        }
        val svcIntent = Intent(context, PerformanceOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(svcIntent)
        } else {
            context.startService(svcIntent)
        }
        _uiState.update { it.copy(overlayRunning = true, snackbarMessage = "✓ Floating HUD active (drag to reposition).") }
    }

    // ============================================================
    // Privileges
    // ============================================================
    fun selectPrivilegeMode(mode: PrivilegeMode) {
        privilegeManager.setMode(mode)
        viewModelScope.launch {
            if (mode == PrivilegeMode.ROOT) {
                privilegeManager.checkRootAccess(requestShell = true)
            } else if (mode == PrivilegeMode.SHIZUKU) {
                privilegeManager.refreshShizukuState()
            }
            showMessage("Mode switched to ${mode.label}")
        }
    }

    fun requestShizuku() = showMessage(privilegeManager.requestShizukuPermission())

    fun requestRoot() {
        viewModelScope.launch {
            val ok = privilegeManager.checkRootAccess(requestShell = true)
            showMessage(
                if (ok) "Root access granted via su!"
                else "Root access unavailable or denied. You can use Shizuku mode without root."
            )
        }
    }

    fun refreshPrivileges() {
        viewModelScope.launch {
            privilegeManager.refreshAll()
            refreshDeviceMetrics()
            inspectCurrentRenderer()
            inspectCurrentRefreshRate()
            showMessage("Privilege status & metrics refreshed.")
        }
    }

    fun canRunTool(tool: OptimizationTool): Boolean = privilegeManager.canExecute(tool.accessLevel)

    fun setSelectedCategory(category: ToolCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setToolSearch(query: String) {
        _uiState.update { it.copy(toolSearchQuery = query) }
    }

    fun toggleOnlyCompatible() {
        _uiState.update { it.copy(onlyCompatibleTools = !it.onlyCompatibleTools) }
    }

    fun toggleOnlySafe() {
        _uiState.update { it.copy(onlySafeTools = !it.onlySafeTools) }
    }

    fun runTool(tool: OptimizationTool, useRevert: Boolean = false) {
        val command = if (useRevert) tool.revertCommand ?: return else tool.command
        val actionTitle = if (useRevert) "${tool.title} (Revert)" else tool.title
        viewModelScope.launch {
            _uiState.update { it.copy(runningToolIds = it.runningToolIds + tool.id) }
            val result = privilegeManager.execute(command, tool.accessLevel)
            appendLog(actionTitle, result)
            _uiState.update { state ->
                val updatedToggles = state.appliedToggleIds.toMutableSet()
                if (result.isSuccess && tool.revertCommand != null) {
                    if (useRevert) updatedToggles.remove(tool.id) else updatedToggles.add(tool.id)
                    prefs.edit().putStringSet("applied_toggles", updatedToggles).apply()
                }
                state.copy(
                    runningToolIds = state.runningToolIds - tool.id,
                    toolOutputs = state.toolOutputs + (tool.id to result),
                    appliedToggleIds = updatedToggles,
                    deviceMetrics = deviceInfoProvider.snapshot(),
                    snackbarMessage = if (result.isSuccess) {
                        "✓ $actionTitle (${result.durationMs} ms)"
                    } else {
                        "✗ $actionTitle: ${result.stderr.ifBlank { "Exit ${result.exitCode}" }.take(80)}"
                    }
                )
            }
            if (tool.id.startsWith("ren_")) inspectCurrentRenderer()
            if (tool.id in listOf("oneui_03", "oneui_04", "oneui_05")) inspectCurrentRefreshRate()
        }
    }

    fun runBatchTools(tools: List<OptimizationTool>, label: String) {
        if (tools.isEmpty()) return
        viewModelScope.launch {
            val before = deviceInfoProvider.snapshot()
            _uiState.update {
                it.copy(
                    boostSummary = BoostSummary(
                        running = true,
                        progress = 0f,
                        currentStep = "Starting $label...",
                        ramBeforeUsedMb = before.usedRamMb
                    )
                )
            }
            var succeeded = 0
            tools.forEachIndexed { index, tool ->
                _uiState.update {
                    it.copy(
                        boostSummary = it.boostSummary.copy(
                            progress = index.toFloat() / tools.size.toFloat(),
                            currentStep = tool.title
                        ),
                        runningToolIds = it.runningToolIds + tool.id
                    )
                }
                val res = privilegeManager.execute(tool.command, tool.accessLevel)
                if (res.isSuccess) succeeded++
                appendLog("[$label] ${tool.title}", res)
                _uiState.update { state ->
                    state.copy(
                        runningToolIds = state.runningToolIds - tool.id,
                        toolOutputs = state.toolOutputs + (tool.id to res)
                    )
                }
            }
            val after = deviceInfoProvider.snapshot()
            val freedMb = (before.usedRamMb - after.usedRamMb).coerceAtLeast(0L)
            val summary = "$label complete: $succeeded/${tools.size} actions succeeded" +
                if (freedMb > 0) " • ~${freedMb} MB RAM freed" else ""
            _uiState.update {
                it.copy(
                    deviceMetrics = after,
                    boostSummary = BoostSummary(
                        running = false,
                        progress = 1f,
                        currentStep = "Done",
                        ramBeforeUsedMb = before.usedRamMb,
                        ramAfterUsedMb = after.usedRamMb,
                        actionsCompleted = tools.size,
                        actionsSucceeded = succeeded,
                        lastRunSummary = summary
                    ),
                    snackbarMessage = summary
                )
            }
        }
    }

    fun runSmartBoost() = runBatchTools(OptimizationCatalog.quickBoostTools, "Smart Boost")

    fun runCustomCommand(rawCommand: String, requireRoot: Boolean) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(customCommandRunning = true) }
            val result = privilegeManager.execute(
                cmd,
                if (requireRoot) AccessLevel.ROOT_ONLY else AccessLevel.BOTH
            )
            appendLog("Custom Shell", result)
            _uiState.update {
                it.copy(
                    customCommandRunning = false,
                    customCommandOutput = result,
                    deviceMetrics = deviceInfoProvider.snapshot()
                )
            }
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList(), snackbarMessage = "Execution log cleared.") }
    }

    // ============================================================
    // App Manager, Per-App Speed Booster & Batch Debloater
    // ============================================================
    fun loadApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(appsLoading = true) }
            val apps = appManagerRepository.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps, appsLoading = false) }
        }
    }

    fun setAppFilter(filter: AppFilter) {
        _uiState.update { it.copy(appFilter = filter) }
    }

    fun setAppSearch(query: String) {
        _uiState.update { it.copy(appSearchQuery = query) }
    }

    fun forceStopApp(app: InstalledAppInfo) =
        execAppAction("Force Stop ${app.label}", "am force-stop ${app.packageName}")

    fun clearAppCache(app: InstalledAppInfo) =
        execAppAction(
            "Clear Cache ${app.label}",
            "rm -rf /data/data/${app.packageName}/cache/* /sdcard/Android/data/${app.packageName}/cache/* 2>/dev/null; echo 'Cache cleared if permitted.'"
        )

    fun setAppEnabled(app: InstalledAppInfo, enabled: Boolean) =
        execAppAction(
            "${if (enabled) "Enable" else "Freeze"} ${app.label}",
            if (enabled) "pm enable ${app.packageName}" else "pm disable-user --user 0 ${app.packageName}",
            reloadApps = true
        )

    fun setAppStandbyBucket(app: InstalledAppInfo, bucket: StandbyBucket) =
        execAppAction("Standby ${app.label} → ${bucket.label}", "am set-standby-bucket ${app.packageName} ${bucket.value}")

    fun compileApp(app: InstalledAppInfo, mode: String) =
        execAppAction("ART Compile ($mode) ${app.label}", "cmd package compile -m $mode -f ${app.packageName}")

    fun setAppBackgroundRestricted(app: InstalledAppInfo, restrict: Boolean) =
        execAppAction(
            "${if (restrict) "Restrict" else "Allow"} BG ${app.label}",
            "cmd appops set ${app.packageName} RUN_ANY_IN_BACKGROUND ${if (restrict) "ignore" else "allow"}"
        )

    fun setAppGameDriver(app: InstalledAppInfo, mode: GameDriverMode) {
        val cmd = when (mode) {
            GameDriverMode.ANGLE ->
                "settings put global angle_gl_driver_selection_pkgs ${app.packageName}; settings put global angle_gl_driver_selection_values angle"
            GameDriverMode.GAME_DRIVER ->
                "settings put global game_driver_opt_in_apps ${app.packageName}"
            GameDriverMode.DEFAULT ->
                "settings delete global angle_gl_driver_selection_pkgs; settings delete global game_driver_opt_in_apps"
        }
        execAppAction("GPU Driver (${mode.label}) → ${app.label}", cmd)
    }

    fun batchFreezePackages(packages: List<String>) {
        if (packages.isEmpty()) return
        viewModelScope.launch {
            var ok = 0
            packages.forEach { pkg ->
                val res = privilegeManager.execute("pm disable-user --user 0 $pkg", AccessLevel.BOTH)
                if (res.isSuccess) ok++
                appendLog("Debloat Freeze $pkg", res)
            }
            loadApps()
            showMessage("✓ Froze $ok/${packages.size} bloatware packages")
        }
    }

    fun batchRestorePackages(packages: List<String>) {
        if (packages.isEmpty()) return
        viewModelScope.launch {
            var ok = 0
            packages.forEach { pkg ->
                val res = privilegeManager.execute("pm enable $pkg", AccessLevel.BOTH)
                if (res.isSuccess) ok++
                appendLog("Debloat Restore $pkg", res)
            }
            loadApps()
            showMessage("✓ Restored $ok/${packages.size} packages")
        }
    }

    private fun execAppAction(title: String, command: String, reloadApps: Boolean = false) {
        viewModelScope.launch {
            val result = privilegeManager.execute(command, AccessLevel.BOTH)
            appendLog(title, result)
            if (reloadApps && result.isSuccess) loadApps()
            showMessage(
                if (result.isSuccess) "✓ $title"
                else "✗ $title: ${result.stderr.ifBlank { "Exit ${result.exitCode}" }.take(80)}"
            )
        }
    }

    private fun appendLog(title: String, result: CommandResult) {
        val entry = LogEntry(id = logCounter++, title = title, result = result)
        _uiState.update { it.copy(logs = (listOf(entry) + it.logs).take(250)) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }
}
