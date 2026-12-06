package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.util.DateUtils

@Composable
fun ExportOptionsDialog(
    dateString: String,
    tripsCount: Int,
    onSaveToDownloads: () -> Unit,
    onShareCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = DriverTheme.colors
    val fileName = "DriverProfit_Report_$dateString.csv"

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
                    imageVector = Icons.Outlined.FileDownload,
                    contentDescription = null,
                    tint = colors.profit,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "ส่งออกรายงาน CSV",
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceRaised,
                    border = BorderStroke(1.dp, colors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${DateUtils.formatThaiDateShort(dateString)} • $tripsCount รอบ",
                            style = MaterialTheme.typography.labelMedium.tabular,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.labelSmall.tabular,
                            color = colors.textMuted
                        )
                    }
                }

                ExportOptionRow(
                    icon = Icons.Outlined.Download,
                    title = "บันทึกลงโฟลเดอร์ Download",
                    subtitle = "เก็บไฟล์ .csv ไว้ในเครื่องโดยตรง",
                    highlight = true,
                    onClick = {
                        onDismiss()
                        onSaveToDownloads()
                    }
                )

                ExportOptionRow(
                    icon = Icons.Outlined.Share,
                    title = "แชร์ไปยังแอปอื่น",
                    subtitle = "ส่งต่อผ่าน LINE, Drive หรืออีเมล",
                    highlight = false,
                    onClick = {
                        onDismiss()
                        onShareCsv()
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "ปิด",
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun ExportOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlight: Boolean,
    onClick: () -> Unit
) {
    val colors = DriverTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, if (highlight) colors.profit.copy(alpha = 0.5f) else colors.hairline),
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
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlight) colors.profit else colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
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
