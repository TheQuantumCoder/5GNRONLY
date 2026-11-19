package com.antigravity.fivegonly.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.fivegonly.core.NetworkTypeConstants
import com.antigravity.fivegonly.core.RadioInfoLauncher
import com.antigravity.fivegonly.core.ShizukuTelephonyManager
import com.antigravity.fivegonly.core.TelephonyMonitor
import com.antigravity.fivegonly.ui.components.BandInfoCard
import com.antigravity.fivegonly.ui.components.InstructionBottomSheet
import com.antigravity.fivegonly.ui.components.ModeSwitchCard
import com.antigravity.fivegonly.ui.components.SignalMeter
import com.antigravity.fivegonly.ui.components.SimCardSelector
import com.antigravity.fivegonly.ui.components.StatusCard
import com.antigravity.fivegonly.ui.components.WarningNotice
import com.antigravity.fivegonly.ui.theme.PrimaryIndigo
import com.antigravity.fivegonly.ui.theme.SurfaceCanvas
import com.antigravity.fivegonly.ui.theme.SurfaceCard
import com.antigravity.fivegonly.ui.theme.TextPrimary
import com.antigravity.fivegonly.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    telephonyMonitor: TelephonyMonitor,
    isShizukuOrRootReady: Boolean,
    onSimChanged: (Int) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val cellularState by telephonyMonitor.cellularState.collectAsState()

    var showInstructionSheet by remember { mutableStateOf(false) }

    fun executeSwitch(bitmask: Long, modeName: String) {
        scope.launch {
            if (isShizukuOrRootReady) {
                snackbarHostState.showSnackbar("Applying $modeName via Shizuku...")
                when (val result = ShizukuTelephonyManager.setAllowedNetworkTypes(cellularState.subId, bitmask)) {
                    is ShizukuTelephonyManager.CommandResult.Success -> {
                        snackbarHostState.showSnackbar("✓ $modeName locked successfully!")
                    }
                    is ShizukuTelephonyManager.CommandResult.Failed -> {
                        snackbarHostState.showSnackbar("Shizuku error: ${result.error}")
                        showInstructionSheet = true
                    }
                }
            } else {
                showInstructionSheet = true
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SurfaceCanvas,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryIndigo),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "5G",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "5G NR Only",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Pure 5G Standalone Force Tool",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        telephonyMonitor.refreshSimList()
                        telephonyMonitor.startListening(cellularState.subId)
                        Toast.makeText(context, "Refreshed signal & SIM data", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = PrimaryIndigo
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Dual SIM Visual Card Selector (if multiple SIMs present)
            SimCardSelector(
                simList = cellularState.activeSims,
                selectedSubId = cellularState.subId,
                onSimSelected = { subId ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSimChanged(subId)
                }
            )

            // 2. Current Network Status Card (with pulsing radar when locked)
            StatusCard(state = cellularState)

            // 3. 5G Mode Control Selector with active state highlights & haptic feedback
            ModeSwitchCard(
                isShizukuOrRootReady = isShizukuOrRootReady,
                is5gSaLocked = cellularState.is5gSa,
                is5gNsaActive = cellularState.is5gNsa,
                onForceNrOnly = {
                    executeSwitch(NetworkTypeConstants.NETWORK_TYPE_BITMASK_NR, "5G (NR Only)")
                },
                onLockNrLte = {
                    executeSwitch(NetworkTypeConstants.NETWORK_TYPE_BITMASK_NR_LTE, "5G + 4G (NR/LTE)")
                },
                onRestoreAuto = {
                    executeSwitch(NetworkTypeConstants.NETWORK_TYPE_BITMASK_ALL, "Default Auto Mode")
                },
                onOpenRadioInfo = {
                    showInstructionSheet = true
                }
            )

            // 4. Hero Circular Arc Gauge + Detailed Quality + Live Waveform Sparkline
            SignalMeter(state = cellularState)

            // 5. Visual 3GPP Band Tags & Tower Identifiers
            BandInfoCard(state = cellularState)

            // 6. Network Warnings & Disclaimers
            WarningNotice()

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Universal RadioInfo Step-by-Step Modal Bottom Sheet
        if (showInstructionSheet) {
            InstructionBottomSheet(
                onDismiss = { showInstructionSheet = false },
                onProceed = {
                    showInstructionSheet = false
                    when (val launchResult = RadioInfoLauncher.openRadioInfo(context)) {
                        is RadioInfoLauncher.LaunchResult.Success -> {
                            Toast.makeText(context, "Engineering menu opened (${launchResult.methodUsed})", Toast.LENGTH_SHORT).show()
                        }
                        is RadioInfoLauncher.LaunchResult.DialerFallback -> {
                            Toast.makeText(context, launchResult.message, Toast.LENGTH_LONG).show()
                        }
                        is RadioInfoLauncher.LaunchResult.Failed -> {
                            Toast.makeText(context, launchResult.error, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }
    }
}
