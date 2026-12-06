package com.wen.twse.data.repository

import com.wen.twse.data.mapper.mergeStocks
import com.wen.twse.data.mapper.rocToTradeDate
import com.wen.twse.data.model.MarketSnapshot
import com.wen.twse.data.remote.TwseApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val api: TwseApi
) : StockRepository {

    @Volatile
    private var cachedSnapshot: MarketSnapshot? = null

    override suspend fun getMarketSnapshot(): MarketSnapshot = coroutineScope {
        val days = async { api.getStockDays() }
        val averages = async { api.getStockDayAverages() }
        val valuations = async { api.getStockValuation() }

        val dayList = days.await()
        MarketSnapshot(
            tradeDate = dayList.firstOrNull()?.date.rocToTradeDate(),
            stocks = mergeStocks(dayList, averages.await(), valuations.await()),
        ).also {
            cachedSnapshot = it
        }
    }

    override suspend fun getCachedMarketSnapshot(): MarketSnapshot =
        cachedSnapshot ?: getMarketSnapshot()
}