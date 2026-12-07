package com.wen.twse.testing

import com.wen.twse.data.model.MarketSnapshot
import com.wen.twse.data.model.Stock
import com.wen.twse.data.repository.StockRepository
import com.wen.twse.di.RepositoryModule
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeStockRepository @Inject constructor() : StockRepository {

    @Volatile var snapshot = MarketSnapshot(tradeDate = "2026/12/04", stocks = defaultStocks)

    /** 測錯誤畫面與重試。 */
    @Volatile var failuresBeforeSuccess = 0

    override suspend fun getMarketSnapshot(): MarketSnapshot {
        if (failuresBeforeSuccess > 0) {
            failuresBeforeSuccess--
            throw IOException("offline")
        }
        return snapshot
    }

    override suspend fun getCachedMarketSnapshot(): MarketSnapshot = snapshot

    companion object {
        val defaultStocks = listOf(
            stock("2330", "台積電", closingPrice = "1085", change = "15", tradeValue = 50_000_000_000),
            stock("2317", "鴻海", closingPrice = "210.5", change = "-2.5", tradeValue = 12_000_000_000),
            stock("2454", "聯發科", closingPrice = "1320", change = "0", tradeValue = 8_000_000_000),
            stock("1101", "台泥", closingPrice = "32.15", change = "0.1", tradeValue = 500_000_000),
        )

        private fun stock(code: String, name: String, closingPrice: String, change: String, tradeValue: Long) =
            Stock(
                code = code,
                name = name,
                openingPrice = closingPrice.toBigDecimal(),
                highestPrice = closingPrice.toBigDecimal(),
                lowestPrice = closingPrice.toBigDecimal(),
                closingPrice = closingPrice.toBigDecimal(),
                change = change.toBigDecimal(),
                monthlyAveragePrice = null,
                tradeVolume = 1_000_000,
                tradeValue = tradeValue,
                transaction = 1_000,
                peRatio = null,
                dividendYield = null,
                pbRatio = null,
            )
    }
}

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryModule::class])
abstract class FakeRepositoryModule {

    @Binds
    abstract fun bindStockRepository(repository: FakeStockRepository): StockRepository
}