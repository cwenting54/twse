package com.wen.twse.ui.list

import org.junit.Assert.assertEquals
import org.junit.Test

class StockFormatterTest {

    @Test
    fun `change shows arrow amount and percent`() {
        assertEquals("▲ 10.00  +10.00%", StockFormatter.change("10".toBigDecimal(), "100".toBigDecimal()))
        assertEquals("▼ 5.00  -10.00%", StockFormatter.change("-5".toBigDecimal(), "50".toBigDecimal()))
        assertEquals("0.00  0.00%", StockFormatter.change("0".toBigDecimal(), "100".toBigDecimal()))
    }

    @Test
    fun `change without usable previous close omits percent`() {
        assertEquals("▲ 5.00", StockFormatter.change("5".toBigDecimal(), "0".toBigDecimal()))
        assertEquals("▲ 5.00", StockFormatter.change("5".toBigDecimal(), null))
        assertEquals("--", StockFormatter.change(null, "100".toBigDecimal()))
    }

    @Test
    fun `amount switches unit at ten thousand and hundred million`() {
        assertEquals("9,999", StockFormatter.amount(9_999))
        assertEquals("1 萬", StockFormatter.amount(10_000))
        assertEquals("9,999 萬", StockFormatter.amount(99_990_000))
        assertEquals("1.0 億", StockFormatter.amount(100_000_000))
        assertEquals("1,234.6 億", StockFormatter.amount(123_456_000_000))
        assertEquals("--", StockFormatter.amount(null))
    }
}