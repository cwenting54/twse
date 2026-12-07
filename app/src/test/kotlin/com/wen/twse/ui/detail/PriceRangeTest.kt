package com.wen.twse.ui.detail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceRangeTest {

    private fun range(
        low: String = "90",
        high: String = "110",
        close: String = "100",
        average: String? = null,
        previousClose: String? = null,
    ) = PriceRange(
        low = low.toBigDecimal(),
        high = high.toBigDecimal(),
        close = close.toBigDecimal(),
        open = null,
        average = average?.toBigDecimal(),
        previousClose = previousClose?.toBigDecimal(),
    )

    @Test
    fun `position is relative to the day range and clamped`() {
        val range = range()

        assertEquals(0f, range.positionOf("90".toBigDecimal()), 0.001f)
        assertEquals(0.5f, range.positionOf("100".toBigDecimal()), 0.001f)
        assertEquals(1f, range.positionOf("120".toBigDecimal()), 0.001f)
    }

    @Test
    fun `position is centered when high equals low`() {
        val range = range(low = "100", high = "100")

        assertEquals(0.5f, range.positionOf("100".toBigDecimal()), 0.001f)
    }

    @Test
    fun `percentages are rounded to two decimals and null on zero base`() {
        assertEquals("10.00".toBigDecimal(), range(close = "110", average = "100").averageDiffPercent)
        assertEquals("21.05".toBigDecimal(), range(previousClose = "95").amplitudePercent)
        assertNull(range(previousClose = "0").amplitudePercent)
        assertNull(range().averageDiffPercent)
    }
}