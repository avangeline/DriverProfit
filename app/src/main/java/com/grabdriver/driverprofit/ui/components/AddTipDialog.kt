package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.FormatUtils
import java.util.Locale

@Composable
fun AddTipDialog(
    trip: TripRecordEntity,
    tripNumber: Int,
    onDismiss: () -> Unit,
    onSaveTip: (newTip: Double) -> Unit
) {
    val colors = DriverTheme.colors
    var tipInputText by remember {
        mutableStateOf(if (trip.tip > 0) String.format(Locale.US, "%.0f", trip.tip) else "")
    }
    val currentTip = tipInputText.toDoubleOrNull() ?: 0.0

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
                    imageVector = Icons.Outlined.Payments,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (tripNumber > 0) "เพิ่มทิปรอบ #$tripNumber" else "เพิ่มทิปรอบนี้",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "บันทึกทิปเพิ่มเติมจากลูกค้า (ผ่านแอปหรือเงินสด)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceRaised,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ค่ารอบ ${FormatUtils.formatWholeOrDecimalBaht(trip.fare)}",
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (trip.tip > 0) {
                                "ทิปเดิม ${FormatUtils.formatWholeOrDecimalBaht(trip.tip)}"
                            } else {
                                "ยังไม่มีทิป"
                            },
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            fontWeight = FontWeight.Medium,
                            color = if (trip.tip > 0) colors.profit else colors.textMuted
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "กดบวกยอดทิปด่วน",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 5, 10, 20, 50).forEach { amount ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surfaceRaised,
                                border = BorderStroke(1.dp, colors.hairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val current = tipInputText.toDoubleOrNull() ?: 0.0
                                        tipInputText = (current + amount).toInt().toString()
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "+$amount",
                                        style = MaterialTheme.typography.labelMedium.tabular,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                AutoSelectTextField(
                    value = tipInputText,
                    onValueChange = { tipInputText = it },
                    label = { Text("ยอดทิป (บาท)") },
                    placeholder = { Text("เช่น 20") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    trailingIcon = {
                        if (tipInputText.isNotEmpty()) {
                            IconButton(onClick = { tipInputText = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "ล้าง",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (currentTip > 0.0) {
                    val newProfit = (trip.fare + currentTip) - trip.fuelCost
                    Text(
                        text = "กำไรสุทธิใหม่ ${FormatUtils.formatSignedBaht(newProfit)}",
                        style = MaterialTheme.typography.bodySmall.tabular,
                        fontWeight = FontWeight.Medium,
                        color = colors.profit
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveTip(currentTip)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.profit,
                    contentColor = colors.onProfit
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("บันทึกทิป", fontWeight = FontWeight.Medium)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก", color = colors.textSecondary)
            }
        }
    )
}
