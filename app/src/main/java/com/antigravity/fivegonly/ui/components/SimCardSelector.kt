package com.antigravity.fivegonly.ui.components

import android.telephony.SubscriptionInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SimCard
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
fun SimCardSelector(
    simList: List<SubscriptionInfo>,
    selectedSubId: Int,
    onSimSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (simList.size <= 1) return

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Select Active SIM Slot",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            simList.forEachIndexed { index, simInfo ->
                val isSelected = simInfo.subscriptionId == selectedSubId
                val containerBg = if (isSelected) Color(0xFFF0F5FF) else SurfaceCard
                val borderColor = if (isSelected) PrimaryIndigo else SurfaceBorder

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSimSelected(simInfo.subscriptionId) },
                    colors = CardDefaults.cardColors(containerColor = containerBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PrimaryIndigo else Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SimCard,
                                    contentDescription = "SIM",
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active",
                                    tint = PrimaryIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = "SLOT ${index + 1}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val displayName = simInfo.displayName?.toString()?.takeIf { it.isNotBlank() }
                            ?: simInfo.carrierName?.toString()?.takeIf { it.isNotBlank() }
                            ?: "SIM ${index + 1}"

                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PrimaryIndigo else TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "Slot ${index + 1} • SubId: ${simInfo.subscriptionId}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
