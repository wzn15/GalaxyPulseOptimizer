package com.galaxypulse.optimizer.data.privilege

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.galaxypulse.optimizer.BuildConfig
import com.galaxypulse.optimizer.IShellService
import com.galaxypulse.optimizer.data.model.AccessLevel
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.CommandResult
import com.galaxypulse.optimizer.data.model.PrivilegeMode
import com.galaxypulse.optimizer.data.model.PrivilegeStatus
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import kotlin.system.measureTimeMillis

/**
 * Unified privilege manager supporting both Shizuku (ADB shell / rootless) and libsu (Root).
 * Automatically updates UI state on Shizuku binder/permission changes and resolves the active backend.
 */
class PrivilegeManager(private val context: Context) {

    companion object {
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        private const val SHIZUKU_PERMISSION_REQUEST_CODE = 10042
        private const val PREFS_NAME = "galaxypulse_prefs"
        private const val KEY_MODE = "privilege_mode"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _status = MutableStateFlow(
        PrivilegeStatus(selectedMode = loadSavedMode())
    )
    val status: StateFlow<PrivilegeStatus> = _status.asStateFlow()

    @Volatile
    private var shizukuService: IShellService? = null
    private var isBinding = false

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(ComponentName(context.packageName, ShellUserService::class.java.name))
            .daemon(false)
            .processNameSuffix("shizuku_shell")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            isBinding = false
            val shell = IShellService.Stub.asInterface(service)
            shizukuService = shell
            val uid = runCatching { shell?.uid ?: -1 }.getOrDefault(-1)
            _status.update { current ->
                current.copy(
                    shizukuServiceBound = shell != null,
                    shizukuUid = uid
                )
            }
            recomputeActiveBackend()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBinding = false
            shizukuService = null
            _status.update { current ->
                current.copy(
                    shizukuServiceBound = false,
                    shizukuUid = -1
                )
            }
            recomputeActiveBackend()
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshShizukuState()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shizukuService = null
        isBinding = false
        _status.update {
            it.copy(
                shizukuRunning = false,
                shizukuPermissionGranted = false,
                shizukuServiceBound = false,
                shizukuUid = -1
            )
        }
        recomputeActiveBackend()
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                val granted = grantResult == PackageManager.PERMISSION_GRANTED
                _status.update { it.copy(shizukuPermissionGranted = granted) }
                if (granted) {
                    bindShizukuService()
                }
                recomputeActiveBackend()
            }
        }

    init {
        try {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionListener)
        } catch (_: Throwable) {
            // Shizuku provider unavailable on this build/environment
        }
    }

    fun release() {
        try {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionListener)
            if (shizukuService != null) {
                Shizuku.unbindUserService(userServiceArgs, userServiceConnection, true)
            }
        } catch (_: Throwable) {
        }
    }

    private fun loadSavedMode(): PrivilegeMode {
        val raw = prefs.getString(KEY_MODE, PrivilegeMode.AUTO.name)
        return PrivilegeMode.entries.firstOrNull { it.name == raw } ?: PrivilegeMode.AUTO
    }

    fun setMode(mode: PrivilegeMode) {
        prefs.edit().putString(KEY_MODE, mode.name).apply()
        _status.update { it.copy(selectedMode = mode) }
        if ((mode == PrivilegeMode.SHIZUKU || mode == PrivilegeMode.AUTO) &&
            _status.value.shizukuRunning &&
            _status.value.shizukuPermissionGranted &&
            !_status.value.shizukuServiceBound
        ) {
            bindShizukuService()
        }
        recomputeActiveBackend()
    }

    suspend fun refreshAll() = withContext(Dispatchers.IO) {
        val installed = isShizukuInstalled()
        _status.update { it.copy(shizukuInstalled = installed) }
        refreshShizukuState()
        checkRootAccess(requestShell = false)
        recomputeActiveBackend()
    }

    fun refreshShizukuState() {
        val installed = isShizukuInstalled()
        val running = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        val granted = if (running) {
            try {
                if (Shizuku.isPreV11()) false
                else Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            } catch (_: Throwable) {
                false
            }
        } else {
            false
        }

        _status.update {
            it.copy(
                shizukuInstalled = installed,
                shizukuRunning = running,
                shizukuPermissionGranted = granted
            )
        }

        if (running && granted && shizukuService == null && !isBinding) {
            bindShizukuService()
        }
        recomputeActiveBackend()
    }

    fun requestShizukuPermission(): String {
        if (!isShizukuInstalled()) {
            return "Shizuku is not installed. Install it from Google Play or GitHub first."
        }
        val running = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        if (!running) {
            return "Shizuku is installed but not running. Start Shizuku via Wireless Debugging or ADB."
        }
        return try {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                bindShizukuService()
                "Shizuku permission already granted. Connecting service..."
            } else if (Shizuku.shouldShowRequestPermissionRationale()) {
                "Open the Shizuku app and allow GalaxyPulse Optimizer under Authorized Applications."
            } else {
                Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
                "Shizuku permission dialog requested."
            }
        } catch (t: Throwable) {
            "Could not request Shizuku permission: ${t.message}"
        }
    }

    private fun bindShizukuService() {
        if (isBinding || shizukuService != null) return
        try {
            isBinding = true
            Shizuku.bindUserService(userServiceArgs, userServiceConnection)
        } catch (_: Throwable) {
            isBinding = false
        }
    }

    suspend fun checkRootAccess(requestShell: Boolean = true): Boolean = withContext(Dispatchers.IO) {
        val suBinaryFound = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/su",
            "/data/adb/magisk/su",
            "/data/adb/ksu/bin/su",
            "/data/adb/ap/bin/su"
        ).any { File(it).exists() }

        val granted = try {
            if (requestShell) {
                Shell.getShell().isRoot
            } else {
                val cached = Shell.getCachedShell()
                when {
                    cached != null -> cached.isRoot
                    suBinaryFound -> runCatching { Shell.getShell().isRoot }.getOrDefault(false)
                    else -> false
                }
            }
        } catch (_: Throwable) {
            false
        }

        _status.update {
            it.copy(
                rootAvailable = suBinaryFound || granted,
                rootGranted = granted
            )
        }
        recomputeActiveBackend()
        granted
    }

    private fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun recomputeActiveBackend() {
        _status.update { s ->
            val shizukuReady = s.shizukuRunning && s.shizukuPermissionGranted
            val rootReady = s.rootGranted
            val active = when (s.selectedMode) {
                PrivilegeMode.AUTO -> when {
                    rootReady -> ActiveBackend.ROOT
                    shizukuReady -> ActiveBackend.SHIZUKU
                    else -> ActiveBackend.NONE
                }
                PrivilegeMode.ROOT -> if (rootReady) ActiveBackend.ROOT else ActiveBackend.NONE
                PrivilegeMode.SHIZUKU -> if (shizukuReady) ActiveBackend.SHIZUKU else ActiveBackend.NONE
                PrivilegeMode.NONE -> ActiveBackend.NONE
            }
            val message = when {
                s.selectedMode == PrivilegeMode.NONE ->
                    "Read-only mode active. Diagnostics work; system tweaks are paused."
                active == ActiveBackend.ROOT ->
                    "Connected via Root (su). All 110+ optimizations including kernel & fstrim are unlocked."
                active == ActiveBackend.SHIZUKU && s.shizukuUid == 0 ->
                    "Connected via Shizuku (Root UID 0). All optimizations unlocked."
                active == ActiveBackend.SHIZUKU && s.shizukuServiceBound ->
                    "Connected via Shizuku (ADB shell UID ${s.shizukuUid}). Most tweaks unlocked; Root-only tweaks require su."
                active == ActiveBackend.SHIZUKU ->
                    "Shizuku authorized. Binding shell service..."
                s.selectedMode == PrivilegeMode.ROOT && !s.rootAvailable ->
                    "No root binary detected. Switch to Shizuku mode to optimize without root."
                s.selectedMode == PrivilegeMode.ROOT ->
                    "Root detected. Tap Grant Root to authorize su access."
                s.selectedMode == PrivilegeMode.SHIZUKU && !s.shizukuInstalled ->
                    "Shizuku app not installed. Install Shizuku or switch to Root."
                s.selectedMode == PrivilegeMode.SHIZUKU && !s.shizukuRunning ->
                    "Shizuku installed but stopped. Start it via Wireless Debugging."
                s.selectedMode == PrivilegeMode.SHIZUKU && !s.shizukuPermissionGranted ->
                    "Shizuku running! Tap Authorize Shizuku to grant access."
                else ->
                    "No privileged backend active. Grant Shizuku or Root to run optimizations."
            }
            s.copy(activeBackend = active, statusMessage = message)
        }
    }

    fun canExecute(accessLevel: AccessLevel): Boolean {
        val s = _status.value
        return when (accessLevel) {
            AccessLevel.INFO -> true
            AccessLevel.BOTH -> s.activeBackend == ActiveBackend.ROOT || s.activeBackend == ActiveBackend.SHIZUKU
            AccessLevel.ROOT_ONLY ->
                s.activeBackend == ActiveBackend.ROOT ||
                    (s.activeBackend == ActiveBackend.SHIZUKU && s.shizukuUid == 0)
        }
    }

    suspend fun execute(
        command: String,
        accessLevel: AccessLevel = AccessLevel.BOTH
    ): CommandResult = withContext(Dispatchers.IO) {
        val s = _status.value

        if (accessLevel == AccessLevel.ROOT_ONLY && !canExecute(accessLevel)) {
            return@withContext CommandResult(
                command = command,
                backend = s.activeBackend,
                exitCode = 126,
                stdout = "",
                stderr = "This action requires Root (su) access. Shizuku running under ADB shell (uid 2000) does not have kernel/sysfs permissions for this command.",
                durationMs = 0
            )
        }

        val backend = when {
            accessLevel == AccessLevel.INFO && s.activeBackend == ActiveBackend.NONE -> ActiveBackend.NONE
            s.activeBackend == ActiveBackend.ROOT -> ActiveBackend.ROOT
            s.activeBackend == ActiveBackend.SHIZUKU -> ActiveBackend.SHIZUKU
            else -> ActiveBackend.NONE
        }

        if (backend == ActiveBackend.NONE && accessLevel != AccessLevel.INFO) {
            return@withContext CommandResult(
                command = command,
                backend = ActiveBackend.NONE,
                exitCode = 127,
                stdout = "",
                stderr = "No privileged backend connected. Please authorize Shizuku or grant Root access first.",
                durationMs = 0
            )
        }

        var result: CommandResult? = null
        val duration = measureTimeMillis {
            result = when (backend) {
                ActiveBackend.ROOT -> execViaRoot(command)
                ActiveBackend.SHIZUKU -> execViaShizuku(command)
                ActiveBackend.NONE -> execViaLocal(command)
            }
        }
        (result ?: CommandResult(command, backend, -1, "", "Execution failed.", duration))
            .copy(durationMs = duration)
    }

    private fun execViaRoot(command: String): CommandResult {
        return try {
            val res = Shell.cmd(command).exec()
            CommandResult(
                command = command,
                backend = ActiveBackend.ROOT,
                exitCode = res.code,
                stdout = res.out.joinToString("\n").take(12000),
                stderr = res.err.joinToString("\n").take(4000),
                durationMs = 0
            )
        } catch (t: Throwable) {
            CommandResult(command, ActiveBackend.ROOT, -1, "", t.message ?: "Root exec error", 0)
        }
    }

    private fun execViaShizuku(command: String): CommandResult {
        var service = shizukuService
        if (service == null) {
            bindShizukuService()
            // Brief wait for fast first-time bind
            repeat(12) {
                if (shizukuService != null) return@repeat
                Thread.sleep(100)
            }
            service = shizukuService
        }
        if (service == null) {
            return CommandResult(
                command = command,
                backend = ActiveBackend.SHIZUKU,
                exitCode = -1,
                stdout = "",
                stderr = "Shizuku shell service is still connecting. Please tap again in a second.",
                durationMs = 0
            )
        }
        return try {
            val arr = service.execCommand(command)
            CommandResult(
                command = command,
                backend = ActiveBackend.SHIZUKU,
                exitCode = arr.getOrNull(0)?.toIntOrNull() ?: -1,
                stdout = arr.getOrNull(1).orEmpty().take(12000),
                stderr = arr.getOrNull(2).orEmpty().take(4000),
                durationMs = 0
            )
        } catch (t: Throwable) {
            shizukuService = null
            _status.update { it.copy(shizukuServiceBound = false) }
            recomputeActiveBackend()
            CommandResult(
                command = command,
                backend = ActiveBackend.SHIZUKU,
                exitCode = -1,
                stdout = "",
                stderr = "Shizuku IPC error: ${t.message}",
                durationMs = 0
            )
        }
    }

    private fun execViaLocal(command: String): CommandResult {
        return try {
            val process = ProcessBuilder("sh", "-c", command).start()
            val out = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val err = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val code = process.waitFor()
            CommandResult(
                command = command,
                backend = ActiveBackend.NONE,
                exitCode = code,
                stdout = out.trim().take(12000),
                stderr = err.trim().take(4000),
                durationMs = 0
            )
        } catch (t: Throwable) {
            CommandResult(command, ActiveBackend.NONE, -1, "", t.message ?: "Local shell error", 0)
        }
    }
}
