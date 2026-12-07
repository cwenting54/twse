package com.wen.twse.ui.list.sort

import com.wen.twse.data.model.Stock
import com.wen.twse.testing.stock
import org.junit.Assert.assertEquals
import org.junit.Test

class StockSortTest {

    private val stocks = listOf(
        stock("2330", tradeValue = 300),
        stock("1101", tradeValue = null),
        stock("2317", tradeValue = 100),
        stock("2454", tradeValue = 200),
    )

    @Test
    fun `descending puts largest first and null last`() {
        val sorted = stocks.sortedWith(SortOption(SortField.TRADE_VALUE, descending = true).comparator())

        assertEquals(listOf("2330", "2454", "2317", "1101"), sorted.codes())
    }

    @Test
    fun `ascending puts smallest first and null still last`() {
        val sorted = stocks.sortedWith(SortOption(SortField.TRADE_VALUE, descending = false).comparator())

        assertEquals(listOf("2317", "2454", "2330", "1101"), sorted.codes())
    }

    @Test
    fun `equal values are ordered by code in both directions`() {
        val tied = listOf(stock("2330", tradeValue = 100), stock("1101", tradeValue = 100))

        val descending = tied.sortedWith(SortOption(SortField.TRADE_VALUE, descending = true).comparator())
        val ascending = tied.sortedWith(SortOption(SortField.TRADE_VALUE, descending = false).comparator())

        assertEquals(listOf("1101", "2330"), descending.codes())
        assertEquals(listOf("1101", "2330"), ascending.codes())
    }

    @Test
    fun `change percent uses previous close and treats zero previous close as null`() {
        val stocks = listOf(
            stock("A", closingPrice = "110", change = "10"), // 10%
            stock("B", closingPrice = "20", change = "4"), // 25%
            stock("C", closingPrice = "5", change = "5"), // 昨收為 0
            stock("D", closingPrice = "50", change = null),
        )

        val sorted = stocks.sortedWith(SortOption(SortField.CHANGE_PERCENT, descending = true).comparator())

        assertEquals(listOf("B", "A", "C", "D"), sorted.codes())
    }

    private fun List<Stock>.codes() = map { it.code }
}