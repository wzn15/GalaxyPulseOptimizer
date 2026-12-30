package com.galaxypulse.optimizer.service

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import java.util.Locale

/**
 * Lightweight draggable floating mini-HUD overlay showing live display Hz,
 * RAM usage %, battery temperature (°C), and current (mA) over games & apps.
 */
class PerformanceOverlayService : Service() {

    companion object {
        const val CHANNEL_ID = "galaxypulse_hud_channel"
        const val NOTIF_ID = 7042
        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private var windowManager: WindowManager? = null
    private var hudView: View? = null
    private var hudText: TextView? = null
    private val handler = Handler(Looper.getMainLooper())

    private val updater = object : Runnable {
        override fun run() {
            updateMetricsText()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        startAsForeground()
        attachHudView()
        handler.post(updater)
    }

    override fun onDestroy() {
        handler.removeCallbacks(updater)
        hudView?.let { runCatching { windowManager?.removeView(it) } }
        hudView = null
        isRunning = false
        super.onDestroy()
    }

    private fun startAsForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Performance HUD Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(ch)
        }
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GalaxyPulse HUD Active")
            .setContentText("Showing live Hz, RAM, temp & battery current.")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build()
        startForeground(NOTIF_ID, notif)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachHudView() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 32
            y = 140
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 12, 24, 12)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 32f
                setColor(Color.argb(200, 12, 19, 38))
                setStroke(2, Color.argb(130, 56, 189, 248))
            }
        }

        val label = TextView(this).apply {
            setTextColor(Color.parseColor("#E0F2FE"))
            textSize = 11.5f
            text = "GalaxyPulse HUD..."
        }
        hudText = label
        container.addView(label)

        var initX = 0
        var initY = 0
        var touchX = 0f
        var touchY = 0f

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x
                    initY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initX + (event.rawX - touchX).toInt()
                    params.y = initY + (event.rawY - touchY).toInt()
                    runCatching { wm.updateViewLayout(container, params) }
                    true
                }
                else -> false
            }
        }

        hudView = container
        runCatching { wm.addView(container, params) }
    }

    private fun updateMetricsText() {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val ramPct = if (mem.totalMem > 0) ((mem.totalMem - mem.availMem) * 100f / mem.totalMem).toInt() else 0

        val bIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempC = (bIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val rawMa = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentMa = if (kotlin.math.abs(rawMa) > 10_000) rawMa / 1000 else rawMa

        val hz = runCatching {
            @Suppress("DEPRECATION")
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                windowManager?.defaultDisplay
            }
            display?.refreshRate?.toInt() ?: 60
        }.getOrDefault(60)

        hudText?.text = String.format(
            Locale.US,
            "%d Hz  •  RAM %d%%  •  %.1f°C  •  %d mA",
            hz,
            ramPct,
            tempC,
            currentMa
        )
    }
}
