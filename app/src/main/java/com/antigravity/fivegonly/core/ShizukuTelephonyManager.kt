package com.antigravity.fivegonly.core

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuTelephonyManager {

    const val SHIZUKU_PERMISSION_CODE = 4001

    fun isShizukuInstalled(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
    }

    fun hasShizukuPermission(): Boolean {
        return try {
            if (!isShizukuInstalled()) return false
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun requestShizukuPermission() {
        try {
            if (isShizukuInstalled() && !hasShizukuPermission()) {
                Shizuku.requestPermission(SHIZUKU_PERMISSION_CODE)
            }
        } catch (_: Throwable) {
        }
    }

    /**
     * Executes the network mode change using Shizuku (preferred) or Root su fallback.
     * Uses Android 11+ "cmd phone set-allowed-network-types user <subId> <bitmask>"
     */
    suspend fun setAllowedNetworkTypes(subId: Int, bitmask: Long): CommandResult = withContext(Dispatchers.IO) {
        if (hasShizukuPermission()) {
            return@withContext executeViaShizuku(subId, bitmask)
        }

        // Fallback: Try Root su
        return@withContext executeViaRoot(subId, bitmask)
    }

    private fun executeViaShizuku(subId: Int, bitmask: Long): CommandResult {
        return try {
            val cmd = arrayOf("cmd", "phone", "set-allowed-network-types", "user", subId.toString(), bitmask.toString())
            val newProcessMethod = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            newProcessMethod.isAccessible = true
            val process = newProcessMethod.invoke(null, cmd, null, null) as Process
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val exitCode = process.waitFor()

            if (exitCode == 0) {
                CommandResult.Success("Applied network mode via Shizuku (exit code 0)")
            } else {
                CommandResult.Failed("Shizuku command error (code $exitCode): $error $output")
            }
        } catch (e: Throwable) {
            CommandResult.Failed("Shizuku execution failed: ${e.localizedMessage ?: e.message}")
        }
    }

    private fun executeViaRoot(subId: Int, bitmask: Long): CommandResult {
        return try {
            val shellCmd = "cmd phone set-allowed-network-types user $subId $bitmask"
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", shellCmd))
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val exitCode = process.waitFor()

            if (exitCode == 0) {
                CommandResult.Success("Applied network mode via Root su")
            } else {
                CommandResult.Failed("Root execution error: $error $output")
            }
        } catch (e: Throwable) {
            CommandResult.Failed("Root / Shizuku unavailable. Please use the Universal Radio Menu mode.")
        }
    }

    sealed class CommandResult {
        data class Success(val message: String) : CommandResult()
        data class Failed(val error: String) : CommandResult()
    }
}
