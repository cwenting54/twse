package com.wen.twse.data.model

import java.math.BigDecimal

data class Stock(
    val code: String,
    val name: String,
    val openingPrice: BigDecimal?,
    val highestPrice: BigDecimal?,
    val lowestPrice: BigDecimal?,
    val closingPrice: BigDecimal?,
    val change: BigDecimal?,
    val monthlyAveragePrice: BigDecimal?,
    val tradeVolume: Long?,
    val tradeValue: Long?,
    val transaction: Long?,
    val peRatio: BigDecimal?,
    val dividendYield: BigDecimal?,
    val pbRatio: BigDecimal?,
)
