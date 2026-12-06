package com.grabdriver.driverprofit.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `formatBaht formats positive, zero, and negative values`() {
        assertEquals("฿120.00", FormatUtils.formatBaht(120.0))
        assertEquals("฿0.00", FormatUtils.formatBaht(0.0))
        assertEquals("-฿45.50", FormatUtils.formatBaht(-45.5))
        assertEquals("฿1,250", FormatUtils.formatBaht(1250.0, decimals = 0))
    }

    @Test
    fun `formatSignedBaht includes plus sign for positive amounts only`() {
        assertEquals("+฿1,050.25", FormatUtils.formatSignedBaht(1050.25))
        assertEquals("-฿12.50", FormatUtils.formatSignedBaht(-12.5))
        assertEquals("฿0.00", FormatUtils.formatSignedBaht(0.0))
    }

    @Test
    fun `formatWholeOrDecimalBaht omits trailing zeroes for whole numbers`() {
        assertEquals("฿20", FormatUtils.formatWholeOrDecimalBaht(20.0))
        assertEquals("฿20.50", FormatUtils.formatWholeOrDecimalBaht(20.5))
        assertEquals("-฿15", FormatUtils.formatWholeOrDecimalBaht(-15.0))
    }
}
