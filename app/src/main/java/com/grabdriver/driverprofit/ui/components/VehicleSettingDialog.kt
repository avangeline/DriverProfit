package com.grabdriver.driverprofit.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular

@Composable
fun VehicleSettingDialog(
    vehicles: List<VehicleProfileEntity>,
    selectedVehicleId: Int,
    onDismiss: () -> Unit,
    onSelectVehicle: (Int) -> Unit,
    onAddNewVehicle: (name: String, type: String, defaultKmL: Double, idleRate: Double) -> Unit,
    onUpdateVehicle: (id: Int, name: String, type: String, defaultKmL: Double, idleRate: Double) -> Unit,
    onDeleteVehicle: (VehicleProfileEntity) -> Unit
) {
    val colors = DriverTheme.colors
    var isAddingNew by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleProfileEntity?>(null) }
    var vehicleToDelete by remember { mutableStateOf<VehicleProfileEntity?>(null) }

    var vehicleName by remember { mutableStateOf("") }
    var isCar by remember { mutableStateOf(false) }
    var kmLText by remember { mutableStateOf("") }
    var idleRateText by remember { mutableStateOf("") }

    val isInFormMode = isAddingNew || editingVehicle != null

    fun startEditing(vehicle: VehicleProfileEntity) {
        editingVehicle = vehicle
        isAddingNew = false
        vehicleName = vehicle.name
        isCar = vehicle.vehicleType == "CAR"
        kmLText = vehicle.defaultKmL.toString()
        idleRateText = vehicle.idleLiterPerHour.toString()
    }

    fun startAdding() {
        isAddingNew = true
        editingVehicle = null
        vehicleName = ""
        isCar = false
        kmLText = ""
        idleRateText = ""
    }

    fun resetToListView() {
        isAddingNew = false
        editingVehicle = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            val titleText = when {
                editingVehicle != null -> "แก้ไขรุ่นรถ"
                isAddingNew -> "เพิ่มรุ่นรถใหม่"
                else -> "รุ่นรถที่ใช้งาน"
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            AnimatedContent(
                targetState = isInFormMode,
                transitionSpec = {
                    fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) togetherWith
                        fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut))
                },
                label = "VehicleDialogModeAnim"
            ) { inForm ->
                if (!inForm) {
                    Column {
                        Text(
                            text = "เลือกรุ่นรถที่ใช้ขับวันนี้ หรือปรับอัตราสิ้นเปลืองตามจริง",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            modifier = Modifier.heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(vehicles, key = { it.id }) { vehicle ->
                                val isCurrent = vehicle.id == selectedVehicleId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCurrent) colors.surfaceRaised else colors.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) colors.profit else colors.hairline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectVehicle(vehicle.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (vehicle.vehicleType == "CAR") {
                                                    Icons.Outlined.DirectionsCar
                                                } else {
                                                    Icons.Outlined.TwoWheeler
                                                },
                                                contentDescription = null,
                                                tint = if (isCurrent) colors.profit else colors.textSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = vehicle.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = "${vehicle.defaultKmL} km/L • Idle ${vehicle.idleLiterPerHour} L/ชม.",
                                                    style = MaterialTheme.typography.labelSmall.tabular,
                                                    color = colors.textMuted
                                                )
                                            }
                                        }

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

                                            IconButton(
                                                onClick = { startEditing(vehicle) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Edit,
                                                    contentDescription = "แก้ไข",
                                                    tint = colors.textSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            if (vehicles.size > 1) {
                                                IconButton(
                                                    onClick = { vehicleToDelete = vehicle },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DeleteOutline,
                                                        contentDescription = "ลบ",
                                                        tint = colors.loss,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { startAdding() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, colors.hairline)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("เพิ่มรุ่นรถใหม่", color = colors.textPrimary)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = vehicleName,
                            onValueChange = { vehicleName = it },
                            label = { Text("ชื่อรุ่นรถ (เช่น Wave 125i)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isCar,
                                onClick = {
                                    isCar = false
                                    if (idleRateText.isEmpty() || idleRateText == "0.75") idleRateText = "0.15"
                                },
                                label = { Text("มอเตอร์ไซค์") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.TwoWheeler,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                            FilterChip(
                                selected = isCar,
                                onClick = {
                                    isCar = true
                                    if (idleRateText.isEmpty() || idleRateText == "0.15") idleRateText = "0.75"
                                },
                                label = { Text("รถยนต์") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.DirectionsCar,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        OutlinedTextField(
                            value = kmLText,
                            onValueChange = { kmLText = it },
                            label = { Text("อัตราสิ้นเปลืองมาตรฐาน (km/L)") },
                            placeholder = { Text("เช่น 50.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = idleRateText,
                            onValueChange = { idleRateText = it },
                            label = { Text("อัตราเดินเบาตอนจอด (ลิตร/ชม.)") },
                            placeholder = { Text("มอเตอร์ไซค์ ~0.15, รถยนต์ ~0.75") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (editingVehicle != null && vehicles.size > 1) {
                            OutlinedButton(
                                onClick = { vehicleToDelete = editingVehicle },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.loss),
                                border = BorderStroke(1.dp, colors.loss.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ลบรุ่นรถนี้")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isInFormMode) {
                Button(
                    onClick = {
                        val kmL = kmLText.toDoubleOrNull() ?: (if (isCar) 18.0 else 50.0)
                        val idle = idleRateText.toDoubleOrNull() ?: (if (isCar) 0.75 else 0.15)
                        if (vehicleName.isNotBlank()) {
                            if (editingVehicle != null) {
                                onUpdateVehicle(
                                    editingVehicle!!.id,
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
                    },
                    enabled = vehicleName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.profit,
                        contentColor = colors.onProfit
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (editingVehicle != null) "บันทึกการแก้ไข" else "บันทึกรุ่นรถ", fontWeight = FontWeight.Medium)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.profit,
                        contentColor = colors.onProfit
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("เสร็จสิ้น", fontWeight = FontWeight.Medium)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (isInFormMode) resetToListView() else onDismiss()
                }
            ) {
                Text(
                    text = if (isInFormMode) "ย้อนกลับ" else "ปิด",
                    color = colors.textSecondary
                )
            }
        }
    )

    vehicleToDelete?.let { vehicle ->
        AlertDialog(
            onDismissRequest = { vehicleToDelete = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(16.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = colors.loss,
                    modifier = Modifier.size(24.dp)
                )
            },
            title = {
                Text("ยืนยันการลบรุ่นรถ", style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    text = "ต้องการลบ \"${vehicle.name}\" ออกจากรายการรถหรือไม่ ข้อมูลรอบวิ่งที่บันทึกไว้จะยังอยู่ครบ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVehicle(vehicle)
                        if (editingVehicle?.id == vehicle.id) {
                            editingVehicle = null
                        }
                        vehicleToDelete = null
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
                TextButton(onClick = { vehicleToDelete = null }) {
                    Text("ยกเลิก", color = colors.textSecondary)
                }
            }
        )
    }
}
