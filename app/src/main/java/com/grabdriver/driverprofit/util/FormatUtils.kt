package com.grabdriver.driverprofit.util

import java.util.Locale
import kotlin.math.abs

object FormatUtils {
    fun formatBaht(amount: Double, decimals: Int = 2): String {
        val pattern = if (decimals == 0) "%,.0f" else "%,.${decimals}f"
        val formatted = String.format(Locale.US, pattern, abs(amount))
        return if (amount < 0.0) "-฿$formatted" else "฿$formatted"
    }

    fun formatSignedBaht(amount: Double, decimals: Int = 2): String {
        val pattern = if (decimals == 0) "%,.0f" else "%,.${decimals}f"
        val formatted = String.format(Locale.US, pattern, abs(amount))
        return when {
            amount > 0.0 -> "+฿$formatted"
            amount < 0.0 -> "-฿$formatted"
            else -> "฿$formatted"
        }
    }

    fun formatWholeOrDecimalBaht(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            formatBaht(amount, decimals = 0)
        } else {
            formatBaht(amount, decimals = 2)
        }
    }
}
