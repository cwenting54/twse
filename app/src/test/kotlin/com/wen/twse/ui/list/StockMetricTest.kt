package com.wen.twse.ui.list

import com.wen.twse.data.model.Stock
import com.wen.twse.ui.list.sort.SortField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class StockMetricTest {

    private val tsmc = Stock(
        code = "2330",
        name = "台積電",
        openingPrice = null,
        highestPrice = null,
        lowestPrice = null,
        closingPrice = "1085".toBigDecimal(),
        change = "15".toBigDecimal(),
        monthlyAveragePrice = null,
        tradeVolume = 31_234_567,
        tradeValue = 66_440_000_000,
        transaction = null,
        peRatio = "24.56".toBigDecimal(),
        dividendYield = "1.66".toBigDecimal(),
        pbRatio = null,
    )

    @Test
    fun `fields already shown in the row fall back to trade value`() {
        assertEquals(StockMetric.TRADE_VALUE, SortField.TRADE_VALUE.metric)
        assertEquals(StockMetric.TRADE_VALUE, SortField.CHANGE_PERCENT.metric)
        assertEquals(StockMetric.TRADE_VALUE, SortField.CLOSING_PRICE.metric)
        assertEquals(StockMetric.TRADE_VALUE, SortField.CODE.metric)
        assertEquals(StockMetric.TRADE_VOLUME, SortField.TRADE_VOLUME.metric)
        assertEquals(StockMetric.DIVIDEND_YIELD, SortField.DIVIDEND_YIELD.metric)
        assertEquals(StockMetric.PE_RATIO, SortField.PE_RATIO.metric)
    }

    @Test
    fun `items are prepared for every metric`() {
        val items = tsmc.toStockItems()

        assertEquals("664.4 億", items.getValue(StockMetric.TRADE_VALUE).metricValue)
        assertEquals("31,235 張", items.getValue(StockMetric.TRADE_VOLUME).metricValue)
        assertEquals("1.66%", items.getValue(StockMetric.DIVIDEND_YIELD).metricValue)
        assertEquals("24.56", items.getValue(StockMetric.PE_RATIO).metricValue)
        StockMetric.entries.forEach { assertEquals(it, items.getValue(it).metric) }
        assertSame(items.getValue(StockMetric.TRADE_VALUE).closingPrice, items.getValue(StockMetric.PE_RATIO).closingPrice)
    }

    @Test
    fun `missing values use placeholder`() {
        val items = tsmc.copy(tradeVolume = null, peRatio = null, dividendYield = null).toStockItems()

        assertEquals("--", items.getValue(StockMetric.TRADE_VOLUME).metricValue)
        assertEquals("--", items.getValue(StockMetric.DIVIDEND_YIELD).metricValue)
        assertEquals("--", items.getValue(StockMetric.PE_RATIO).metricValue)
    }
}