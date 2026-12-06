package com.grabdriver.driverprofit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.domain.model.DailySummary
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.rememberAnimatedDouble
import com.grabdriver.driverprofit.ui.theme.rememberAnimatedInt
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.DateUtils
import com.grabdriver.driverprofit.util.FormatUtils
import java.util.Locale

@Composable
fun SummaryCard(
    summary: DailySummary,
    modifier: Modifier = Modifier
) {
    val colors = DriverTheme.colors
    val isToday = DateUtils.isToday(summary.dateString)
    val titleText = if (isToday) {
        "กำไรสุทธิวันนี้"
    } else {
        "กำไรสุทธิ • ${DateUtils.formatThaiDateShort(summary.dateString)}"
    }

    val targetProfitColor = when {
        summary.totalNetProfit > 0.0 -> colors.profit
        summary.totalNetProfit < 0.0 -> colors.loss
        else -> colors.textPrimary
    }
    val profitColor by animateColorAsState(
        targetValue = targetProfitColor,
        animationSpec = tween(durationMillis = AppMotion.MediumMs, easing = AppMotion.EaseOut),
        label = "SummaryProfitColor"
    )

    val animatedNetProfit = rememberAnimatedDouble(summary.totalNetProfit)
    val animatedIncome = rememberAnimatedDouble(summary.totalIncome)
    val animatedFuelCost = rememberAnimatedDouble(summary.totalFuelCost)
    val animatedTripsCount = rememberAnimatedInt(summary.totalTripsCount)
    val animatedDistanceKm = rememberAnimatedDouble(summary.totalDistanceKm)
    val animatedAverageKmL = rememberAnimatedDouble(summary.averageEffectiveKmL.coerceAtLeast(0.0))

    // สัดส่วนรายได้ต่อค่าน้ำมันสำหรับแถบแสดงผล (Visual Moment)
    val totalOutflowAndProfit = (summary.totalIncome.coerceAtLeast(0.0) + summary.totalFuelCost.coerceAtLeast(0.0))
    val targetProfitRatio = when {
        summary.totalIncome <= 0.0 && summary.totalFuelCost <= 0.0 -> 0f
        summary.totalNetProfit <= 0.0 -> 0f
        totalOutflowAndProfit > 0.0 -> (summary.totalNetProfit / summary.totalIncome).toFloat().coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedProfitRatio = rememberAnimatedDouble(targetProfitRatio.toDouble()).toFloat()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = "$animatedTripsCount รอบ",
                    style = MaterialTheme.typography.labelMedium.tabular,
                    color = colors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = FormatUtils.formatSignedBaht(animatedNetProfit),
                style = MaterialTheme.typography.headlineLarge.tabular,
                color = profitColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            // แถบสัดส่วนกำไรสุทธิเทียบค่าน้ำมัน
            val hasActivity = summary.totalIncome > 0.0 || summary.totalFuelCost > 0.0
            val trackColor = colors.surfaceRaised
            val barProfitColor = colors.profit
            val barCostColor = if (summary.totalNetProfit < 0.0) colors.loss else colors.cost

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                if (hasActivity) {
                    val gapPx = 2.dp.toPx()
                    if (animatedProfitRatio > 0f && animatedProfitRatio < 1f) {
                        val profitWidth = (size.width * animatedProfitRatio - gapPx / 2f).coerceAtLeast(0f)
                        val costStart = profitWidth + gapPx
                        val costWidth = (size.width - costStart).coerceAtLeast(0f)
                        drawRect(
                            color = barProfitColor,
                            topLeft = Offset.Zero,
                            size = Size(profitWidth, size.height)
                        )
                        drawRect(
                            color = barCostColor,
                            topLeft = Offset(costStart, 0f),
                            size = Size(costWidth, size.height)
                        )
                    } else if (animatedProfitRatio >= 1f) {
                        drawRect(
                            color = barProfitColor,
                            topLeft = Offset.Zero,
                            size = size
                        )
                    } else {
                        drawRect(
                            color = barCostColor,
                            topLeft = Offset.Zero,
                            size = size
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // แถวเปรียบเทียบรายรับรวม vs ค่าน้ำมัน
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LedgerLegendItem(
                    dotColor = colors.profit,
                    label = "รายรับรวม",
                    value = FormatUtils.formatBaht(animatedIncome),
                    valueColor = colors.textPrimary
                )
                LedgerLegendItem(
                    dotColor = barCostColor,
                    label = "ค่าน้ำมันรวม",
                    value = FormatUtils.formatBaht(animatedFuelCost),
                    valueColor = barCostColor,
                    alignEnd = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.hairline)
            Spacer(modifier = Modifier.height(16.dp))

            // แถวสรุปข้อมูลหน้าปัด: จำนวนรอบ | ระยะทาง | สิ้นเปลืองเฉลี่ยจริง
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricColumn(
                    label = "รอบที่ได้ค่ารอบ",
                    value = "$animatedTripsCount รอบ",
                    valueColor = colors.textPrimary,
                    alignment = Alignment.Start
                )
                MetricColumn(
                    label = "ระยะทางรวม",
                    value = "${String.format(Locale.US, "%.1f", animatedDistanceKm)} กม.",
                    valueColor = colors.textPrimary,
                    alignment = Alignment.CenterHorizontally
                )
                MetricColumn(
                    label = "สิ้นเปลืองจริง",
                    value = if (summary.averageEffectiveKmL > 0.0) {
                        "${String.format(Locale.US, "%.1f", animatedAverageKmL)} km/L"
                    } else "-",
                    valueColor = if (summary.averageEffectiveKmL > 0.0) colors.profit else colors.textMuted,
                    alignment = Alignment.End
                )
            }
        }
    }
}

@Composable
private fun LedgerLegendItem(
    dotColor: Color,
    label: String,
    value: String,
    valueColor: Color,
    alignEnd: Boolean = false
) {
    val colors = DriverTheme.colors
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp.let { 4.dp }) // 4dp scale
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    alignment: Alignment.Horizontal
) {
    val colors = DriverTheme.colors
    Column(horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}
