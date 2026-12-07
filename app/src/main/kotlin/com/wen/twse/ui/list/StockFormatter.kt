package com.wen.twse.ui.list

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

object StockFormatter {

    private const val PLACEHOLDER = "--"
    private const val TEN_THOUSAND = 10_000.0
    private const val HUNDRED_MILLION = 100_000_000.0
    private const val SHARES_PER_LOT = 1_000.0
    private val HUNDRED = BigDecimal(100)

    fun price(value: BigDecimal?): String = value?.let { "%,.2f".format(Locale.US, it) } ?: PLACEHOLDER

    fun change(change: BigDecimal?, previousClose: BigDecimal?): String {
        if (change == null) return PLACEHOLDER
        val arrow =
            when (change.signum()) {
                1 -> "▲ "
                -1 -> "▼ "
                else -> ""
            }
        val amount = "%,.2f".format(Locale.US, change.abs())
        if (previousClose == null || previousClose.signum() == 0) return arrow + amount

        val percent = change.multiply(HUNDRED).divide(previousClose, 2, RoundingMode.HALF_UP)
        val sign = if (percent.signum() > 0) "+" else ""
        return "$arrow$amount  $sign${"%.2f".format(Locale.US, percent)}%"
    }

    fun amount(value: Long?): String =
        when {
            value == null -> PLACEHOLDER
            value >= HUNDRED_MILLION -> "%,.1f 億".format(Locale.US, value / HUNDRED_MILLION)
            value >= TEN_THOUSAND -> "%,.0f 萬".format(Locale.US, value / TEN_THOUSAND)
            else -> "%,d".format(Locale.US, value)
        }


    fun count(value: Long?): String = value?.let { "%,d".format(Locale.US, it) } ?: PLACEHOLDER

    fun ratio(value: BigDecimal?): String = value?.let { "%.2f".format(Locale.US, it) } ?: PLACEHOLDER

    fun percent(value: BigDecimal?): String = value?.let { "%.2f%%".format(Locale.US, it) } ?: PLACEHOLDER

    /** 成交股數換算成張 */
    fun lots(shares: Long?): String = shares?.let { "%,.0f 張".format(Locale.US, it / SHARES_PER_LOT) } ?: PLACEHOLDER
}