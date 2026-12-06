package com.wen.twse.data.mapper

import com.wen.twse.data.model.Stock
import com.wen.twse.data.remote.model.StockDayAvgDto
import com.wen.twse.data.remote.model.StockDayDto
import com.wen.twse.data.remote.model.StockValuationDto
import java.math.BigDecimal

/** 以日成交資訊為主體，依股票代號補上月平均價與本益比資料。 */
fun mergeStocks(
    days: List<StockDayDto>,
    averages: List<StockDayAvgDto>,
    valuations: List<StockValuationDto>,
): List<Stock> {
    val averageByCode = averages.associateBy { it.code }
    val valuationByCode = valuations.associateBy { it.code }
    return days.map { day -> day.toStock(averageByCode[day.code], valuationByCode[day.code]) }
}

private fun StockDayDto.toStock(average: StockDayAvgDto?, valuation: StockValuationDto?) =
    Stock(
        code = code,
        name = name.orEmpty(),
        openingPrice = openingPrice.toDecimalOrNull(),
        highestPrice = highestPrice.toDecimalOrNull(),
        lowestPrice = lowestPrice.toDecimalOrNull(),
        closingPrice = closingPrice.toDecimalOrNull(),
        change = change.toDecimalOrNull(),
        monthlyAveragePrice = average?.monthlyAveragePrice.toDecimalOrNull(),
        tradeVolume = tradeVolume.toLongOrNullSafe(),
        tradeValue = tradeValue.toLongOrNullSafe(),
        transaction = transaction.toLongOrNullSafe(),
        peRatio = valuation?.peRatio.toDecimalOrNull(),
        dividendYield = valuation?.dividendYield.toDecimalOrNull(),
        pbRatio = valuation?.pbRatio.toDecimalOrNull(),
    )

internal fun String?.toDecimalOrNull(): BigDecimal? = this?.normalizeNumber()?.toBigDecimalOrNull()

internal fun String?.toLongOrNullSafe(): Long? = this?.normalizeNumber()?.toLongOrNull()

private fun String.normalizeNumber(): String? = trim().replace(",", "").ifEmpty { null }

/** API 日期由民國年轉成西元 yyyy/MM/dd；格式不符時回傳 null。 */
internal fun String?.rocToTradeDate(): String? {
    val raw = this?.trim() ?: return null
    if (raw.length != 7 || raw.any { !it.isDigit() }) return null
    val year = raw.substring(0, 3).toInt() + ROC_YEAR_OFFSET
    return "$year/${raw.substring(3, 5)}/${raw.substring(5, 7)}"
}

private const val ROC_YEAR_OFFSET = 1911