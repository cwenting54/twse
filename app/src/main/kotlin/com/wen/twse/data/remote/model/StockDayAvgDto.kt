package com.wen.twse.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** STOCK_DAY_AVG_ALL：上市個股日收盤價及月平均價。 */
@Serializable
data class StockDayAvgDto(
    @SerialName("Date") val date: String? = null,
    @SerialName("Code") val code: String,
    @SerialName("Name") val name: String? = null,
    @SerialName("ClosingPrice") val closingPrice: String? = null,
    @SerialName("MonthlyAveragePrice") val monthlyAveragePrice: String? = null,
)
