package com.antigravity.fivegonly.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

object RadioInfoLauncher {

    /**
     * Attempts to launch the system hidden RadioInfo engineering activity
     * using a sequenced fallback strategy covering standard AOSP, Samsung,
     * Xiaomi/HyperOS, OnePlus/Oppo/Realme, and generic Android builds.
     */
    fun openRadioInfo(context: Context): LaunchResult {
        val intentList = buildIntentList()

        for ((description, intent) in intentList) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return LaunchResult.Success(description)
            } catch (_: Exception) {
                // Try next variant
            }
        }

        // Fallback: Launch dialer with *#*#4636#*#* pre-filled
        return try {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:*#*#4636#*#*")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
            LaunchResult.DialerFallback("Dialer opened with *#*#4636#*#*")
        } catch (e: Exception) {
            LaunchResult.Failed("Could not open system engineering menu on this device.")
        }
    }

    private fun buildIntentList(): List<Pair<String, Intent>> {
        val list = mutableListOf<Pair<String, Intent>>()

        // 1. Standard AOSP / Pixel / Modern Android RadioInfo
        list.add(
            "Android Settings RadioInfo" to Intent().apply {
                setComponent(ComponentName("com.android.settings", "com.android.settings.RadioInfo"))
            }
        )

        // 2. Telephony Phone Provider RadioInfo
        list.add(
            "Telephony Settings RadioInfo" to Intent().apply {
                setComponent(ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo"))
            }
        )

        // 3. Samsung One UI Hidden Network Settings
        list.add(
            "Samsung Hidden Network Settings" to Intent().apply {
                setComponent(
                    ComponentName(
                        "com.samsung.android.app.telephonyui",
                        "com.samsung.android.app.telephonyui.hiddennetworksetting.MainActivity"
                    )
                )
            }
        )

        // 4. Xiaomi / HyperOS / MIUI Testing Activity
        list.add(
            "Xiaomi Testing Menu" to Intent().apply {
                setComponent(ComponentName("com.android.settings", "com.android.settings.TestingSettings"))
            }
        )

        // 5. OnePlus / Oppo / Realme Phone RadioInfo
        list.add(
            "Oppo/OnePlus RadioInfo" to Intent().apply {
                setComponent(ComponentName("com.android.phone", "com.android.phone.RadioInfo"))
            }
        )

        // 6. Generic Action Intent
        list.add(
            "Action View RadioInfo" to Intent(Intent.ACTION_VIEW).apply {
                setClassName("com.android.settings", "com.android.settings.RadioInfo")
            }
        )

        return list
    }

    sealed class LaunchResult {
        data class Success(val methodUsed: String) : LaunchResult()
        data class DialerFallback(val message: String) : LaunchResult()
        data class Failed(val error: String) : LaunchResult()
    }
}
