package com.grabdriver.driverprofit.ui.tripdetail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.ui.components.AutoSelectTextField
import com.grabdriver.driverprofit.ui.components.DatePickerModal
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.rememberAnimatedDouble
import com.grabdriver.driverprofit.ui.theme.rememberAnimatedInt
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.DateUtils
import com.grabdriver.driverprofit.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    trip: TripRecordEntity,
    tripNumber: Int,
    isIdleCalculationEnabled: Boolean = true,
    onBack: () -> Unit,
    onDeleteTrip: () -> Unit,
    onSaveEdit: (
        fare: Double,
        tip: Double,
        distanceKm: Double,
        dashKmL: Double,
        durationMinutes: Int,
        dateString: String
    ) -> Unit
) {
    val colors = DriverTheme.colors
    val focusManager = LocalFocusManager.current
    val timeFormat = remember { SimpleDateFormat("d MMM yyyy • HH:mm", Locale("th", "TH")) }
    val timeStr = timeFormat.format(Date(trip.timestamp))

    var isEditing by remember { mutableStateOf(false) }

    var editDateString by remember(trip) { mutableStateOf(trip.dateString) }
    var showDatePickerModal by remember { mutableStateOf(false) }
    var fareText by remember(trip) { mutableStateOf(String.format(Locale.US, "%.0f", trip.fare)) }
    var tipText by remember(trip) { mutableStateOf(if (trip.tip > 0) String.format(Locale.US, "%.0f", trip.tip) else "") }
    var distanceText by remember(trip) { mutableStateOf(String.format(Locale.US, "%.1f", trip.distanceKm)) }
    var dashKmLText by remember(trip) { mutableStateOf(String.format(Locale.US, "%.1f", trip.dashKmL)) }
    var durationText by remember(trip) { mutableStateOf(trip.durationMinutes.toString()) }

    val fare = fareText.toDoubleOrNull() ?: trip.fare
    val tip = tipText.toDoubleOrNull() ?: 0.0
    val distance = distanceText.toDoubleOrNull() ?: trip.distanceKm
    val dashKmL = dashKmLText.toDoubleOrNull() ?: trip.dashKmL

    val displayFare = if (isEditing) fare else trip.fare
    val displayTip = if (isEditing) tip else trip.tip
    val displayDistance = if (isEditing) distance else trip.distanceKm
    val displayEffectiveKmL = if (isEditing) {
        val movingFuel = if (dashKmL > 0) distance / dashKmL else 0.0
        val idleFuel = if (isIdleCalculationEnabled) trip.idleFuelEstimate() else 0.0
        val totalFuel = movingFuel + idleFuel
        if (totalFuel > 0) distance / totalFuel else dashKmL
    } else trip.effectiveKmL
    val displayFuelCost = if (isEditing) {
        val movingFuel = if (dashKmL > 0) distance / dashKmL else 0.0
        val idleFuel = if (isIdleCalculationEnabled) trip.idleFuelEstimate() else 0.0
        (movingFuel + idleFuel) * trip.fuelPricePerLiter
    } else trip.fuelCost
    val displayNetProfit = displayFare + displayTip - displayFuelCost
    val totalIncome = displayFare + displayTip

    val incomePerKm = if (displayDistance > 0) totalIncome / displayDistance else 0.0
    val fuelCostPerKm = if (displayDistance > 0) displayFuelCost / displayDistance else 0.0
    val profitRatio = if (displayFuelCost > 0) displayNetProfit / displayFuelCost else 0.0
    val profitPercent = if (displayFuelCost > 0) (displayNetProfit / displayFuelCost) * 100.0 else 0.0

    val animatedNetProfit = rememberAnimatedDouble(displayNetProfit)
    val animatedProfitRatio = rememberAnimatedDouble(profitRatio)
    val animatedProfitPercent = rememberAnimatedDouble(profitPercent)
    val animatedFare = rememberAnimatedDouble(displayFare)
    val animatedTip = rememberAnimatedDouble(displayTip)
    val animatedTotalIncome = rememberAnimatedDouble(totalIncome)
    val animatedDistance = rememberAnimatedDouble(displayDistance)
    val animatedDurationMinutes = rememberAnimatedInt(trip.durationMinutes)
    val animatedIdleMinutes = rememberAnimatedInt(trip.estimatedIdleMinutes)
    val animatedDashKmL = rememberAnimatedDouble(trip.dashKmL)
    val animatedEffectiveKmL = rememberAnimatedDouble(displayEffectiveKmL)
    val animatedFuelPrice = rememberAnimatedDouble(trip.fuelPricePerLiter)
    val animatedFuelUsedLiters = rememberAnimatedDouble(trip.totalFuelUsedLiters)
    val animatedFuelCost = rememberAnimatedDouble(displayFuelCost)
    val animatedIncomePerKm = rememberAnimatedDouble(incomePerKm)
    val animatedFuelCostPerKm = rememberAnimatedDouble(fuelCostPerKm)

    var showDeleteDialog by remember { mutableStateOf(false) }

    fun cancelEdit() {
        editDateString = trip.dateString
        fareText = String.format(Locale.US, "%.0f", trip.fare)
        tipText = if (trip.tip > 0) String.format(Locale.US, "%.0f", trip.tip) else ""
        distanceText = String.format(Locale.US, "%.1f", trip.distanceKm)
        dashKmLText = String.format(Locale.US, "%.1f", trip.dashKmL)
        durationText = trip.durationMinutes.toString()
        isEditing = false
    }

    BackHandler {
        if (isEditing) {
            cancelEdit()
        } else {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            val isDeadhead = trip.fare == 0.0
                            val tripTitle = when {
                                isDeadhead && isEditing -> "แก้ไขรอบตีรถเปล่า"
                                isDeadhead -> "รอบตีรถเปล่า"
                                isEditing -> "แก้ไขรอบวิ่ง #$tripNumber"
                                else -> "รอบวิ่ง #$tripNumber"
                            }
                            Text(
                                text = tripTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = timeStr,
                                style = MaterialTheme.typography.labelSmall.tabular,
                                color = colors.textMuted
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (isEditing) cancelEdit() else onBack()
                        }) {
                            Icon(
                                imageVector = if (isEditing) Icons.Outlined.Close else Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = if (isEditing) "ยกเลิกการแก้ไข" else "กลับ",
                                tint = colors.textPrimary
                            )
                        }
                    },
                    actions = {
                        if (isEditing) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(onClick = { showDeleteDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "ลบรอบนี้",
                                        tint = colors.loss
                                    )
                                }

                                Button(
                                    onClick = {
                                        val d = if (isIdleCalculationEnabled) (durationText.toIntOrNull() ?: trip.durationMinutes) else 0
                                        onSaveEdit(fare, tip, distance, dashKmL, d, editDateString)
                                        isEditing = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.profit,
                                        contentColor = colors.onProfit
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "บันทึก",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        } else {
                            IconButton(onClick = { isEditing = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "แก้ไข",
                                    tint = colors.textPrimary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
                )
                HorizontalDivider(color = colors.hairline)
            }
        },
        containerColor = colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── ส่วนกรอกข้อมูล (โหมดแก้ไข) ─────────────────────────────────
            AnimatedVisibility(
                visible = isEditing,
                enter = expandVertically(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) +
                    fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)),
                exit = shrinkVertically(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)) +
                    fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut))
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = BorderStroke(1.dp, colors.hairline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "แก้ไขข้อมูลรอบวิ่ง",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceRaised,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showDatePickerModal = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = DateUtils.formatThaiDateWithDay(editDateString),
                                        style = MaterialTheme.typography.bodyMedium.tabular,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                }
                                Text(
                                    text = "เปลี่ยนวัน",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.profit
                                )
                            }
                        }

                        if (showDatePickerModal) {
                            DatePickerModal(
                                initialDateString = editDateString,
                                onDateSelected = { newDate -> editDateString = newDate },
                                onDismiss = { showDatePickerModal = false }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AutoSelectTextField(
                                value = fareText,
                                onValueChange = { fareText = it },
                                label = { Text("ค่ารอบ (บาท)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            AutoSelectTextField(
                                value = tipText,
                                onValueChange = { tipText = it },
                                label = { Text("ทิป (บาท)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AutoSelectTextField(
                                value = distanceText,
                                onValueChange = { distanceText = it },
                                label = { Text("ระยะทาง (กม.)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            AutoSelectTextField(
                                value = dashKmLText,
                                onValueChange = { dashKmLText = it },
                                label = { Text("หน้าปัด (km/L)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (isIdleCalculationEnabled) {
                            AutoSelectTextField(
                                value = durationText,
                                onValueChange = { durationText = it },
                                label = { Text("เวลารวมในรอบ (นาที)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // ── การ์ดกำไรสุทธิของรอบ ──────────────────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.hairline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = if (displayNetProfit < 0.0) "ขาดทุนสุทธิรอบนี้" else "กำไรสุทธิรอบนี้",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val profitColor by animateColorAsState(
                        targetValue = if (displayNetProfit < 0.0) colors.loss else colors.profit,
                        animationSpec = tween(durationMillis = AppMotion.MediumMs, easing = AppMotion.EaseOut),
                        label = "TripProfitColor"
                    )
                    Text(
                        text = FormatUtils.formatSignedBaht(animatedNetProfit),
                        style = MaterialTheme.typography.headlineLarge.tabular,
                        color = profitColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceRaised,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "กำไรต่อค่าน้ำมัน",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                                val safeRatio = if (abs(animatedProfitRatio) < 0.05) 0.0 else animatedProfitRatio
                                Text(
                                    text = if (displayFuelCost > 0) {
                                        if (safeRatio >= 0) {
                                            String.format(Locale.US, "%.1f×", safeRatio)
                                        } else {
                                            String.format(Locale.US, "-%.1f×", abs(safeRatio))
                                        }
                                    } else "-",
                                    style = MaterialTheme.typography.headlineMedium.tabular,
                                    color = if (profitRatio >= 0) colors.profit else colors.loss
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceRaised,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ผลตอบแทนเทียบค่าน้ำมัน",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                                val safePercent = if (abs(animatedProfitPercent) < 0.05) 0.0 else animatedProfitPercent
                                val sign = if (safePercent >= 0) "+" else ""
                                Text(
                                    text = if (displayFuelCost > 0) {
                                        "$sign${String.format(Locale.US, "%.1f", safePercent)}%"
                                    } else "-",
                                    style = MaterialTheme.typography.headlineMedium.tabular,
                                    color = if (profitPercent >= 0) colors.profit else colors.loss
                                )
                            }
                        }
                    }
                }
            }

            // ── ตารางรายละเอียดรอบวิ่ง ────────────────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.hairline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "รายละเอียดรอบวิ่ง",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    DetailRow("วันที่", DateUtils.formatThaiDateWithDay(trip.dateString))
                    DetailRow("เวลาที่บันทึก", SimpleDateFormat("HH:mm น.", Locale.getDefault()).format(Date(trip.timestamp)))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow(
                        label = "ค่ารอบ",
                        value = if (displayFare == 0.0 && animatedFare == 0.0) "฿0.00 (ตีรถเปล่า)" else FormatUtils.formatBaht(animatedFare)
                    )
                    if (displayTip > 0) {
                        DetailRow("ทิป", FormatUtils.formatSignedBaht(animatedTip), valueColor = colors.profit)
                    }
                    DetailRow("รายรับรวม", FormatUtils.formatBaht(animatedTotalIncome), emphasized = true)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow("ระยะทาง", "${String.format(Locale.US, "%.2f", animatedDistance)} กม.")
                    if (isIdleCalculationEnabled && trip.durationMinutes > 0) {
                        DetailRow("เวลาในรอบ", "$animatedDurationMinutes นาที")
                    }
                    if (isIdleCalculationEnabled && trip.estimatedIdleMinutes > 0) {
                        DetailRow("จอดนิ่ง/รถติดโดยประมาณ", "~$animatedIdleMinutes นาที", valueColor = colors.idle)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow("อัตราสิ้นเปลืองหน้าปัด", "${String.format(Locale.US, "%.1f", animatedDashKmL)} km/L")
                    DetailRow("อัตราสิ้นเปลืองจริง", "${String.format(Locale.US, "%.1f", animatedEffectiveKmL)} km/L", valueColor = colors.profit)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow("ราคาน้ำมัน", "${FormatUtils.formatBaht(animatedFuelPrice)}/ลิตร")
                    DetailRow("น้ำมันที่ใช้จริง", "${String.format(Locale.US, "%.3f", animatedFuelUsedLiters)} ลิตร")
                    DetailRow("ค่าน้ำมันรวม", FormatUtils.formatBaht(animatedFuelCost), valueColor = colors.cost)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow("รายรับต่อกิโลเมตร", "${FormatUtils.formatBaht(animatedIncomePerKm)}/กม.")
                    DetailRow("ค่าน้ำมันต่อกิโลเมตร", "${FormatUtils.formatBaht(animatedFuelCostPerKm)}/กม.", valueColor = colors.cost)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.hairline)

                    DetailRow(
                        label = if (displayNetProfit >= 0) "กำไรสุทธิ" else "ขาดทุนสุทธิ",
                        value = FormatUtils.formatSignedBaht(animatedNetProfit),
                        valueColor = if (displayNetProfit >= 0) colors.profit else colors.loss,
                        emphasized = true
                    )
                }
            }

            if (showDeleteDialog) {
                val tripLabel = if (trip.fare == 0.0) "รอบตีรถเปล่า" else "รอบวิ่ง #$tripNumber"
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    containerColor = colors.surface,
                    shape = RoundedCornerShape(16.dp),
                    title = {
                        Text(
                            text = "ยืนยันการลบ$tripLabel",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                    },
                    text = {
                        Text(
                            text = "ต้องการลบข้อมูล$tripLabel นี้หรือไม่ ข้อมูลจะไม่สามารถกู้คืนได้",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteDialog = false
                                onDeleteTrip()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.loss,
                                contentColor = colors.onProfit
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ลบ", fontWeight = FontWeight.Medium)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("ยกเลิก", color = colors.textSecondary)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun TripRecordEntity.idleFuelEstimate(): Double {
    return totalFuelUsedLiters - (if (dashKmL > 0) distanceKm / dashKmL else 0.0)
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = Color.Unspecified,
    emphasized: Boolean = false
) {
    val colors = DriverTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabular,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            color = if (valueColor == Color.Unspecified) colors.textPrimary else valueColor
        )
    }
}
