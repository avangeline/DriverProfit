package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TripItemCard(
    trip: TripRecordEntity,
    tripNumber: Int,
    onAddOrEditTip: () -> Unit,
    onViewDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DriverTheme.colors
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeStr = timeFormat.format(Date(trip.timestamp))
    val isDeadhead = trip.fare == 0.0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onViewDetail() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // แถวบน: รอบที่ + เวลา | กำไรสุทธิ + Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDeadhead) colors.cost.copy(alpha = 0.12f) else colors.surfaceRaised,
                        border = BorderStroke(1.dp, colors.hairline)
                    ) {
                        Text(
                            text = if (isDeadhead) "ตีรถเปล่า" else "#$tripNumber",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.tabular,
                            fontWeight = FontWeight.Medium,
                            color = if (isDeadhead) colors.cost else colors.textSecondary
                        )
                    }
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.bodySmall.tabular,
                        color = colors.textMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val profitColor = if (trip.netProfit < 0.0) colors.loss else colors.profit
                    Text(
                        text = FormatUtils.formatSignedBaht(trip.netProfit),
                        style = MaterialTheme.typography.titleMedium.tabular,
                        fontWeight = FontWeight.SemiBold,
                        color = profitColor
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "ดูรายละเอียด",
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // แถวกลาง: ค่ารอบ + ทิป | ระยะทาง + เวลา
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isDeadhead) {
                            "ค่ารอบ ฿0"
                        } else {
                            "ค่ารอบ ${FormatUtils.formatWholeOrDecimalBaht(trip.fare)}"
                        },
                        style = MaterialTheme.typography.bodyMedium.tabular,
                        fontWeight = FontWeight.Medium,
                        color = if (isDeadhead) colors.textMuted else colors.textPrimary
                    )

                    if (!isDeadhead || trip.tip > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.surfaceRaised,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onAddOrEditTip() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (trip.tip == 0.0) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = if (trip.tip > 0.0) {
                                        "ทิป ${FormatUtils.formatWholeOrDecimalBaht(trip.tip)}"
                                    } else {
                                        "ทิป"
                                    },
                                    style = MaterialTheme.typography.labelSmall.tabular,
                                    fontWeight = FontWeight.Medium,
                                    color = if (trip.tip > 0.0) colors.profit else colors.textSecondary
                                )
                            }
                        }
                    }
                }

                val durationLabel = if (trip.durationMinutes > 0) " • ${trip.durationMinutes} นาที" else ""
                Text(
                    text = "${String.format(Locale.US, "%.1f", trip.distanceKm)} กม.$durationLabel",
                    style = MaterialTheme.typography.bodySmall.tabular,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // แถวล่าง: หน้าปัด -> กินจริง | ค่าน้ำมัน
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "หน้าปัด ${String.format(Locale.US, "%.1f", trip.dashKmL)} → จริง ${String.format(Locale.US, "%.1f", trip.effectiveKmL)} km/L",
                    style = MaterialTheme.typography.labelSmall.tabular,
                    color = colors.textMuted
                )

                Text(
                    text = "น้ำมัน ${FormatUtils.formatBaht(trip.fuelCost)}",
                    style = MaterialTheme.typography.labelSmall.tabular,
                    fontWeight = FontWeight.Medium,
                    color = colors.cost
                )
            }

            if (trip.estimatedIdleMinutes > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = colors.idle,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "จอดนิ่ง/รถติด ~${trip.estimatedIdleMinutes} นาที",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = colors.idle
                    )
                }
            }
        }
    }
}
