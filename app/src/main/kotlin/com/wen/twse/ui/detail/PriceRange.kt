package com.wen.twse.ui.detail

import java.math.BigDecimal
import java.math.RoundingMode

data class PriceRange(
    val low: BigDecimal,
    val high: BigDecimal,
    val close: BigDecimal,
    val open: BigDecimal?,
    val average: BigDecimal?,
    val previousClose: BigDecimal?,
) {

    /** 價格落在當日區間的位置，0 為最低價、1 為最高價。 */
    fun positionOf(price: BigDecimal): Float {
        val span = high - low
        if (span.signum() <= 0) return 0.5f
        return ((price - low).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    /** 收盤價相對月均價的差距（%），正數代表高於月均價。 */
    val averageDiffPercent: BigDecimal?
        get() = average?.let { percentOf(close - it, it) }

    /** 振幅 = (最高價 - 最低價) / 昨收（%）。 */
    val amplitudePercent: BigDecimal?
        get() = previousClose?.let { percentOf(high - low, it) }

    private fun percentOf(value: BigDecimal, base: BigDecimal): BigDecimal? {
        if (base.signum() == 0) return null
        return value.multiply(HUNDRED).divide(base, 2, RoundingMode.HALF_UP)
    }

    private companion object {
        val HUNDRED = BigDecimal(100)
    }
}