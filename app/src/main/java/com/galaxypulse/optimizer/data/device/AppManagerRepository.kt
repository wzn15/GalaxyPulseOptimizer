package com.galaxypulse.optimizer.data.device

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.galaxypulse.optimizer.data.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppManagerRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(0)
        }

        packages.mapNotNull { info ->
            val appInfo = info.applicationInfo ?: return@mapNotNull null
            val pkg = info.packageName
            if (pkg == context.packageName) return@mapNotNull null

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val isSamsung = pkg.startsWith("com.samsung.") ||
                pkg.startsWith("com.sec.") ||
                pkg.startsWith("com.osp.") ||
                pkg.startsWith("com.samsung.")
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }
                .getOrDefault(pkg)

            InstalledAppInfo(
                label = label,
                packageName = pkg,
                isSystem = isSystem,
                isSamsung = isSamsung,
                isEnabled = appInfo.enabled,
                versionName = info.versionName ?: "—",
                targetSdk = appInfo.targetSdkVersion
            )
        }.sortedWith(compareBy<InstalledAppInfo> { !it.isSamsung }.thenBy { it.label.lowercase() })
    }
}
