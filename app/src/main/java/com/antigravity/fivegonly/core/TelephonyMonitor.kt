package com.antigravity.fivegonly.core

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.telephony.CellIdentityNr
import android.telephony.CellInfo
import android.telephony.CellInfoNr
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.SignalStrength
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyCallback
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CellularState(
    val networkType: String = "Detecting...",
    val is5gSa: Boolean = false,
    val is5gNsa: Boolean = false,
    val operatorName: String = "Unknown Carrier",
    val simSlot: Int = 0,
    val subId: Int = SubscriptionManager.DEFAULT_SUBSCRIPTION_ID,
    val rsrp: Int = 0, // dBm
    val rsrq: Int = 0, // dB
    val sinr: Int = 0, // dB
    val arfcn: Int = 0,
    val bandName: String = "N/A",
    val pci: Int = 0,
    val tac: Int = 0,
    val activeSims: List<SubscriptionInfo> = emptyList(),
    val signalHistory: List<Int> = emptyList()
)

class TelephonyMonitor(private val context: Context) {

    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    private val subscriptionManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? SubscriptionManager
        ?: (context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager)

    private val _cellularState = MutableStateFlow(CellularState())
    val cellularState: StateFlow<CellularState> = _cellularState.asStateFlow()

    private var telephonyCallback: Any? = null

    @SuppressLint("MissingPermission")
    fun startListening(selectedSubId: Int? = null) {
        val targetTm = if (selectedSubId != null && selectedSubId != SubscriptionManager.DEFAULT_SUBSCRIPTION_ID) {
            telephonyManager.createForSubscriptionId(selectedSubId)
        } else {
            telephonyManager
        }

        refreshSimList()
        updateBasicInfo(targetTm, selectedSubId ?: SubscriptionManager.getDefaultSubscriptionId())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            registerModernCallback(targetTm)
        } else {
            registerLegacyListener(targetTm)
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshSimList() {
        try {
            val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
            val activeList = sm?.activeSubscriptionInfoList ?: emptyList()
            _cellularState.value = _cellularState.value.copy(activeSims = activeList)
        } catch (_: Exception) {
        }
    }

    private fun updateBasicInfo(tm: TelephonyManager, subId: Int) {
        val operator = tm.networkOperatorName.takeIf { it.isNotBlank() }
            ?: tm.simOperatorName.takeIf { it.isNotBlank() }
            ?: "Cellular Network"

        _cellularState.value = _cellularState.value.copy(
            operatorName = operator,
            subId = subId
        )
    }

    @SuppressLint("MissingPermission")
    private fun registerModernCallback(tm: TelephonyManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        val callback = object : TelephonyCallback(),
            TelephonyCallback.DisplayInfoListener,
            TelephonyCallback.SignalStrengthsListener,
            TelephonyCallback.CellInfoListener {

            override fun onDisplayInfoChanged(telephonyDisplayInfo: TelephonyDisplayInfo) {
                val override = telephonyDisplayInfo.overrideNetworkType
                val networkType = telephonyDisplayInfo.networkType

                val is5gSa = networkType == TelephonyManager.NETWORK_TYPE_NR
                val is5gNsa = override == TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED ||
                        override == TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA

                val typeLabel = when {
                    is5gSa -> "5G Standalone (NR SA)"
                    is5gNsa -> "5G Non-Standalone (NSA)"
                    networkType == TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                    networkType == TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                    else -> "Mobile Data (Legacy)"
                }

                _cellularState.value = _cellularState.value.copy(
                    networkType = typeLabel,
                    is5gSa = is5gSa,
                    is5gNsa = is5gNsa
                )
            }

            override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                parseSignalStrengths(signalStrength)
            }

            override fun onCellInfoChanged(cellInfo: MutableList<CellInfo>) {
                parseCellInfo(cellInfo)
            }
        }

        telephonyCallback = callback
        try {
            tm.registerTelephonyCallback(context.mainExecutor, callback)
        } catch (_: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private fun registerLegacyListener(tm: TelephonyManager) {
        val listener = object : android.telephony.PhoneStateListener() {
            override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                parseSignalStrengths(signalStrength)
            }

            override fun onCellInfoChanged(cellInfo: MutableList<CellInfo>?) {
                parseCellInfo(cellInfo)
            }
        }
        telephonyCallback = listener
        try {
            val events = android.telephony.PhoneStateListener.LISTEN_SIGNAL_STRENGTHS or
                    android.telephony.PhoneStateListener.LISTEN_CELL_INFO
            tm.listen(listener, events)
        } catch (_: Exception) {
        }
    }

    private fun parseSignalStrengths(signalStrength: SignalStrength) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val nrSignals = signalStrength.getCellSignalStrengths(CellSignalStrengthNr::class.java)
            if (nrSignals.isNotEmpty()) {
                val nr = nrSignals.first()
                val rsrp = nr.ssRsrp
                val rsrq = nr.ssRsrq
                val sinr = nr.ssSinr
                val validRsrp = if (rsrp != CellInfo.UNAVAILABLE) rsrp else 0
                val updatedHistory = if (validRsrp != 0) {
                    (_cellularState.value.signalHistory + validRsrp).takeLast(30)
                } else _cellularState.value.signalHistory

                _cellularState.value = _cellularState.value.copy(
                    rsrp = validRsrp,
                    rsrq = if (rsrq != CellInfo.UNAVAILABLE) rsrq else 0,
                    sinr = if (sinr != CellInfo.UNAVAILABLE) sinr else 0,
                    signalHistory = updatedHistory
                )
                return
            }

            // Fallback to LTE if not yet latched to NR
            val lteSignals = signalStrength.getCellSignalStrengths(CellSignalStrengthLte::class.java)
            if (lteSignals.isNotEmpty()) {
                val lte = lteSignals.first()
                val rsrp = lte.rsrp
                val rsrq = lte.rsrq
                val sinr = lte.rssnr
                val validRsrp = if (rsrp != CellInfo.UNAVAILABLE) rsrp else 0
                val updatedHistory = if (validRsrp != 0) {
                    (_cellularState.value.signalHistory + validRsrp).takeLast(30)
                } else _cellularState.value.signalHistory

                _cellularState.value = _cellularState.value.copy(
                    rsrp = validRsrp,
                    rsrq = if (rsrq != CellInfo.UNAVAILABLE) rsrq else 0,
                    sinr = if (sinr != CellInfo.UNAVAILABLE) sinr else 0,
                    signalHistory = updatedHistory
                )
            }
        }
    }

    private fun parseCellInfo(cellInfoList: List<CellInfo>?) {
        if (cellInfoList.isNullOrEmpty()) return

        for (info in cellInfoList) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && info is CellInfoNr) {
                val identity = info.cellIdentity as? CellIdentityNr ?: continue
                val arfcn = identity.nrarfcn
                val pci = identity.pci
                val tac = identity.tac

                val band = NetworkTypeConstants.getBandFromArfcn(arfcn)
                _cellularState.value = _cellularState.value.copy(
                    arfcn = if (arfcn != CellInfo.UNAVAILABLE) arfcn else 0,
                    bandName = band,
                    pci = if (pci != CellInfo.UNAVAILABLE) pci else 0,
                    tac = if (tac != CellInfo.UNAVAILABLE) tac else 0
                )
                break
            }
        }
    }

    fun stopListening() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (telephonyCallback as? TelephonyCallback)?.let {
                try {
                    telephonyManager.unregisterTelephonyCallback(it)
                } catch (_: Exception) {
                }
            }
        } else {
            @Suppress("DEPRECATION")
            (telephonyCallback as? android.telephony.PhoneStateListener)?.let {
                try {
                    telephonyManager.listen(it, android.telephony.PhoneStateListener.LISTEN_NONE)
                } catch (_: Exception) {
                }
            }
        }
    }
}
