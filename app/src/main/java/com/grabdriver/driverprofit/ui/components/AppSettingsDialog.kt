package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.domain.model.ThemeMode
import com.grabdriver.driverprofit.ui.theme.DriverTheme

@Composable
fun AppSettingsDialog(
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    isIdleCalculationEnabled: Boolean,
    onToggleIdleCalculation: (Boolean) -> Unit,
    onOpenVehicleSettings: () -> Unit,
    onOpenFuelSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = DriverTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "ตั้งค่า",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── โหมดสี (System / Light / Dark) ────────────────────────
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceRaised,
                    border = BorderStroke(1.dp, colors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ธีมหน้าจอ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.surface)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val options = listOf(
                                ThemeMode.SYSTEM to "ตามระบบ",
                                ThemeMode.LIGHT to "สว่าง",
                                ThemeMode.DARK to "มืด"
                            )
                            options.forEach { (mode, label) ->
                                val selected = themeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selected) colors.surfaceRaised else colors.surface,
                                    border = if (selected) BorderStroke(1.dp, colors.hairline) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onSelectThemeMode(mode) }
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colors.textPrimary else colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // ── การตั้งค่าคำนวณ Idling ──────────────────────────────────
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceRaised,
                    border = BorderStroke(1.dp, colors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "คำนวณน้ำมันเดินเบา (Idle)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (isIdleCalculationEnabled) {
                                            "รวมเวลารถติดในรอบวิ่ง"
                                        } else {
                                            "โหมดด่วน คิดเฉพาะระยะทาง"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                            }

                            Switch(
                                checked = isIdleCalculationEnabled,
                                onCheckedChange = onToggleIdleCalculation,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = colors.onProfit,
                                    checkedTrackColor = colors.profit,
                                    uncheckedThumbColor = colors.textMuted,
                                    uncheckedTrackColor = colors.surface,
                                    uncheckedBorderColor = colors.hairline
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.hairline)

                // ── เมนูจัดการรุ่นรถ ──────────────────────────────────────────
                SettingsActionRow(
                    icon = Icons.Outlined.DirectionsCar,
                    label = "รุ่นรถและอัตราสิ้นเปลือง",
                    onClick = {
                        onDismiss()
                        onOpenVehicleSettings()
                    }
                )

                // ── เมนูปรับราคาน้ำมัน ────────────────────────────────────────
                SettingsActionRow(
                    icon = Icons.Outlined.LocalGasStation,
                    label = "ราคาน้ำมันวันนี้",
                    onClick = {
                        onDismiss()
                        onOpenFuelSettings()
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.profit,
                    contentColor = colors.onProfit
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("ปิด", fontWeight = FontWeight.Medium)
            }
        }
    )
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
