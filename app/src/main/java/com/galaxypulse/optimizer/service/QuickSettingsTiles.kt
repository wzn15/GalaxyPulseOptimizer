package com.galaxypulse.optimizer.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.galaxypulse.optimizer.data.model.AccessLevel
import com.galaxypulse.optimizer.data.privilege.PrivilegeBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

abstract class BasePulseTileService : TileService() {
    protected val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    protected fun toast(msg: String) {
        CoroutineScope(Dispatchers.Main).launch {
            Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
        }
    }
}

class SmartBoostTileService : BasePulseTileService() {
    override fun onClick() {
        super.onClick()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            subtitle = "Boosting..."
            updateTile()
        }
        scope.launch {
            val pm = PrivilegeBridge.get(applicationContext)
            pm.refreshAll()
            val res = pm.execute(
                "am kill-all; pm trim-caches 999999999999; rm -rf /sdcard/DCIM/.thumbnails/* 2>/dev/null; logcat -c",
                AccessLevel.BOTH
            )
            qsTile?.apply {
                state = Tile.STATE_INACTIVE
                subtitle = if (res.isSuccess) "Boosted!" else "Need Shizuku/Root"
                updateTile()
            }
            toast(if (res.isSuccess) "GalaxyPulse: Smart Boost complete!" else "Open GalaxyPulse to authorize Shizuku/Root")
        }
    }
}

class RefreshRateTileService : BasePulseTileService() {
    private val prefs by lazy { getSharedPreferences("galaxypulse_tiles", MODE_PRIVATE) }

    override fun onStartListening() {
        super.onStartListening()
        val locked120 = prefs.getBoolean("hz_120", true)
        qsTile?.apply {
            state = if (locked120) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (locked120) "120 Hz Lock" else "60 Hz Save"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val next120 = !prefs.getBoolean("hz_120", true)
        scope.launch {
            val pm = PrivilegeBridge.get(applicationContext)
            pm.refreshAll()
            val cmd = if (next120) {
                "settings put system min_refresh_rate 120.0; settings put system peak_refresh_rate 120.0; settings put secure refresh_rate_mode 1"
            } else {
                "settings put system min_refresh_rate 60.0; settings put system peak_refresh_rate 60.0; settings put secure refresh_rate_mode 0"
            }
            val res = pm.execute(cmd, AccessLevel.BOTH)
            if (res.isSuccess) {
                prefs.edit().putBoolean("hz_120", next120).apply()
            }
            qsTile?.apply {
                state = if (next120) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                label = if (next120) "120 Hz Lock" else "60 Hz Save"
                subtitle = if (res.isSuccess) (if (next120) "Max Smooth" else "Battery") else "Auth needed"
                updateTile()
            }
            toast(
                if (res.isSuccess) "Refresh rate locked to ${if (next120) "120 Hz" else "60 Hz"}"
                else "Open GalaxyPulse to authorize Shizuku/Root"
            )
        }
    }
}

class DozeTileService : BasePulseTileService() {
    private val prefs by lazy { getSharedPreferences("galaxypulse_tiles", MODE_PRIVATE) }

    override fun onStartListening() {
        super.onStartListening()
        val active = prefs.getBoolean("doze_forced", false)
        qsTile?.apply {
            state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = "Deep Doze"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val enable = !prefs.getBoolean("doze_forced", false)
        scope.launch {
            val pm = PrivilegeBridge.get(applicationContext)
            pm.refreshAll()
            val cmd = if (enable) "dumpsys deviceidle force-idle" else "dumpsys deviceidle unforce"
            val res = pm.execute(cmd, AccessLevel.BOTH)
            if (res.isSuccess) {
                prefs.edit().putBoolean("doze_forced", enable).apply()
            }
            qsTile?.apply {
                state = if (enable) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                subtitle = if (res.isSuccess) (if (enable) "Forced Idle" else "Normal") else "Auth needed"
                updateTile()
            }
            toast(if (res.isSuccess) (if (enable) "Deep Doze active" else "Deep Doze exited") else "Auth needed")
        }
    }
}

class PrivateDnsTileService : BasePulseTileService() {
    private val prefs by lazy { getSharedPreferences("galaxypulse_tiles", MODE_PRIVATE) }

    override fun onStartListening() {
        super.onStartListening()
        val adguard = prefs.getBoolean("dns_adguard", false)
        qsTile?.apply {
            state = if (adguard) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = "AdGuard DNS"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val enable = !prefs.getBoolean("dns_adguard", false)
        scope.launch {
            val pm = PrivilegeBridge.get(applicationContext)
            pm.refreshAll()
            val cmd = if (enable) {
                "settings put global private_dns_mode hostname; settings put global private_dns_specifier dns.adguard-dns.com"
            } else {
                "settings put global private_dns_mode opportunistic; settings delete global private_dns_specifier"
            }
            val res = pm.execute(cmd, AccessLevel.BOTH)
            if (res.isSuccess) {
                prefs.edit().putBoolean("dns_adguard", enable).apply()
            }
            qsTile?.apply {
                state = if (enable) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                subtitle = if (res.isSuccess) (if (enable) "Blocking Ads" else "Auto") else "Auth needed"
                updateTile()
            }
            toast(if (res.isSuccess) (if (enable) "Private DNS: AdGuard" else "Private DNS: Auto") else "Auth needed")
        }
    }
}
