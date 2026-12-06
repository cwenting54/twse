package com.wen.twse.ui.list.sort

import androidx.annotation.StringRes
import com.wen.twse.R
import com.wen.twse.data.model.Stock
import java.math.BigDecimal
import java.math.RoundingMode

enum class SortField(@StringRes val label: Int) {
    TRADE_VALUE(R.string.sort_field_trade_value),
    TRADE_VOLUME(R.string.sort_field_trade_volume),
    CHANGE_PERCENT(R.string.sort_field_change_percent),
    CLOSING_PRICE(R.string.sort_field_closing_price),
    DIVIDEND_YIELD(R.string.sort_field_dividend_yield),
    PE_RATIO(R.string.sort_field_pe_ratio),
    CODE(R.string.sort_field_code),
}

data class SortOption(
    val field: SortField = SortField.TRADE_VALUE,
    val descending: Boolean = true,
)

fun SortOption.comparator(): Comparator<Stock> {
    val byField =
        when (field) {
            SortField.TRADE_VALUE -> by { it.tradeValue }
            SortField.TRADE_VOLUME -> by { it.tradeVolume }
            SortField.CHANGE_PERCENT -> by { it.changeRate() }
            SortField.CLOSING_PRICE -> by { it.closingPrice }
            SortField.DIVIDEND_YIELD -> by { it.dividendYield }
            SortField.PE_RATIO -> by { it.peRatio }
            SortField.CODE -> by { it.code }
        }
    return byField.thenBy { it.code }
}

private fun <T : Comparable<T>> SortOption.by(selector: (Stock) -> T?): Comparator<Stock> {
    val order: Comparator<T> = if (descending) reverseOrder() else naturalOrder()
    return compareBy(nullsLast(order), selector)
}

/** 漲跌幅 = 漲跌價差 / 昨收，昨收 = 收盤價 - 漲跌價差。 */
private fun Stock.changeRate(): BigDecimal? {
    val change = change ?: return null
    val previousClose = (closingPrice ?: return null) - change
    if (previousClose.signum() == 0) return null
    return change.divide(previousClose, 8, RoundingMode.HALF_UP)
}