package com.wen.twse.data.mapper

import com.wen.twse.data.remote.model.StockDayAvgDto
import com.wen.twse.data.remote.model.StockDayDto
import com.wen.twse.data.remote.model.StockValuationDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StockMapperTest {

    @Test
    fun `parses numbers with thousands separators and surrounding spaces`() {
        val day = StockDayDto(
            code = "2330",
            name = "台積電",
            tradeVolume = "35,123,456",
            tradeValue = " 1,234,567,890 ",
            closingPrice = "1,085.00",
        )

        val stock = mergeStocks(listOf(day), emptyList(), emptyList()).single()

        assertEquals(35_123_456L, stock.tradeVolume)
        assertEquals(1_234_567_890L, stock.tradeValue)
        assertEquals("1085.00".toBigDecimal(), stock.closingPrice)
    }

    @Test
    fun `dirty values become null instead of throwing`() {
        val day = StockDayDto(
            code = "1101",
            name = null,
            openingPrice = "--",
            highestPrice = "",
            lowestPrice = "   ",
            closingPrice = "N/A",
            change = null,
            tradeVolume = "12.5",
        )

        val stock = mergeStocks(listOf(day), emptyList(), emptyList()).single()

        assertEquals("", stock.name)
        assertNull(stock.openingPrice)
        assertNull(stock.highestPrice)
        assertNull(stock.lowestPrice)
        assertNull(stock.closingPrice)
        assertNull(stock.change)
        assertNull(stock.tradeVolume)
    }

    @Test
    fun `merges average and valuation by code and leaves missing ones null`() {
        val days = listOf(StockDayDto(code = "2330"), StockDayDto(code = "2317"))
        val averages = listOf(
            StockDayAvgDto(code = "2317", monthlyAveragePrice = "210.5"),
            StockDayAvgDto(code = "2330", monthlyAveragePrice = "1,050.25"),
        )
        val valuations = listOf(StockValuationDto(code = "2330", peRatio = "25.10", dividendYield = "1.52"))

        val (tsmc, foxconn) = mergeStocks(days, averages, valuations)

        assertEquals("1050.25".toBigDecimal(), tsmc.monthlyAveragePrice)
        assertEquals("25.10".toBigDecimal(), tsmc.peRatio)
        assertEquals("1.52".toBigDecimal(), tsmc.dividendYield)
        assertEquals("210.5".toBigDecimal(), foxconn.monthlyAveragePrice)
        assertNull(foxconn.peRatio)
        assertNull(foxconn.dividendYield)
    }

    @Test
    fun `converts ROC date to western date`() {
        assertEquals("2026/12/04", "1151204".rocToTradeDate())
    }

    @Test
    fun `invalid ROC date returns null`() {
        assertNull(null.rocToTradeDate())
        assertNull("115/12/04".rocToTradeDate())
        assertNull("20261204".rocToTradeDate())
    }
}