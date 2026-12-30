package com.galaxypulse.optimizer.data.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.galaxypulse.optimizer.data.model.AppLanguage

data class AppStrings(
    val tabHome: String = "Home",
    val tabTools: String = "Tools",
    val tabCleaner: String = "Cleaner",
    val tabApps: String = "Apps",
    val tabSettings: String = "Settings",
    val homeSubtitle: String = "real tweaks • Shizuku & Root engine",
    val privilegeEngine: String = "Privilege Engine",
    val smartBoostTitle: String = "One-Tap Smart Boost",
    val smartBoostBtn: String = "Boost",
    val profilesTitle: String = "Optimization Profiles",
    val liveTelemetryTitle: String = "Live Telemetry",
    val refreshRateTitle: String = "Refresh Rate Lock",
    val categoriesTitle: String = "Optimization Categories",
    val settingsTitle: String = "Settings & Studio",
    val appearanceTitle: String = "Appearance & Theme Engine",
    val rendererTitle: String = "GPU / HWUI Renderer",
    val overlayTitle: String = "Floating Performance HUD",
    val backupTitle: String = "Backup & Restore Snapshots",
    val tilesTitle: String = "Quick Settings Tiles",
    val languageTitle: String = "Language",
    val debloatPresetsTab: String = "Debloat Presets",
    val installedAppsTab: String = "Installed Apps",
    val consoleTab: String = "Console",
    val settingsSubTab: String = "Settings"
)

val EnglishStrings = AppStrings()

val GermanStrings = AppStrings(
    tabHome = "Start",
    tabTools = "Tools",
    tabCleaner = "Reiniger",
    tabApps = "Apps",
    tabSettings = "Einstell.",
    homeSubtitle = "echte Tweaks • Shizuku & Root Engine",
    privilegeEngine = "Zugriffs-Engine",
    smartBoostTitle = "1-Tipp Smart Boost",
    smartBoostBtn = "Boost",
    profilesTitle = "Optimierungs-Profile",
    liveTelemetryTitle = "Live-Telemetrie",
    refreshRateTitle = "Bildwiederholrate sperren",
    categoriesTitle = "Optimierungs-Kategorien",
    settingsTitle = "Einstellungen & Studio",
    appearanceTitle = "Design & Theme-Engine",
    rendererTitle = "GPU / HWUI-Renderer",
    overlayTitle = "Schwebendes Performance-HUD",
    backupTitle = "Backup & Wiederherstellung",
    tilesTitle = "Schnelleinstellungen-Kacheln",
    languageTitle = "Sprache",
    debloatPresetsTab = "Debloat-Presets",
    installedAppsTab = "Installierte Apps",
    consoleTab = "Konsole",
    settingsSubTab = "Einstellungen"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.GERMAN -> GermanStrings
}

val LocalStrings = compositionLocalOf { EnglishStrings }

@Composable
fun appStrings(): AppStrings = LocalStrings.current
