package com.wen.twse.data.repository

import com.wen.twse.data.model.MarketSnapshot

interface StockRepository {
    suspend fun getMarketSnapshot(): MarketSnapshot

    suspend fun getCachedMarketSnapshot(): MarketSnapshot
}