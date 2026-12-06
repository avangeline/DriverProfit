package com.grabdriver.driverprofit.ui.components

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.domain.model.TripCalculationResult
import com.grabdriver.driverprofit.domain.usecase.CalculateTripUseCase
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.DateUtils
import com.grabdriver.driverprofit.util.FormatUtils
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEntryBottomSheet(
    defaultDashKmL: Double,
    fuelPricePerLiter: Double,
    vehicleType: String,
    idleLiterPerHour: Double,
    isIdleCalculationEnabled: Boolean = true,
    initialDateString: String = DateUtils.getTodayDateString(),
    onDismiss: () -> Unit,
    onSaveTrip: (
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
    val keyboardController = LocalSoftwareKeyboardController.current
    val fareFocusRequester = remember { FocusRequester() }
    val distanceFocusRequester = remember { FocusRequester() }
    val dashKmLFocusRequester = remember { FocusRequester() }
    val durationFocusRequester = remember { FocusRequester() }
    val grabCollectFocusRequester = remember { FocusRequester() }
    val cashReceivedFocusRequester = remember { FocusRequester() }
    val calculateUseCase = remember { CalculateTripUseCase() }

    var selectedDateString by remember { mutableStateOf(initialDateString) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    var fareText by remember { mutableStateOf("") }
    var distanceText by remember { mutableStateOf("") }
    val initialDashKmL = remember(defaultDashKmL) {
        if (defaultDashKmL > 0) String.format(Locale.US, "%.1f", defaultDashKmL) else "50.0"
    }
    var lastValidDashKmL by remember { mutableStateOf(initialDashKmL) }
    var dashKmLText by remember { mutableStateOf(initialDashKmL) }
    var durationText by remember { mutableStateOf("") }
    var tipText by remember { mutableStateOf("") }
    var showCashTipCalculator by remember { mutableStateOf(false) }
    var grabCollectText by remember { mutableStateOf("") }
    var cashReceivedText by remember { mutableStateOf("") }

    val fare = fareText.toDoubleOrNull() ?: 0.0
    val distance = distanceText.toDoubleOrNull() ?: 0.0
    val dashKmL = dashKmLText.toDoubleOrNull() ?: defaultDashKmL
    val duration = durationText.toIntOrNull() ?: 0
    val tip = tipText.toDoubleOrNull() ?: 0.0

    val liveCalc: TripCalculationResult = remember(
        fare, tip, distance, dashKmL, duration, fuelPricePerLiter, isIdleCalculationEnabled
    ) {
        calculateUseCase(
            fare = fare,
            tip = tip,
            distanceKm = distance,
            dashKmL = dashKmL,
            durationMinutes = if (isIdleCalculationEnabled) duration else 0,
            fuelPricePerLiter = fuelPricePerLiter,
            vehicleType = vehicleType,
            idleLiterPerHour = idleLiterPerHour,
            isIdleCalculationEnabled = isIdleCalculationEnabled
        )
    }

    val fareEntered = fareText.toDoubleOrNull()
    val isFareValid = fareText.isNotBlank() && fareEntered != null && fareEntered >= 0.0
    val isDistanceValid = distance > 0.0
    val isInputValid = isFareValid && isDistanceValid

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "บันทึกรอบวิ่ง",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "น้ำมัน ${FormatUtils.formatBaht(fuelPricePerLiter)}/L",
                    style = MaterialTheme.typography.bodySmall.tabular,
                    color = colors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // แถบเลือกวันที่ของรอบวิ่ง
            val dateIsToday = DateUtils.isToday(selectedDateString)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceRaised,
                border = BorderStroke(1.dp, if (dateIsToday) colors.hairline else colors.profit),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showDatePickerDialog = true }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "วันที่",
                            tint = if (dateIsToday) colors.textSecondary else colors.profit,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = if (dateIsToday) {
                                    "วันนี้ (${DateUtils.formatThaiDateShort(selectedDateString)})"
                                } else {
                                    DateUtils.formatThaiDateWithDay(selectedDateString)
                                },
                                style = MaterialTheme.typography.bodyMedium.tabular,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            if (!dateIsToday) {
                                Text(
                                    text = "บันทึกย้อนหลัง",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.profit
                                )
                            }
                        }
                    }

                    Text(
                        text = "เปลี่ยนวัน",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.profit
                    )
                }
            }

            if (showDatePickerDialog) {
                DatePickerModal(
                    initialDateString = selectedDateString,
                    onDateSelected = { newDate -> selectedDateString = newDate },
                    onDismiss = { showDatePickerDialog = false }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // แถวที่ 1: ค่ารอบ & ระยะทาง
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AutoSelectTextField(
                        value = fareText,
                        onValueChange = { fareText = it },
                        label = { Text("ค่ารอบ (บาท)") },
                        placeholder = { Text("เช่น 120") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { distanceFocusRequester.requestFocus() }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(fareFocusRequester)
                            .focusProperties { next = distanceFocusRequester }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val isDeadheadSelected = fareText == "0"
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDeadheadSelected) colors.cost.copy(alpha = 0.12f) else colors.surfaceRaised,
                        border = BorderStroke(
                            1.dp,
                            if (isDeadheadSelected) colors.cost else colors.hairline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                fareText = if (isDeadheadSelected) "" else "0"
                                if (fareText == "0") {
                                    tipText = ""
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isDeadheadSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = colors.cost,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "ตีรถเปล่า (฿0)",
                                style = MaterialTheme.typography.labelSmall.tabular,
                                fontWeight = FontWeight.Medium,
                                color = if (isDeadheadSelected) colors.cost else colors.textSecondary
                            )
                        }
                    }
                }

                AutoSelectTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("ระยะทาง (กม.)") },
                    placeholder = { Text("เช่น 6.5") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { dashKmLFocusRequester.requestFocus() }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(distanceFocusRequester)
                        .focusProperties { next = dashKmLFocusRequester }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // แถวที่ 2: หน้าปัดรถ (km/L) & เวลาที่ใช้ในรอบ (นาที)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AutoSelectTextField(
                    value = dashKmLText,
                    onValueChange = { newVal ->
                        dashKmLText = newVal
                        val num = newVal.toDoubleOrNull()
                        if (num != null && num > 0.0) {
                            lastValidDashKmL = newVal
                        }
                    },
                    label = { Text("หน้าปัด (km/L)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            StepMiniButton(label = "−") {
                                val curr = dashKmLText.toDoubleOrNull() ?: lastValidDashKmL.toDoubleOrNull() ?: 50.0
                                val next = String.format(Locale.US, "%.1f", kotlin.math.max(1.0, curr - 0.1))
                                dashKmLText = next
                                lastValidDashKmL = next
                            }
                            StepMiniButton(label = "+") {
                                val curr = dashKmLText.toDoubleOrNull() ?: lastValidDashKmL.toDoubleOrNull() ?: 50.0
                                val next = String.format(Locale.US, "%.1f", curr + 0.1)
                                dashKmLText = next
                                lastValidDashKmL = next
                            }
                        }
                    },
                    onBlur = {
                        val num = dashKmLText.toDoubleOrNull()
                        if (dashKmLText.isBlank() || num == null || num <= 0.0) {
                            dashKmLText = lastValidDashKmL
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = if (isIdleCalculationEnabled) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            if (isIdleCalculationEnabled) {
                                durationFocusRequester.requestFocus()
                            } else {
                                focusManager.clearFocus()
                            }
                        },
                        onDone = { focusManager.clearFocus() }
                    ),
                    singleLine = true,
                    modifier = (if (isIdleCalculationEnabled) Modifier.weight(1f) else Modifier.fillMaxWidth())
                        .focusRequester(dashKmLFocusRequester)
                        .focusProperties {
                            if (isIdleCalculationEnabled) {
                                next = durationFocusRequester
                            }
                        }
                )

                if (isIdleCalculationEnabled) {
                    AutoSelectTextField(
                        value = durationText,
                        onValueChange = { durationText = it },
                        label = { Text("เวลารวม (นาที)") },
                        placeholder = { Text("เช่น 20") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(durationFocusRequester)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ทิปและตัวช่วยคำนวณทิปเงินสด
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (tip > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceRaised,
                        border = BorderStroke(1.dp, colors.profit),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showCashTipCalculator = !showCashTipCalculator }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ทิป ${FormatUtils.formatWholeOrDecimalBaht(tip)}",
                                style = MaterialTheme.typography.labelMedium.tabular,
                                fontWeight = FontWeight.Medium,
                                color = colors.profit
                            )
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "ล้างทิป",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        tipText = ""
                                        grabCollectText = ""
                                        cashReceivedText = ""
                                    }
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceRaised,
                        border = BorderStroke(
                            1.dp,
                            if (showCashTipCalculator) colors.profit else colors.hairline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showCashTipCalculator = !showCashTipCalculator }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = if (showCashTipCalculator) colors.profit else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "เพิ่มทิป",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (showCashTipCalculator) colors.profit else colors.textPrimary
                            )
                        }
                    }
                }

                LaunchedEffect(showCashTipCalculator) {
                    if (showCashTipCalculator) {
                        delay(150)
                        grabCollectFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                }

                AnimatedVisibility(
                    visible = showCashTipCalculator,
                    enter = expandVertically(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) +
                        fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)),
                    exit = shrinkVertically(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)) +
                        fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut))
                ) {
                    val collectAmount = grabCollectText.toDoubleOrNull() ?: 0.0
                    val receivedAmount = cashReceivedText.toDoubleOrNull() ?: 0.0
                    val cashTip = kotlin.math.max(0.0, receivedAmount - collectAmount)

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
                                Text(
                                    text = "คำนวณทิปเงินสด (ลูกค้าจ่ายเกิน)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                IconButton(
                                    onClick = { showCashTipCalculator = false },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "ปิด",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AutoSelectTextField(
                                    value = grabCollectText,
                                    onValueChange = { grabCollectText = it },
                                    label = { Text("ยอดตามแอป (บาท)") },
                                    placeholder = { Text("เช่น 85") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { cashReceivedFocusRequester.requestFocus() }
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(grabCollectFocusRequester)
                                        .focusProperties { next = cashReceivedFocusRequester }
                                )
                                AutoSelectTextField(
                                    value = cashReceivedText,
                                    onValueChange = { cashReceivedText = it },
                                    label = { Text("ลูกค้าจ่ายจริง (บาท)") },
                                    placeholder = { Text("เช่น 100") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { focusManager.clearFocus() }
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(cashReceivedFocusRequester)
                                )
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "จ่าย",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted,
                                        modifier = Modifier.width(32.dp)
                                    )
                                    listOf(1, 5, 10, 20, 50).forEach { amount ->
                                        CashQuickAddChip(
                                            label = "+$amount",
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val current = cashReceivedText.toDoubleOrNull() ?: 0.0
                                            cashReceivedText = (current + amount).toInt().toString()
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Spacer(modifier = Modifier.width(32.dp))
                                    listOf(100, 500, 1000).forEach { amount ->
                                        CashQuickAddChip(
                                            label = "+$amount",
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val current = cashReceivedText.toDoubleOrNull() ?: 0.0
                                            cashReceivedText = (current + amount).toInt().toString()
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.surface,
                                        border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { cashReceivedText = "" }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "ล้าง",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.loss
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (cashTip > 0.0) {
                                        "ทิป ${FormatUtils.formatWholeOrDecimalBaht(cashTip)}"
                                    } else if (receivedAmount > 0.0 && collectAmount > 0.0) {
                                        "จ่ายพอดี ไม่มีทิป"
                                    } else {
                                        "ระบุยอดเพื่อคำนวณทิป"
                                    },
                                    style = MaterialTheme.typography.bodySmall.tabular,
                                    fontWeight = FontWeight.Medium,
                                    color = if (cashTip > 0.0) colors.profit else colors.textMuted
                                )

                                Button(
                                    onClick = {
                                        if (cashTip > 0.0) {
                                            tipText = cashTip.toInt().toString()
                                        }
                                        showCashTipCalculator = false
                                    },
                                    enabled = cashTip > 0.0,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.profit,
                                        contentColor = colors.onProfit
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        text = "ใช้ทิปนี้",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // การ์ดพรีวิวผลลัพธ์คำนวณสด
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceRaised,
                border = BorderStroke(1.dp, colors.hairline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (liveCalc.netProfit < 0.0) "ขาดทุนสุทธิ" else "กำไรสุทธิรอบนี้",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        val profitColor = when {
                            liveCalc.netProfit < 0.0 -> colors.loss
                            liveCalc.netProfit > 0.0 -> colors.profit
                            else -> colors.textPrimary
                        }
                        Text(
                            text = FormatUtils.formatSignedBaht(liveCalc.netProfit),
                            style = MaterialTheme.typography.titleMedium.tabular,
                            fontWeight = FontWeight.SemiBold,
                            color = profitColor
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "กินจริง ${String.format(Locale.US, "%.1f", liveCalc.effectiveKmL)} km/L",
                            style = MaterialTheme.typography.labelSmall.tabular,
                            color = colors.textMuted
                        )
                        Text(
                            text = "ค่าน้ำมัน ${FormatUtils.formatBaht(liveCalc.totalFuelCost)}",
                            style = MaterialTheme.typography.labelSmall.tabular,
                            fontWeight = FontWeight.Medium,
                            color = colors.cost
                        )
                    }

                    if (liveCalc.estimatedIdleMinutes > 0) {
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
                                text = "จอดนิ่ง/รอ ~${liveCalc.estimatedIdleMinutes} นาที (${String.format(Locale.US, "%.2f", liveCalc.idleFuelLiters)} ลิตร)",
                                style = MaterialTheme.typography.labelSmall.tabular,
                                color = colors.idle
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ปุ่มบันทึกหลัก
            Button(
                onClick = {
                    if (isInputValid) {
                        val durationMinutes = if (isIdleCalculationEnabled) duration else 0
                        onSaveTrip(fare, tip, distance, dashKmL, durationMinutes, selectedDateString)
                        onDismiss()
                    }
                },
                enabled = isInputValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.profit,
                    contentColor = colors.onProfit
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val isDeadhead = fare == 0.0 && fareText.isNotBlank()
                val btnText = when {
                    isDeadhead && dateIsToday -> "บันทึกรอบตีรถเปล่า"
                    isDeadhead -> "บันทึกรอบตีรถเปล่า (${DateUtils.formatThaiDateShort(selectedDateString)})"
                    dateIsToday -> "บันทึกรอบวิ่ง"
                    else -> "บันทึกรอบ (${DateUtils.formatThaiDateShort(selectedDateString)})"
                }
                Text(
                    text = btnText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun StepMiniButton(
    label: String,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun CashQuickAddChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.tabular,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
        }
    }
}
