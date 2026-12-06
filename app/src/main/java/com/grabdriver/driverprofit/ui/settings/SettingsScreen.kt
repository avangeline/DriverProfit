package com.grabdriver.driverprofit.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.domain.model.ThemeMode
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.FormatUtils

/**
 * Full-screen settings page navigated from the main navigation pane.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedVehicleName: String?,
    fuelPrice: Double,
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    isIdleCalculationEnabled: Boolean,
    onToggleIdleCalculation: (Boolean) -> Unit,
    onOpenVehicleSettings: () -> Unit,
    onOpenFuelSettings: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DriverTheme.colors
    val context = LocalContext.current
    val versionName = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()
    }

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.surface,
                        titleContentColor = colors.textPrimary,
                        navigationIconContentColor = colors.textPrimary
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "กลับ",
                                tint = colors.textPrimary
                            )
                        }
                    },
                    title = {
                        Text(
                            text = "การตั้งค่า",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                )
                HorizontalDivider(color = colors.hairline)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            // Section 1 — รถและค่าน้ำมัน
            SettingsSectionHeader(text = "รถและค่าน้ำมัน", topPadding = 0.dp)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.hairline),
                shadowElevation = 0.dp
            ) {
                Column {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.DirectionsCar,
                        label = "รุ่นรถและอัตราสิ้นเปลือง",
                        valueText = selectedVehicleName,
                        onClick = onOpenVehicleSettings
                    )
                    HorizontalDivider(
                        color = colors.hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    SettingsNavigationRow(
                        icon = Icons.Outlined.LocalGasStation,
                        label = "ราคาน้ำมันวันนี้",
                        valueText = "${FormatUtils.formatBaht(fuelPrice)}/L",
                        onClick = onOpenFuelSettings
                    )
                }
            }

            // Section 2 — การคำนวณ
            SettingsSectionHeader(text = "การคำนวณ", topPadding = 24.dp)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.hairline),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleIdleCalculation(!isIdleCalculationEnabled) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBox(icon = Icons.Outlined.Timer)
                        Spacer(modifier = Modifier.width(12.dp))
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
                                    "คิดเฉพาะระยะทาง"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Switch(
                        checked = isIdleCalculationEnabled,
                        onCheckedChange = onToggleIdleCalculation,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onProfit,
                            checkedTrackColor = colors.profit,
                            uncheckedThumbColor = colors.textMuted,
                            uncheckedTrackColor = colors.surfaceRaised,
                            uncheckedBorderColor = colors.hairline
                        )
                    )
                }
            }

            // Section 3 — หน้าจอ
            SettingsSectionHeader(text = "หน้าจอ", topPadding = 24.dp)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.hairline),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBox(icon = Icons.Outlined.Palette)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "ธีมหน้าจอ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }

                    // Nested radius: 10.dp outer - 4.dp padding = 6.dp inner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.background)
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
                                color = if (selected) colors.surfaceRaised else colors.background,
                                border = if (selected) BorderStroke(1.dp, colors.hairline) else null,
                                shadowElevation = 0.dp,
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

            Spacer(modifier = Modifier.height(24.dp))

            versionName?.let { ver ->
                Text(
                    text = "DriverProfit v$ver",
                    style = MaterialTheme.typography.labelSmall.tabular,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    text: String,
    topPadding: androidx.compose.ui.unit.Dp
) {
    val colors = DriverTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textMuted,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = topPadding, bottom = 8.dp)
    )
}

@Composable
private fun SettingsIconBox(icon: ImageVector) {
    val colors = DriverTheme.colors
    Box(
        modifier = Modifier.width(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    label: String,
    valueText: String?,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBox(icon = icon)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!valueText.isNullOrBlank()) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
