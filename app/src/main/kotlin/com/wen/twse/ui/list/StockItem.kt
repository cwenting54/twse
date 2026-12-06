package com.wen.twse.ui.list

import com.wen.twse.data.model.Stock
import java.math.BigDecimal

data class StockItem(
    val code: String,
    val name: String,
    val closingPrice: String,
    val closingTrend: PriceTrend,
    val change: String,
    val changeTrend: PriceTrend,
    val tradeValue: String,
)

fun Stock.toStockItem(): StockItem {
    // 昨收 = 今日收盤價 - 漲跌價差
    val previousClose = if (closingPrice != null && change != null) closingPrice - change else null
    return StockItem(
        code = code,
        name = name,
        closingPrice = StockFormatter.price(closingPrice),
        closingTrend = PriceTrend.compare(closingPrice, monthlyAveragePrice),
        change = StockFormatter.change(change, previousClose),
        changeTrend = PriceTrend.compare(change, BigDecimal.ZERO),
        tradeValue = StockFormatter.amount(tradeValue),
    )
}