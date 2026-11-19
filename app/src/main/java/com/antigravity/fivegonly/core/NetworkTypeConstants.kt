package com.antigravity.fivegonly.core

object NetworkTypeConstants {
    // Android TelephonyManager network type bitmasks (API 30+)
    const val NETWORK_TYPE_BITMASK_UNKNOWN: Long = 0L
    const val NETWORK_TYPE_BITMASK_GSM: Long = 1L shl 15
    const val NETWORK_TYPE_BITMASK_WCDMA: Long = (1L shl 2) or (1L shl 8) or (1L shl 9) or (1L shl 10) or (1L shl 14)
    const val NETWORK_TYPE_BITMASK_LTE: Long = 1L shl 13 // 8192
    const val NETWORK_TYPE_BITMASK_NR: Long = 1L shl 19  // 524288 -> 5G NR Only
    const val NETWORK_TYPE_BITMASK_NR_LTE: Long = NETWORK_TYPE_BITMASK_NR or NETWORK_TYPE_BITMASK_LTE // 532480 -> 5G + 4G
    const val NETWORK_TYPE_BITMASK_ALL: Long = 0xFFFFFFFFL // Default Auto

    // TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER constant
    const val ALLOWED_NETWORK_TYPES_REASON_USER: Int = 0

    // Legacy RadioAccessFamily / RadioInfo Preferred Network Type index
    const val RAF_NR_ONLY: Int = 33       // "NR only"
    const val RAF_NR_LTE: Int = 32        // "NR/LTE"
    const val RAF_NR_LTE_WCDMA_GSM: Int = 30 // "NR/LTE/TDSCDMA/GSM/WCDMA"

    /**
     * Resolves the 3GPP NR frequency band designation (e.g. n78, n28, n41) from ARFCN
     */
    fun getBandFromArfcn(arfcn: Int): String {
        return when (arfcn) {
            in 620000..653333 -> "n78 (3.5 GHz C-Band)"
            in 151600..160600 -> "n28 (700 MHz Low-Band)"
            in 499200..537999 -> "n41 (2.5 GHz Mid-Band)"
            in 422000..434000 -> "n1 (2.1 GHz)"
            in 361000..376000 -> "n3 (1.8 GHz)"
            in 630000..680000 -> "n77 (3.7 GHz C-Band)"
            in 50000..60000   -> "n8 (900 MHz)"
            in 158200..164200 -> "n20 (800 MHz)"
            in 386000..398000 -> "n7 (2.6 GHz)"
            in 2050000..2084999 -> "n258 (26 GHz mmWave)"
            in 2228830..2278830 -> "n260 (39 GHz mmWave)"
            in 2254165..2304165 -> "n261 (28 GHz mmWave)"
            0, Int.MAX_VALUE -> "Unknown / Idle"
            else -> "NR Band (ARFCN: $arfcn)"
        }
    }

    /**
     * Categorizes NR-RSRP (Reference Signal Received Power in dBm)
     */
    fun getRsrpQuality(rsrp: Int): Pair<String, Long> {
        return when {
            rsrp == 0 || rsrp == Int.MAX_VALUE -> "No Signal" to 0xFF94A3B8
            rsrp >= -85 -> "Excellent" to 0xFF059669
            rsrp >= -95 -> "Good" to 0xFF0284C7
            rsrp >= -105 -> "Fair" to 0xFFD97706
            else -> "Weak / Fringe" to 0xFFDC2626
        }
    }

    /**
     * Categorizes NR-SINR (Signal-to-Interference-plus-Noise Ratio in dB)
     */
    fun getSinrQuality(sinr: Int): Pair<String, Long> {
        return when {
            sinr == 0 || sinr == Int.MAX_VALUE -> "N/A" to 0xFF94A3B8
            sinr >= 15 -> "Excellent" to 0xFF059669
            sinr >= 8 -> "Good" to 0xFF0284C7
            sinr >= 2 -> "Fair" to 0xFFD97706
            else -> "Poor / High Noise" to 0xFFDC2626
        }
    }
}
