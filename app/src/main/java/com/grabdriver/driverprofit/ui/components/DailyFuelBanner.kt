package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.FormatUtils

@Composable
fun DailyFuelBanner(
    selectedVehicle: VehicleProfileEntity?,
    fuelPrice: Double,
    hasTrips: Boolean = true,
    onVehicleClick: () -> Unit,
    onFuelPriceClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DriverTheme.colors

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // เลือกรุ่นรถ (12.dp outer - 4.dp padding = 8.dp inner radius)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onVehicleClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (selectedVehicle?.vehicleType == "CAR") {
                        Icons.Outlined.DirectionsCar
                    } else {
                        Icons.Outlined.TwoWheeler
                    },
                    contentDescription = "รุ่นรถ",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = selectedVehicle?.name ?: "เลือกรุ่นรถ",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            VerticalDivider(
                modifier = Modifier.height(20.dp),
                color = colors.hairline
            )

            // ราคาน้ำมันวันนี้
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onFuelPriceClick() }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalGasStation,
                    contentDescription = "ราคาน้ำมัน",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${FormatUtils.formatBaht(fuelPrice)}/L",
                    style = MaterialTheme.typography.bodyMedium.tabular,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
            }

            VerticalDivider(
                modifier = Modifier.height(20.dp),
                color = colors.hairline
            )

            // Export CSV (nested 8dp corner radius matching 12dp card - 4dp padding)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 40.dp, height = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExportClick() }
            ) {
                Icon(
                    imageVector = Icons.Outlined.IosShare,
                    contentDescription = "ส่งออก CSV",
                    tint = if (hasTrips) colors.textSecondary else colors.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
