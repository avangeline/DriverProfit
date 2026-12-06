package com.grabdriver.driverprofit.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.ui.components.AutoSelectTextField
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.FormatUtils
import java.util.Locale

/**
 * Full-screen daily fuel price editor replacing the legacy fuel dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelPriceSettingsScreen(
    currentPrice: Double,
    onSavePrice: (Double) -> Unit,
    onBack: () -> Unit
) {
    val colors = DriverTheme.colors
    var priceText by remember(currentPrice) {
        mutableStateOf(String.format(Locale.US, "%.2f", currentPrice))
    }
    val parsedPrice = priceText.toDoubleOrNull()
    val isValid = parsedPrice != null && parsedPrice > 0.0

    fun submit() {
        if (isValid && parsedPrice != null) {
            onSavePrice(parsedPrice)
            onBack()
        }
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
                            text = "ราคาน้ำมันวันนี้",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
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
                        Button(
                            onClick = { submit() },
                            enabled = isValid,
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
                                text = "บันทึกราคา",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "ระบุราคาน้ำมันต่อลิตรเพื่อใช้คำนวณต้นทุนทุกรอบของวันนี้",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ราคาต่อลิตร",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = if (isValid && parsedPrice != null) {
                                "${FormatUtils.formatBaht(parsedPrice)}/L"
                            } else {
                                "—"
                            },
                            style = MaterialTheme.typography.titleMedium.tabular,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }

                    HorizontalDivider(color = colors.hairline)

                    AutoSelectTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("ราคาน้ำมัน (บาท/ลิตร)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.tabular,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
