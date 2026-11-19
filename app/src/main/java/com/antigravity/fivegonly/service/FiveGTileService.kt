package com.antigravity.fivegonly.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.antigravity.fivegonly.MainActivity
import com.antigravity.fivegonly.core.NetworkTypeConstants
import com.antigravity.fivegonly.core.RadioInfoLauncher
import com.antigravity.fivegonly.core.ShizukuTelephonyManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.N)
class FiveGTileService : TileService() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var isFiveGForced = false

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()

        val tile = qsTile ?: return

        if (ShizukuTelephonyManager.hasShizukuPermission()) {
            scope.launch {
                val targetMode = if (isFiveGForced) {
                    NetworkTypeConstants.NETWORK_TYPE_BITMASK_ALL
                } else {
                    NetworkTypeConstants.NETWORK_TYPE_BITMASK_NR
                }

                ShizukuTelephonyManager.setAllowedNetworkTypes(-1, targetMode)
                isFiveGForced = !isFiveGForced
                updateTileState()
            }
        } else {
            // If Shizuku not active, launch the app directly
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = android.app.PendingIntent.getActivity(
                    this, 0, intent,
                    android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        if (isFiveGForced) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = "5G NR Only"
            tile.subtitle = "Locked to 5G SA"
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = "Force 5G"
            tile.subtitle = "Tap to Lock 5G"
        }
        tile.updateTile()
    }
}
