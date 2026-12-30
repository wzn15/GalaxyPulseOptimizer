package com.galaxypulse.optimizer.data.model

enum class PrivilegeMode(val label: String, val subtitle: String) {
    AUTO("Auto", "Prefer Root if ready, else Shizuku"),
    SHIZUKU("Shizuku", "ADB shell rights without root"),
    ROOT("Root", "Full superuser (su) access"),
    NONE("Read-only", "View info & tools without executing")
}

enum class ActiveBackend(val label: String) {
    ROOT("ROOT"),
    SHIZUKU("SHIZUKU"),
    NONE("NONE")
}

enum class AccessLevel(val badge: String) {
    BOTH("Shizuku / Root"),
    ROOT_ONLY("Root Only"),
    INFO("Info / Safe")
}

enum class RiskLevel(val badge: String) {
    SAFE("Safe"),
    MODERATE("Moderate"),
    ADVANCED("Advanced")
}

enum class ActionType {
    ONE_SHOT,
    TOGGLE,
    INSPECT
}

enum class ToolCategory(val title: String, val shortTitle: String, val description: String) {
    RAM("RAM & Memory", "RAM", "Reclaim memory, tune RAM Plus, manage cached apps & LMKD"),
    STORAGE("Storage & Cache", "Storage", "Trim caches, ART dexopt, clear temp files & fstrim"),
    ONE_UI("Samsung One UI", "One UI", "Refresh rate, animations, battery protection, GOS & features"),
    BATTERY("Battery & Doze", "Battery", "Doze engine, standby buckets, scan drain & battery stats"),
    DEBLOAT("Debloater & Apps", "Debloat", "Safely disable Samsung, carrier & telemetry bloatware"),
    NETWORK("Network & DNS", "Network", "Private DNS presets, Wi-Fi throttling, ping & TCP tweaks"),
    DISPLAY_AUDIO("Display & Audio", "Display", "DPI, resolution, font scale, dark mode, audio & haptics"),
    KERNEL_SYSTEM("System & Kernel", "Kernel", "CPU governor, I/O scheduler, VM tuning, logs & diagnostics")
}

data class OptimizationTool(
    val id: String,
    val title: String,
    val description: String,
    val category: ToolCategory,
    val command: String,
    val revertCommand: String? = null,
    val revertLabel: String = "Revert",
    val accessLevel: AccessLevel = AccessLevel.BOTH,
    val riskLevel: RiskLevel = RiskLevel.SAFE,
    val actionType: ActionType = ActionType.ONE_SHOT,
    val quickBoostEligible: Boolean = false,
    val tags: List<String> = emptyList()
)

data class CommandResult(
    val command: String,
    val backend: ActiveBackend,
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val durationMs: Long,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val isSuccess: Boolean get() = exitCode == 0
    val combinedOutput: String
        get() = buildString {
            if (stdout.isNotBlank()) append(stdout.trim())
            if (stderr.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(stderr.trim())
            }
            if (isEmpty()) {
                append(if (isSuccess) "Completed successfully (no output)." else "Exited with code $exitCode.")
            }
        }
}

data class LogEntry(
    val id: Long,
    val title: String,
    val result: CommandResult
)

data class PrivilegeStatus(
    val selectedMode: PrivilegeMode = PrivilegeMode.AUTO,
    val shizukuInstalled: Boolean = false,
    val shizukuRunning: Boolean = false,
    val shizukuPermissionGranted: Boolean = false,
    val shizukuServiceBound: Boolean = false,
    val shizukuUid: Int = -1,
    val rootAvailable: Boolean = false,
    val rootGranted: Boolean = false,
    val activeBackend: ActiveBackend = ActiveBackend.NONE,
    val statusMessage: String = "Checking privilege backends..."
)

data class DeviceMetrics(
    val manufacturer: String = "Unknown",
    val model: String = "Unknown",
    val deviceName: String = "Unknown",
    val androidVersion: String = "Unknown",
    val sdkInt: Int = 0,
    val oneUiVersion: String = "Not detected",
    val isSamsung: Boolean = false,
    val socHardware: String = "Unknown",
    val securityPatch: String = "Unknown",
    val totalRamMb: Long = 0,
    val availableRamMb: Long = 0,
    val usedRamMb: Long = 0,
    val lowMemory: Boolean = false,
    val totalStorageGb: Float = 0f,
    val usedStorageGb: Float = 0f,
    val freeStorageGb: Float = 0f,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val batteryStatus: String = "Unknown",
    val batteryHealth: String = "Unknown",
    val uptimeMinutes: Long = 0
) {
    val ramUsageFraction: Float
        get() = if (totalRamMb > 0) (usedRamMb.toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f) else 0f

    val storageUsageFraction: Float
        get() = if (totalStorageGb > 0f) (usedStorageGb / totalStorageGb).coerceIn(0f, 1f) else 0f
}

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val isSystem: Boolean,
    val isSamsung: Boolean,
    val isEnabled: Boolean,
    val versionName: String,
    val targetSdk: Int
)

enum class AppFilter(val label: String) {
    ALL("All"),
    USER("User"),
    SAMSUNG("Samsung"),
    SYSTEM("System"),
    DISABLED("Disabled")
}

enum class StandbyBucket(val label: String, val value: String) {
    ACTIVE("Active", "active"),
    WORKING_SET("Working Set", "working_set"),
    FREQUENT("Frequent", "frequent"),
    RARE("Rare", "rare"),
    RESTRICTED("Restricted", "restricted")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    SYSTEM("System"),
    LIGHT("Light")
}

enum class ThemeStyle(val label: String, val subtitle: String) {
    MATERIAL_3("Material 3", "Balanced tonal Material 3 surfaces"),
    MATERIAL_YOU("Material You", "Dynamic wallpaper colors (Android 12+)"),
    FROSTED_GLASS("Frosted Glass", "Translucent glassmorphism over ambient glow"),
    AMOLED_PURE("AMOLED Pure", "True #000000 black for Samsung OLEDs"),
    ONE_UI_OCEAN("One UI Ocean", "Deep cobalt & cyan Samsung-inspired look"),
    CYBER_PULSE("Cyber Pulse", "High-contrast violet & neon cyan accents")
}

enum class AccentPreset(val label: String, val colorHex: Long) {
    SAPPHIRE("Sapphire", 0xFF3B82F6),
    CYAN("Cyan", 0xFF06B6D4),
    EMERALD("Emerald", 0xFF10B981),
    VIOLET("Violet", 0xFF8B5CF6),
    AMBER("Amber", 0xFFF59E0B),
    ROSE("Rose", 0xFFF43F5E)
}

enum class GraphicsRenderer(
    val label: String,
    val propValue: String,
    val description: String,
    val command: String
) {
    DEFAULT(
        label = "Default",
        propValue = "",
        description = "Factory Android / Samsung One UI renderer selection",
        command = "setprop debug.hwui.renderer \"\" && echo 'HWUI renderer reset to system default.'"
    ),
    SKIA_GL(
        label = "SkiaGL",
        propValue = "skiagl",
        description = "Stable OpenGL ES Skia pipeline with broad app compatibility",
        command = "setprop debug.hwui.renderer skiagl && echo 'HWUI renderer set to SkiaGL (OpenGL).'"
    ),
    SKIA_VK(
        label = "SkiaVK",
        propValue = "skiavk",
        description = "Modern Vulkan Skia pipeline for smoother frame pacing on Galaxy GPUs",
        command = "setprop debug.hwui.renderer skiavk && echo 'HWUI renderer set to SkiaVK (Vulkan).'"
    ),
    OPENGL(
        label = "OpenGL",
        propValue = "opengl",
        description = "Legacy OpenGL ES renderer fallback for older apps",
        command = "setprop debug.hwui.renderer opengl && echo 'HWUI renderer set to legacy OpenGL.'"
    )
}
