package com.antigravity.fivegonly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.fivegonly.core.CellularState
import com.antigravity.fivegonly.core.NetworkTypeConstants
import com.antigravity.fivegonly.ui.theme.SurfaceBorder
import com.antigravity.fivegonly.ui.theme.SurfaceCard
import com.antigravity.fivegonly.ui.theme.TextPrimary
import com.antigravity.fivegonly.ui.theme.TextSecondary

@Composable
fun SignalMeter(
    state: CellularState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Circular Arc Gauge
        SignalArcGauge(
            rsrp = state.rsrp,
            networkType = state.networkType
        )

        // 2. Secondary Metrics Card (SINR + RSRQ)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SurfaceBorder, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Signal Quality & Noise Parameters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                // NR-SINR
                val sinr = state.sinr
                val (sinrLabel, sinrColorVal) = NetworkTypeConstants.getSinrQuality(sinr)
                val sinrColor = Color(sinrColorVal)
                val sinrProgress = if (sinr in -10..30) {
                    ((sinr - (-10)).toFloat() / 40f).coerceIn(0f, 1f)
                } else 0f

                SignalMetricRow(
                    title = "NR-SINR (Signal-to-Noise Ratio)",
                    value = if (sinr != 0 && sinr != Int.MAX_VALUE) "$sinr dB" else "N/A",
                    quality = sinrLabel,
                    qualityColor = sinrColor,
                    progress = sinrProgress,
                    progressColor = sinrColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                // NR-RSRQ
                val rsrq = state.rsrq
                val rsrqProgress = if (rsrq in -20..-3) {
                    ((rsrq - (-20)).toFloat() / 17f).coerceIn(0f, 1f)
                } else 0f

                SignalMetricRow(
                    title = "NR-RSRQ (Received Quality)",
                    value = if (rsrq != 0 && rsrq != Int.MAX_VALUE) "$rsrq dB" else "N/A",
                    quality = if (rsrq >= -10) "Good" else "Average",
                    qualityColor = if (rsrq >= -10) Color(0xFF059669) else Color(0xFFD97706),
                    progress = rsrqProgress,
                    progressColor = Color(0xFF0284C7)
                )
            }
        }

        // 3. Live 30-Second Sparkline Waveform
        SignalSparkline(
            history = state.signalHistory,
            currentRsrp = state.rsrp
        )
    }
}

@Composable
private fun SignalMetricRow(
    title: String,
    value: String,
    quality: String,
    qualityColor: Color,
    progress: Float,
    progressColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(qualityColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = quality,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = qualityColor
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = progressColor,
            trackColor = Color(0xFFE2E8F0),
            strokeCap = StrokeCap.Round
        )
    }
}
