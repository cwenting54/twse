package com.wen.twse.testing

import com.wen.twse.data.model.Stock

fun stock(
    code: String,
    name: String = "股票$code",
    closingPrice: String? = null,
    change: String? = null,
    monthlyAveragePrice: String? = null,
    tradeValue: Long? = null,
) = Stock(
    code = code,
    name = name,
    openingPrice = null,
    highestPrice = null,
    lowestPrice = null,
    closingPrice = closingPrice?.toBigDecimal(),
    change = change?.toBigDecimal(),
    monthlyAveragePrice = monthlyAveragePrice?.toBigDecimal(),
    tradeVolume = null,
    tradeValue = tradeValue,
    transaction = null,
    peRatio = null,
    dividendYield = null,
    pbRatio = null,
)