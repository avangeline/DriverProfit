package com.grabdriver.driverprofit.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular

/**
 * Full-screen vehicle profile management page replacing the legacy vehicle dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleSettingsScreen(
    vehicles: List<VehicleProfileEntity>,
    selectedVehicleId: Int,
    onSelectVehicle: (Int) -> Unit,
    onAddNewVehicle: (name: String, type: String, defaultKmL: Double, idleRate: Double) -> Unit,
    onUpdateVehicle: (id: Int, name: String, type: String, defaultKmL: Double, idleRate: Double) -> Unit,
    onDeleteVehicle: (VehicleProfileEntity) -> Unit,
    onBack: () -> Unit
) {
    val colors = DriverTheme.colors
    var isAddingNew by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleProfileEntity?>(null) }
    var showDeleteInForm by remember { mutableStateOf(false) }
    var vehicleToDelete by remember { mutableStateOf<VehicleProfileEntity?>(null) }

    var vehicleName by remember { mutableStateOf("") }
    var isCar by remember { mutableStateOf(false) }
    var kmLText by remember { mutableStateOf("") }
    var idleRateText by remember { mutableStateOf("") }

    val isInFormMode = isAddingNew || editingVehicle != null

    fun startEditing(vehicle: VehicleProfileEntity) {
        editingVehicle = vehicle
        isAddingNew = false
        showDeleteInForm = true
        vehicleName = vehicle.name
        isCar = vehicle.vehicleType == "CAR"
        kmLText = vehicle.defaultKmL.toString()
        idleRateText = vehicle.idleLiterPerHour.toString()
    }

    fun startAdding() {
        isAddingNew = true
        editingVehicle = null
        showDeleteInForm = false
        vehicleName = ""
        isCar = false
        kmLText = ""
        idleRateText = ""
    }

    fun resetToListView() {
        isAddingNew = false
        editingVehicle = null
    }

    fun submitForm() {
        if (vehicleName.isBlank()) return
        val kmL = kmLText.toDoubleOrNull() ?: (if (isCar) 18.0 else 50.0)
        val idle = idleRateText.toDoubleOrNull() ?: (if (isCar) 0.75 else 0.15)
        val target = editingVehicle
        if (target != null) {
            onUpdateVehicle(
                target.id,
                vehicleName.trim(),
                if (isCar) "CAR" else "MOTORCYCLE",
                kmL,
                idle
            )
        } else {
            onAddNewVehicle(
                vehicleName.trim(),
                if (isCar) "CAR" else "MOTORCYCLE",
                kmL,
                idle
            )
        }
        resetToListView()
    }

    BackHandler {
        if (isInFormMode) {
            resetToListView()
        } else {
            onBack()
        }
    }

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
                        IconButton(onClick = {
                            if (isInFormMode) resetToListView() else onBack()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "กลับ",
                                tint = colors.textPrimary
                            )
                        }
                    },
                    title = {
                        Text(
                            text = when {
                                editingVehicle != null -> "แก้ไขรุ่นรถ"
                                isAddingNew -> "เพิ่มรุ่นรถใหม่"
                                else -> "รุ่นรถและอัตราสิ้นเปลือง"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
                HorizontalDivider(color = colors.hairline)
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    HorizontalDivider(color = colors.hairline)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (isInFormMode) {
                            Button(
                                onClick = { submitForm() },
                                enabled = vehicleName.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.profit,
                                    contentColor = colors.onProfit,
                                    disabledContainerColor = colors.surfaceRaised,
                                    disabledContentColor = colors.textMuted
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp
                                )
                            ) {
                                Text(
                                    text = if (editingVehicle != null) "บันทึกการแก้ไข" else "บันทึกรุ่นรถ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Button(
                                onClick = { startAdding() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.profit,
                                    contentColor = colors.onProfit,
                                    disabledContainerColor = colors.surfaceRaised,
                                    disabledContentColor = colors.textMuted
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "เพิ่มรุ่นรถใหม่",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = isInFormMode,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(AppMotion.NavigationMs, easing = AppMotion.EaseOut)) { it } +
                        fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut))) togetherWith
                        (slideOutHorizontally(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) { -it / 3 } +
                            fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)))
                } else {
                    (slideInHorizontally(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) { -it / 3 } +
                        fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut))) togetherWith
                        (slideOutHorizontally(tween(AppMotion.NavigationMs, easing = AppMotion.EaseOut)) { it } +
                            fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)))
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "VehicleScreenModeAnim"
        ) { inForm ->
            if (!inForm) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "vehicle_list_caption") {
                        Text(
                            text = "เลือกรุ่นรถที่ใช้ขับวันนี้ หรือปรับอัตราสิ้นเปลืองตามจริง",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    items(vehicles, key = { it.id }) { vehicle ->
                        val isCurrent = vehicle.id == selectedVehicleId
                        VehicleProfileRowCard(
                            vehicle = vehicle,
                            isCurrent = isCurrent,
                            canDelete = vehicles.size > 1,
                            onSelect = { onSelectVehicle(vehicle.id) },
                            onEdit = { startEditing(vehicle) },
                            onDelete = { vehicleToDelete = vehicle }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.hairline),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "ประเภทรถ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )

                                // Nested radius: 10.dp outer - 4.dp padding = 6.dp inner
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.background)
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    VehicleTypeSegment(
                                        label = "มอเตอร์ไซค์",
                                        icon = Icons.Outlined.TwoWheeler,
                                        selected = !isCar,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            isCar = false
                                            if (idleRateText.isEmpty() || idleRateText == "0.75") {
                                                idleRateText = "0.15"
                                            }
                                        }
                                    )
                                    VehicleTypeSegment(
                                        label = "รถยนต์",
                                        icon = Icons.Outlined.DirectionsCar,
                                        selected = isCar,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            isCar = true
                                            if (idleRateText.isEmpty() || idleRateText == "0.15") {
                                                idleRateText = "0.75"
                                            }
                                        }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = vehicleName,
                                onValueChange = { vehicleName = it },
                                label = { Text("ชื่อรุ่นรถ (เช่น Wave 125i)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = kmLText,
                                onValueChange = { kmLText = it },
                                label = { Text("อัตราสิ้นเปลืองมาตรฐาน (km/L)") },
                                placeholder = { Text("เช่น 50.0") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = idleRateText,
                                onValueChange = { idleRateText = it },
                                label = { Text("อัตราเดินเบาตอนจอด (ลิตร/ชม.)") },
                                placeholder = { Text("มอเตอร์ไซค์ ~0.15, รถยนต์ ~0.75") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (showDeleteInForm && vehicles.size > 1) {
                        OutlinedButton(
                            onClick = { editingVehicle?.let { vehicleToDelete = it } },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.surface,
                                contentColor = colors.loss
                            ),
                            border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ลบรุ่นรถนี้",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    vehicleToDelete?.let { vehicle ->
        DeleteVehicleConfirmationSheet(
            vehicleName = vehicle.name,
            onConfirmDelete = {
                onDeleteVehicle(vehicle)
                if (editingVehicle?.id == vehicle.id) {
                    editingVehicle = null
                }
                vehicleToDelete = null
            },
            onDismiss = { vehicleToDelete = null }
        )
    }
}

@Composable
private fun VehicleProfileRowCard(
    vehicle: VehicleProfileEntity,
    isCurrent: Boolean,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isCurrent) colors.surfaceRaised else colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (vehicle.vehicleType == "CAR") {
                            Icons.Outlined.DirectionsCar
                        } else {
                            Icons.Outlined.TwoWheeler
                        },
                        contentDescription = null,
                        tint = if (isCurrent) colors.textPrimary else colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = vehicle.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${vehicle.defaultKmL} km/L • Idle ${vehicle.idleLiterPerHour} L/ชม.",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isCurrent) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "ใช้งานอยู่",
                        tint = colors.profit,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEdit() }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "แก้ไข",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (canDelete) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDelete() }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "ลบ",
                            tint = colors.loss,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleTypeSegment(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (selected) colors.surfaceRaised else colors.background,
        border = if (selected) BorderStroke(1.dp, colors.hairline) else null,
        shadowElevation = 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.textPrimary else colors.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) colors.textPrimary else colors.textMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteVehicleConfirmationSheet(
    vehicleName: String,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = DriverTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = colors.textMuted.copy(alpha = 0.35f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ยืนยันการลบรุ่นรถ",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Text(
                text = "ต้องการลบ \"$vehicleName\" ออกจากรายการรถหรือไม่ ข้อมูลรอบวิ่งที่บันทึกไว้จะยังอยู่ครบ",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onConfirmDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.loss,
                    contentColor = colors.onProfit
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Text(
                    text = "ลบรุ่นรถ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.hairline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.surfaceRaised,
                    contentColor = colors.textPrimary
                )
            ) {
                Text(
                    text = "ยกเลิก",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
