package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import java.util.Locale

@Composable
fun EditFuelDialog(
    currentPrice: Double,
    onDismiss: () -> Unit,
    onSavePrice: (Double) -> Unit
) {
    val colors = DriverTheme.colors
    var priceText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentPrice)) }
    val parsedPrice = priceText.toDoubleOrNull()
    val isValid = parsedPrice != null && parsedPrice > 0.0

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
                    imageVector = Icons.Outlined.LocalGasStation,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "ราคาน้ำมันวันนี้",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ระบุราคาน้ำมันต่อลิตรเพื่อใช้คำนวณต้นทุนทุกรอบของวันนี้",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                AutoSelectTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("ราคาน้ำมัน (บาท/ลิตร)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid && parsedPrice != null) {
                        onSavePrice(parsedPrice)
                        onDismiss()
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.profit,
                    contentColor = colors.onProfit
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("บันทึกราคา", fontWeight = FontWeight.Medium)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก", color = colors.textSecondary)
            }
        }
    )
}
