package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.DateUtils
import com.grabdriver.driverprofit.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportOptionsDialog(
    dateString: String,
    tripsCount: Int,
    netProfit: Double = 0.0,
    onSaveToDownloads: () -> Unit,
    onShareCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = DriverTheme.colors
    val fileName = "DriverProfit_Report_$dateString.csv"
    val profitColor = when {
        netProfit > 0.0 -> colors.profit
        netProfit < 0.0 -> colors.loss
        else -> colors.textPrimary
    }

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
                .padding(bottom = 28.dp)
        ) {
            // Header — quiet title + tabular date/count meta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ส่งออกบันทึกการวิ่ง",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "${DateUtils.formatThaiDateShort(dateString)} • $tripsCount รอบ",
                    style = MaterialTheme.typography.bodySmall.tabular,
                    color = colors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ledger file summary strip (Moment)
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                            text = "กำไรสุทธิในไฟล์",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = FormatUtils.formatSignedBaht(netProfit),
                            style = MaterialTheme.typography.titleMedium.tabular,
                            fontWeight = FontWeight.SemiBold,
                            color = profitColor
                        )
                    }

                    HorizontalDivider(color = colors.hairline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.labelMedium.tabular,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "UTF-8 CSV",
                            style = MaterialTheme.typography.labelSmall.tabular,
                            color = colors.textMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary action — บันทึกลงโฟลเดอร์ Download
            Button(
                onClick = {
                    onDismiss()
                    onSaveToDownloads()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.profit,
                    contentColor = colors.onProfit
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ดาวน์โหลด",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary action — แชร์
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onShareCsv()
                },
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
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "แชร์",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
