package com.galaxypulse.optimizer.data.device

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import com.galaxypulse.optimizer.data.model.DeviceMetrics
import java.io.BufferedReader
import java.io.InputStreamReader

class DeviceInfoProvider(private val context: Context) {

    fun snapshot(): DeviceMetrics {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availableRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availableRamMb).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val gbDiv = 1024f * 1024f * 1024f
        val totalStorageGb = (statFs.totalBytes / gbDiv)
        val freeStorageGb = (statFs.availableBytes / gbDiv)
        val usedStorageGb = (totalStorageGb - freeStorageGb).coerceAtLeast(0f)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val statusCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1

        val batteryStatus = when (statusCode) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val batteryHealth = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val manufacturer = Build.MANUFACTURER.orEmpty()
        val isSamsung = manufacturer.equals("samsung", ignoreCase = true) ||
            Build.BRAND.equals("samsung", ignoreCase = true)

        val rawOneUi = readSystemProperty("ro.build.version.oneui")
        val oneUiFormatted = formatOneUiVersion(rawOneUi, isSamsung)

        val soc = listOf(
            readSystemProperty("ro.soc.model"),
            Build.HARDWARE,
            Build.BOARD
        ).firstOrNull { it.isNotBlank() && it != "unknown" } ?: "Unknown"

        return DeviceMetrics(
            manufacturer = manufacturer.replaceFirstChar { it.uppercase() },
            model = Build.MODEL.orEmpty(),
            deviceName = Build.DEVICE.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            oneUiVersion = oneUiFormatted,
            isSamsung = isSamsung,
            socHardware = soc,
            securityPatch = Build.VERSION.SECURITY_PATCH.orEmpty(),
            totalRamMb = totalRamMb,
            availableRamMb = availableRamMb,
            usedRamMb = usedRamMb,
            lowMemory = memInfo.lowMemory,
            totalStorageGb = totalStorageGb,
            usedStorageGb = usedStorageGb,
            freeStorageGb = freeStorageGb,
            batteryPercent = batteryPct,
            batteryTempC = tempTenths / 10f,
            batteryVoltageMv = voltageMv,
            batteryStatus = batteryStatus,
            batteryHealth = batteryHealth,
            uptimeMinutes = SystemClock.elapsedRealtime() / 60_000L
        )
    }

    private fun readSystemProperty(key: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("getprop", key))
            val value = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            process.waitFor()
            value
        } catch (_: Throwable) {
            ""
        }
    }

    private fun formatOneUiVersion(raw: String, isSamsung: Boolean): String {
        if (raw.isBlank()) {
            return if (isSamsung) "Samsung One UI" else "Non-Samsung (${Build.BRAND})"
        }
        val num = raw.toIntOrNull()
        return if (num != null && num >= 10000) {
            val major = num / 10000
            val minor = (num % 10000) / 100
            val patch = num % 100
            if (patch > 0) "One UI $major.$minor.$patch" else "One UI $major.$minor"
        } else {
            "One UI $raw"
        }
    }
}
