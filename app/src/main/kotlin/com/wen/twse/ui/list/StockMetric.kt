package com.wen.twse.ui.list

import androidx.annotation.StringRes
import com.wen.twse.R
import com.wen.twse.data.model.Stock
import com.wen.twse.ui.list.sort.SortField

/** 列表每列名稱下方顯示的欄位。 */
enum class StockMetric(@StringRes val label: Int) {
    TRADE_VALUE(R.string.sort_field_trade_value),
    TRADE_VOLUME(R.string.sort_field_trade_volume),
    DIVIDEND_YIELD(R.string.sort_field_dividend_yield),
    PE_RATIO(R.string.sort_field_pe_ratio),
}

/** 代號、收盤價、漲跌幅本來就顯示在列上，這三種排序仍顯示成交金額。 */
val SortField.metric: StockMetric
    get() =
        when (this) {
            SortField.TRADE_VOLUME -> StockMetric.TRADE_VOLUME
            SortField.DIVIDEND_YIELD -> StockMetric.DIVIDEND_YIELD
            SortField.PE_RATIO -> StockMetric.PE_RATIO
            SortField.TRADE_VALUE,
            SortField.CHANGE_PERCENT,
            SortField.CLOSING_PRICE,
            SortField.CODE -> StockMetric.TRADE_VALUE
        }

fun Stock.metricValue(metric: StockMetric): String =
    when (metric) {
        StockMetric.TRADE_VALUE -> StockFormatter.amount(tradeValue)
        StockMetric.TRADE_VOLUME -> StockFormatter.lots(tradeVolume)
        StockMetric.DIVIDEND_YIELD -> StockFormatter.percent(dividendYield)
        StockMetric.PE_RATIO -> StockFormatter.ratio(peRatio)
    }