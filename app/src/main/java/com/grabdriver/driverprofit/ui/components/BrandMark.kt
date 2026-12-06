package com.grabdriver.driverprofit.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.ui.theme.DriverTheme

/**
 * โลโก้เส้นถนนโค้งขึ้นเป็นยอดกราฟของ DriverProfit (ใช้ร่วมกันทั้งหน้าแรก, App Icon และ Splash)
 */
@Composable
fun DriverBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val colors = DriverTheme.colors
    val roadColor = if (colors.isDark) Color(0xFF36363B) else Color(0xFFD4D4D8)
    val routeColor = colors.profit
    val inkColor = colors.textPrimary

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // 1. Road shoulder baseline
        val roadPath = Path().apply {
            moveTo(0.117f * w, 0.900f * h)
            cubicTo(
                0.433f * w, 0.900f * h,
                0.533f * w, 0.617f * h,
                0.900f * w, 0.583f * h
            )
        }
        drawPath(
            path = roadPath,
            color = roadColor,
            style = Stroke(width = 0.093f * w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 2. Rising profit route
        val routePath = Path().apply {
            moveTo(0.083f * w, 0.700f * h)
            cubicTo(
                0.367f * w, 0.700f * h,
                0.450f * w, 0.400f * h,
                0.867f * w, 0.133f * h
            )
        }
        drawPath(
            path = routePath,
            color = routeColor,
            style = Stroke(width = 0.113f * w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 3. Arrow chevron at peak
        val arrowPath = Path().apply {
            moveTo(0.675f * w, 0.108f * h)
            lineTo(0.892f * w, 0.108f * h)
            lineTo(0.892f * w, 0.325f * h)
        }
        drawPath(
            path = arrowPath,
            color = inkColor,
            style = Stroke(width = 0.100f * w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 4. Trip origin dot
        drawCircle(
            color = inkColor,
            radius = 0.080f * w,
            center = Offset(0.083f * w, 0.700f * h)
        )
    }
}
