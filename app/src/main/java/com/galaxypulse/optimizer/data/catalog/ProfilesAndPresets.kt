package com.galaxypulse.optimizer.data.catalog

import com.galaxypulse.optimizer.data.model.DebloatPresetItem
import com.galaxypulse.optimizer.data.model.DebloatTier
import com.galaxypulse.optimizer.data.model.OptimizationProfile

object ProfilesAndPresets {

    val profiles: List<OptimizationProfile> = listOf(
        OptimizationProfile(
            id = "gaming",
            title = "Gaming Mode",
            subtitle = "SkiaVK + 120 Hz + Enhanced CPU + 0x anim + RAM boost",
            accentHex = 0xFF8B5CF6,
            steps = listOf(
                "Set SkiaVK Renderer" to "setprop debug.hwui.renderer skiavk",
                "Lock 120 Hz" to "settings put system min_refresh_rate 120.0; settings put system peak_refresh_rate 120.0; settings put secure refresh_rate_mode 1",
                "Enhanced Processing" to "settings put global sem_enhanced_cpu_responsiveness 1",
                "Animations 0x" to "settings put global window_animation_scale 0; settings put global transition_animation_scale 0; settings put global animator_duration_scale 0",
                "Game Driver Auto-Temp Off" to "settings put secure game_auto_temperature_control 0",
                "Kill Background Apps" to "am kill-all"
            )
        ),
        OptimizationProfile(
            id = "battery_extreme",
            title = "Battery Extreme",
            subtitle = "60 Hz + Doze timings + Scans off + AOD off + Power save",
            accentHex = 0xFF10B981,
            steps = listOf(
                "Lock 60 Hz" to "settings put system min_refresh_rate 60.0; settings put system peak_refresh_rate 60.0; settings put secure refresh_rate_mode 0",
                "Disable Wi-Fi/BLE Scans" to "settings put global wifi_scan_always_enabled 0; settings put global ble_scan_always_enabled 0; settings put system nearby_scanning_enabled 0",
                "Disable AOD" to "settings put system aod_mode 0",
                "Disable Mobile Data Always-On" to "settings put global mobile_data_always_on 0",
                "Aggressive Doze" to "settings put global device_idle_constants inactive_to=15000,sensing_to=0,locating_to=0,location_accuracy=20.0,motion_inactive_to=0,idle_after_inactive_to=0,idle_pending_to=15000,max_idle_pending_to=60000,idle_pending_factor=2.0,idle_to=1800000,max_idle_to=21600000,idle_factor=2.0",
                "Enable Power Saving" to "settings put global low_power 1"
            )
        ),
        OptimizationProfile(
            id = "daily_balanced",
            title = "Daily Balanced",
            subtitle = "Adaptive 120 Hz + 0.5x anim + Freezer on + Normal Doze",
            accentHex = 0xFF3B82F6,
            steps = listOf(
                "Adaptive Refresh Rate" to "settings delete system min_refresh_rate; settings put system peak_refresh_rate 120.0; settings put secure refresh_rate_mode 1",
                "Animations 0.5x" to "settings put global window_animation_scale 0.5; settings put global transition_animation_scale 0.5; settings put global animator_duration_scale 0.5",
                "Disable Power Saving" to "settings put global low_power 0",
                "Cached Apps Freezer On" to "settings put global cached_apps_freezer enabled",
                "Restore Default Doze" to "settings delete global device_idle_constants",
                "Enable Adaptive Battery" to "settings put global adaptive_battery_management_enabled 1"
            )
        ),
        OptimizationProfile(
            id = "privacy",
            title = "Privacy Hardened",
            subtitle = "AdGuard DNS + Diagnostics off + Wi-Fi/BLE scans off",
            accentHex = 0xFF06B6D4,
            steps = listOf(
                "AdGuard Private DNS" to "settings put global private_dns_mode hostname; settings put global private_dns_specifier dns.adguard-dns.com",
                "Disable Diagnostics" to "settings put global send_action_app_error 0; settings put secure send_action_app_error 0",
                "Disable Scans" to "settings put global wifi_scan_always_enabled 0; settings put global ble_scan_always_enabled 0",
                "Disable Wi-Fi Wakeup" to "settings put global wifi_wakeup_enabled 0",
                "Disable Samsung Customization" to "pm disable-user --user 0 com.samsung.android.rubin.app 2>/dev/null || true"
            )
        ),
        OptimizationProfile(
            id = "overnight_guard",
            title = "Overnight Charge",
            subtitle = "Protect Battery 80% + Fast charge off + Deep Doze",
            accentHex = 0xFFF59E0B,
            steps = listOf(
                "Enable Protect Battery" to "settings put global protect_battery 1",
                "Disable Fast Charging" to "settings put system adaptive_fast_charging 0; settings put system super_fast_charging 0",
                "Disable AOD" to "settings put system aod_mode 0",
                "Force Deep Doze" to "dumpsys deviceidle force-idle"
            )
        )
    )

    val debloatPresets: List<DebloatPresetItem> = listOf(
        // SAFE (no impact on core Galaxy features)
        DebloatPresetItem("com.facebook.system", "Facebook App Installer", "Preinstalled Meta stub installer", DebloatTier.SAFE),
        DebloatPresetItem("com.facebook.services", "Facebook Services", "Background Meta stub service", DebloatTier.SAFE),
        DebloatPresetItem("com.facebook.appmanager", "Facebook App Manager", "Silent Meta background updater", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.app.tips", "Samsung Tips", "Onboarding & promo notifications", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.sree", "Samsung Global Goals", "Ad-supported charity app", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.kidsinstaller", "Samsung Kids Installer", "Stub installer for Kids mode", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.app.spage", "Samsung Free / Daily", "Left-swipe news & media feed", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.arzone", "Samsung AR Zone", "AR camera effects hub", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.aremoji", "Samsung AR Emoji", "AR Emoji stickers & avatar", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.aremojieditor", "AR Emoji Editor", "AR Emoji studio editor", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.livestickers", "Live Stickers / Deco", "Camera live stickers plugin", DebloatTier.SAFE),
        DebloatPresetItem("com.microsoft.skydrive", "OneDrive Stub", "Preinstalled Microsoft cloud stub", DebloatTier.SAFE),
        DebloatPresetItem("com.samsung.android.game.gamehome", "Samsung Gaming Hub", "Game launcher wrapper app", DebloatTier.SAFE),

        // MODERATE (optional Samsung ecosystem / assistant features)
        DebloatPresetItem("com.samsung.android.bixby.agent", "Bixby Voice Agent", "Disable if using Google Assistant / Gemini", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.bixby.wakeup", "Bixby Wakeup", "Always-listening Bixby hotword", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.bixbyvision.framework", "Bixby Vision", "Camera visual search plugin", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.rubin.app", "Customization Service", "Samsung ad/behavior personalization", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.app.reminder", "Samsung Reminder", "Disable if using Google Tasks/Keep", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.tvplus", "Samsung TV Plus", "Free ad-supported TV app", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.themestore", "Galaxy Themes Store", "Theme store promos & background checks", DebloatTier.MODERATE),
        DebloatPresetItem("com.samsung.android.voc", "Samsung Members", "Community & diagnostics app", DebloatTier.MODERATE),

        // AGGRESSIVE (power users only — disables extra telemetry / services)
        DebloatPresetItem("com.samsung.android.game.gos", "Game Optimizing Service", "Samsung GOS throttling service (use cautiously!)", DebloatTier.AGGRESSIVE),
        DebloatPresetItem("com.samsung.android.app.cocktailbarservice", "Edge Panel Service", "Removes Edge Panel completely", DebloatTier.AGGRESSIVE),
        DebloatPresetItem("com.samsung.android.mdx", "Link to Windows", "Phone Link PC bridge service", DebloatTier.AGGRESSIVE),
        DebloatPresetItem("com.google.android.feedback", "Google Feedback", "Crash feedback uploader", DebloatTier.AGGRESSIVE),
        DebloatPresetItem("com.samsung.android.svcagent", "Samsung Diagnostics Agent", "Device telemetry background agent", DebloatTier.AGGRESSIVE)
    )
}
