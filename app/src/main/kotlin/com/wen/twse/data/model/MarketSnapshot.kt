package com.wen.twse.data.model


data class MarketSnapshot(
    val tradeDate: String?,
    val stocks: List<Stock>,
)
