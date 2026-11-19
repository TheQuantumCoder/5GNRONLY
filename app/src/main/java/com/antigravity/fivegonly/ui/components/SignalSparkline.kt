package com.antigravity.fivegonly.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.fivegonly.ui.theme.PrimaryIndigo
import com.antigravity.fivegonly.ui.theme.SurfaceBorder
import com.antigravity.fivegonly.ui.theme.SurfaceCard
import com.antigravity.fivegonly.ui.theme.TextMuted
import com.antigravity.fivegonly.ui.theme.TextPrimary
import com.antigravity.fivegonly.ui.theme.TextSecondary

@Composable
fun SignalSparkline(
    history: List<Int>,
    currentRsrp: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PrimaryIndigo.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = "Trend",
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Live Signal Waveform",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "RSRP history over past 30 samples",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Trend badge
                val trend = calculateTrend(history)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = trend,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryIndigo
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas for drawing the waveform
            val points = if (history.size >= 2) history else listOf(currentRsrp, currentRsrp, currentRsrp)
            val minVal = (points.minOrNull() ?: -120).coerceAtMost(-130)
            val maxVal = (points.maxOrNull() ?: -60).coerceAtLeast(-50)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(78.dp)) {
                    if (points.size < 2) return@Canvas

                    val w = size.width
                    val h = size.height
                    val stepX = w / (points.size - 1)
                    val range = (maxVal - minVal).toFloat().coerceAtLeast(1f)

                    val path = Path()
                    val fillPath = Path()

                    points.forEachIndexed { i, valDbm ->
                        val normY = 1f - ((valDbm - minVal).toFloat() / range)
                        val x = i * stepX
                        val y = (normY * (h - 16f)) + 8f

                        if (i == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }

                    fillPath.lineTo(w, h)
                    fillPath.close()

                    // Gradient fill underneath curve
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PrimaryIndigo.copy(alpha = 0.25f),
                                PrimaryIndigo.copy(alpha = 0.02f)
                            )
                        )
                    )

                    // Line curve
                    drawPath(
                        path = path,
                        color = PrimaryIndigo,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Latest point indicator dot
                    val lastX = (points.size - 1) * stepX
                    val lastNormY = 1f - ((points.last() - minVal).toFloat() / range)
                    val lastY = (lastNormY * (h - 16f)) + 8f
                    drawCircle(
                        color = PrimaryIndigo,
                        radius = 4.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Min: $minVal dBm", fontSize = 10.sp, color = TextMuted)
                Text(text = "Latest: $currentRsrp dBm", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                Text(text = "Peak: $maxVal dBm", fontSize = 10.sp, color = TextMuted)
            }
        }
    }
}

private fun calculateTrend(history: List<Int>): String {
    if (history.size < 4) return "Sampling..."
    val lastHalf = history.takeLast(history.size / 2).average()
    val firstHalf = history.take(history.size / 2).average()
    val diff = lastHalf - firstHalf
    return when {
        diff > 3 -> "Improving ↗"
        diff < -3 -> "Degrading ↘"
        else -> "Stable Signal —"
    }
}
