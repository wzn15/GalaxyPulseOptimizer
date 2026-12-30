package com.galaxypulse.optimizer

import android.app.Application
import com.topjohnwu.superuser.Shell

class GalaxyPulseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Configure libsu defaults before any root shell call
        Shell.enableVerboseLogging = BuildConfig.DEBUG
        Shell.setDefaultBuilder(
            Shell.Builder.create()
                .setTimeout(15)
        )
    }
}
