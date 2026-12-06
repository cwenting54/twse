package com.wen.twse.ui.detail

import com.wen.twse.data.model.Stock
import com.wen.twse.ui.list.PriceTrend
import com.wen.twse.ui.list.StockFormatter
import java.math.BigDecimal

data class StockDetail(
    val code: String,
    val name: String,
    val closingPrice: String,
    val change: String,
    val trend: PriceTrend,
    val priceRange: PriceRange?,
    val openingPrice: String,
    val highestPrice: String,
    val lowestPrice: String,
    val monthlyAveragePrice: String,
    val tradeVolume: String,
    val transaction: String,
    val tradeValue: String,
    val peRatio: String,
    val dividendYield: String,
    val pbRatio: String,
)

fun Stock.toStockDetail(): StockDetail {
    // 昨收 = 今日收盤價 - 漲跌價差
    val previousClose = if (closingPrice != null && change != null) closingPrice - change else null
    return StockDetail(
        code = code,
        name = name,
        closingPrice = StockFormatter.price(closingPrice),
        change = StockFormatter.change(change, previousClose),
        trend = PriceTrend.compare(change, BigDecimal.ZERO),
        priceRange = toPriceRange(previousClose),
        openingPrice = StockFormatter.price(openingPrice),
        highestPrice = StockFormatter.price(highestPrice),
        lowestPrice = StockFormatter.price(lowestPrice),
        monthlyAveragePrice = StockFormatter.price(monthlyAveragePrice),
        tradeVolume = StockFormatter.count(tradeVolume),
        transaction = StockFormatter.count(transaction),
        tradeValue = StockFormatter.amount(tradeValue),
        peRatio = StockFormatter.ratio(peRatio),
        dividendYield = StockFormatter.percent(dividendYield),
        pbRatio = StockFormatter.ratio(pbRatio),
    )
}

/** 當天沒有成交時沒有高低價，不顯示價格區間。 */
private fun Stock.toPriceRange(previousClose: BigDecimal?): PriceRange? {
    val low = lowestPrice ?: return null
    val high = highestPrice ?: return null
    val close = closingPrice ?: return null
    return PriceRange(
        low = low,
        high = high,
        close = close,
        open = openingPrice,
        average = monthlyAveragePrice,
        previousClose = previousClose,
    )
}