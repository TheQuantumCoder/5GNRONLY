package com.antigravity.fivegonly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.antigravity.fivegonly.ui.theme.AlertRose
import com.antigravity.fivegonly.ui.theme.AlertRoseBg
import com.antigravity.fivegonly.ui.theme.WarningAmber
import com.antigravity.fivegonly.ui.theme.WarningAmberBg

@Composable
fun WarningNotice(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Warning 1: 5G SA Carrier Requirement
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WarningAmberBg)
                .border(1.dp, WarningAmber.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.Warning,
                    contentDescription = "Warning",
                    tint = WarningAmber,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "5G Standalone (SA) Required for NR Only",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Forcing 'NR Only' will completely disable 4G/LTE. If your carrier only operates 5G NSA (Non-Standalone, which requires a 4G LTE anchor), your phone will show 'No Service'. If this occurs, switch to 'Lock 5G + 4G (NR/LTE)'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Warning 2: Voice Calls & VoNR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEFF6FF))
                .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Voice Call Notice",
                    tint = Color(0xFF1D4ED8),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Incoming & Outgoing Voice Calls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "When locked to NR Only, phone calls will only ring if your operator supports VoNR (Voice over New Radio) or you are connected to Wi-Fi Calling (VoWiFi).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1E40AF)
                    )
                }
            }
        }
    }
}
