package com.wen.twse.ui.list

import com.wen.twse.testing.stock
import org.junit.Assert.assertEquals
import org.junit.Test

class StockItemTest {

    @Test
    fun `change chip trend follows change sign`() {
        assertEquals(PriceTrend.UP, stock("1", closingPrice = "100", change = "1.5").toStockItem().changeTrend)
        assertEquals(PriceTrend.DOWN, stock("2", closingPrice = "100", change = "-0.5").toStockItem().changeTrend)
        assertEquals(PriceTrend.FLAT, stock("3", closingPrice = "100", change = "0.00").toStockItem().changeTrend)
        assertEquals(PriceTrend.NONE, stock("4", closingPrice = "100").toStockItem().changeTrend)
    }

    @Test
    fun `closing price compared with monthly average decides closing trend`() {
        assertEquals(PriceTrend.UP, stock("1", closingPrice = "100", monthlyAveragePrice = "95").toStockItem().closingTrend)
        assertEquals(PriceTrend.DOWN, stock("2", closingPrice = "90", monthlyAveragePrice = "95").toStockItem().closingTrend)
        assertEquals(PriceTrend.FLAT, stock("3", closingPrice = "95.00", monthlyAveragePrice = "95").toStockItem().closingTrend)
        assertEquals(PriceTrend.NONE, stock("4", closingPrice = "100").toStockItem().closingTrend)
    }
}