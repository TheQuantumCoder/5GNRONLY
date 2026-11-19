package com.antigravity.fivegonly

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.antigravity.fivegonly.core.ShizukuTelephonyManager
import com.antigravity.fivegonly.core.TelephonyMonitor
import com.antigravity.fivegonly.ui.screens.HomeScreen
import com.antigravity.fivegonly.ui.theme.FiveGOnlyTheme
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private lateinit var telephonyMonitor: TelephonyMonitor
    private var isShizukuReady by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val phoneStateGranted = permissions[Manifest.permission.READ_PHONE_STATE] == true
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (phoneStateGranted || locationGranted) {
            telephonyMonitor.startListening()
        }
    }

    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == ShizukuTelephonyManager.SHIZUKU_PERMISSION_CODE) {
            isShizukuReady = grantResult == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        telephonyMonitor = TelephonyMonitor(this)

        checkAndRequestPermissions()
        setupShizuku()

        setContent {
            FiveGOnlyTheme {
                HomeScreen(
                    telephonyMonitor = telephonyMonitor,
                    isShizukuOrRootReady = isShizukuReady,
                    onSimChanged = { subId ->
                        telephonyMonitor.startListening(subId)
                    }
                )
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val neededPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (neededPermissions.isEmpty()) {
            telephonyMonitor.startListening()
        } else {
            permissionLauncher.launch(neededPermissions.toTypedArray())
        }
    }

    private fun setupShizuku() {
        try {
            if (ShizukuTelephonyManager.isShizukuInstalled()) {
                if (ShizukuTelephonyManager.hasShizukuPermission()) {
                    isShizukuReady = true
                } else {
                    Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
                    ShizukuTelephonyManager.requestShizukuPermission()
                }
            }
        } catch (_: Throwable) {
        }
    }

    override fun onResume() {
        super.onResume()
        telephonyMonitor.startListening()
        if (ShizukuTelephonyManager.hasShizukuPermission()) {
            isShizukuReady = true
        }
    }

    override fun onPause() {
        super.onPause()
        telephonyMonitor.stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        } catch (_: Throwable) {
        }
    }
}
