package com.galaxypulse.optimizer.data.model

enum class AppLanguage(val label: String, val code: String) {
    ENGLISH("English", "en"),
    GERMAN("Deutsch", "de")
}

enum class RefreshRatePreset(
    val label: String,
    val badge: String,
    val minHz: Float?,
    val peakHz: Float?,
    val samsungMode: Int?
) {
    ADAPTIVE("Adaptive", "Auto", null, 120f, 1),
    LOCK_120("120 Hz", "Max", 120f, 120f, 1),
    LOCK_96("96 Hz", "Bal", 96f, 96f, 1),
    LOCK_60("60 Hz", "Save", 60f, 60f, 0),
    LOCK_48("48 Hz", "Ultra", 48f, 48f, 0);

    fun toShellCommand(): String = buildString {
        if (minHz == null) {
            append("settings delete system min_refresh_rate; ")
        } else {
            append("settings put system min_refresh_rate $minHz; ")
        }
        if (peakHz == null) {
            append("settings delete system peak_refresh_rate; ")
        } else {
            append("settings put system peak_refresh_rate $peakHz; ")
        }
        if (samsungMode != null) {
            append("settings put secure refresh_rate_mode $samsungMode; ")
        }
        append("echo 'Refresh rate set to $label (min=${minHz ?: "auto"}, peak=${peakHz ?: "auto"}).'")
    }
}

enum class GameDriverMode(val label: String, val value: String) {
    DEFAULT("Default", "default"),
    GAME_DRIVER("Game Driver", "game"),
    ANGLE("ANGLE (Vulkan)", "angle")
}

data class OptimizationProfile(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val requiresRoot: Boolean = false,
    val steps: List<Pair<String, String>> // label to shell command
)

enum class DebloatTier(val label: String) {
    SAFE("Safe"),
    MODERATE("Moderate"),
    AGGRESSIVE("Aggressive")
}

data class DebloatPresetItem(
    val packageName: String,
    val label: String,
    val note: String,
    val tier: DebloatTier
)

data class SystemSnapshot(
    val id: String,
    val name: String,
    val createdAtMs: Long,
    val values: Map<String, String>,
    val disabledPackages: List<String>
)

data class TelemetrySample(
    val timestampMs: Long,
    val ramPercent: Float,
    val batteryTempC: Float,
    val batteryCurrentMa: Float
)
