package com.wen.twse.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** BWIBBU_ALL：上市個股日本益比、殖利率及股價淨值比。 */
@Serializable
data class StockValuationDto(
    @SerialName("Date") val date: String? = null,
    @SerialName("Code") val code: String? = null,
    @SerialName("Name") val name: String? = null,
    @SerialName("PEratio") val peRatio: String? = null,
    @SerialName("DividendYield") val dividendYield: String? = null,
    @SerialName("PBratio") val pbRatio: String? = null,
)
