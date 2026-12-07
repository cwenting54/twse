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
    val metric: StockMetric,
    val metricValue: String,
)

fun Stock.toStockItem(
    metric: StockMetric = StockMetric.TRADE_VALUE
): StockItem {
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
        metric = metric,
        metricValue = metricValue(metric),
    )
}

fun Stock.toStockItems(): Map<StockMetric, StockItem> {
    val item = toStockItem()
    return StockMetric.entries.associateWith { metric ->
        if (metric == item.metric) item else item.copy(metric = metric, metricValue = metricValue(metric))
    }
}