package com.galaxypulse.optimizer.data.privilege

import android.os.Process
import com.galaxypulse.optimizer.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

/**
 * Bound inside the Shizuku privileged process (uid 2000 for ADB shell, uid 0 for Root).
 * Executes shell commands with full stdout/stderr capture and deadlock-free stream draining.
 */
class ShellUserService : IShellService.Stub() {

    override fun execCommand(command: String): Array<String> {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(false)
                .start()

            val stdoutBuffer = StringBuilder()
            val stderrBuffer = StringBuilder()

            val outThread = Thread {
                BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                    var line: String?
                    var count = 0
                    while (reader.readLine().also { line = it } != null) {
                        if (count < 500) {
                            stdoutBuffer.appendLine(line)
                        }
                        count++
                    }
                    if (count >= 500) {
                        stdoutBuffer.appendLine("... (output truncated at 500 lines)")
                    }
                }
            }

            val errThread = Thread {
                BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                    var line: String?
                    var count = 0
                    while (reader.readLine().also { line = it } != null) {
                        if (count < 200) {
                            stderrBuffer.appendLine(line)
                        }
                        count++
                    }
                }
            }

            outThread.start()
            errThread.start()
            val exitCode = process.waitFor()
            outThread.join(5000)
            errThread.join(5000)

            arrayOf(
                exitCode.toString(),
                stdoutBuffer.toString().trim(),
                stderrBuffer.toString().trim()
            )
        } catch (t: Throwable) {
            arrayOf(
                "-1",
                "",
                t.message ?: t.javaClass.simpleName
            )
        }
    }

    override fun getUid(): Int = Process.myUid()

    override fun destroy() {
        exitProcess(0)
    }
}
