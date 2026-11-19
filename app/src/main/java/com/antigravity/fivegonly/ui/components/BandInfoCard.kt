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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.fivegonly.core.CellularState
import com.antigravity.fivegonly.ui.theme.PrimaryIndigo
import com.antigravity.fivegonly.ui.theme.SurfaceBorder
import com.antigravity.fivegonly.ui.theme.SurfaceCard
import com.antigravity.fivegonly.ui.theme.TextPrimary
import com.antigravity.fivegonly.ui.theme.TextSecondary

@Composable
fun BandInfoCard(
    state: CellularState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "5G Carrier Band & Tower Identifiers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Direct 3GPP channel and cell sector metadata",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // Sub-6 vs mmWave Tag
                val spectrumType = if (state.arfcn > 2000000) "mmWave (High)" else "Sub-6 GHz"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEBF1FF))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = spectrumType,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryIndigo
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 1: Active Band & ARFCN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BandChipCell(
                    icon = Icons.Default.Radio,
                    title = "Carrier Band",
                    value = state.bandName,
                    accentColor = PrimaryIndigo,
                    modifier = Modifier.weight(1.3f)
                )
                BandChipCell(
                    icon = Icons.Default.Numbers,
                    title = "Downlink ARFCN",
                    value = if (state.arfcn > 0) state.arfcn.toString() else "N/A",
                    modifier = Modifier.weight(0.9f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 2: PCI & TAC
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BandChipCell(
                    icon = Icons.Default.CellTower,
                    title = "Physical Cell (PCI)",
                    value = if (state.pci > 0) state.pci.toString() else "N/A",
                    modifier = Modifier.weight(1f)
                )
                BandChipCell(
                    icon = Icons.Default.PinDrop,
                    title = "Tracking Area (TAC)",
                    value = if (state.tac > 0) state.tac.toString() else "N/A",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BandChipCell(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor?.copy(alpha = 0.1f) ?: Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor ?: TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor ?: TextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}
