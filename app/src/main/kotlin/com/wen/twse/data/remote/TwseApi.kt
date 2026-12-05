package com.wen.twse.data.remote

import com.wen.twse.data.remote.model.StockDayAvgDto
import com.wen.twse.data.remote.model.StockDayDto
import com.wen.twse.data.remote.model.StockValuationDto
import retrofit2.http.GET

interface TwseApi {

    /**
     * BWIBBU_ALL: 上市個股日本益比、殖利率及股價淨值比
     */
    @GET("exchangeReport/BWIBBU_ALL")
    suspend fun getStockValuation(): List<StockValuationDto>

    /**
     * STOCK_DAY_AVG_ALL: 上市個股日收盤價及月平均價。
     * */
    @GET("exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getStockDayAverages(): List<StockDayAvgDto>


    /**
     * STOCK_DAY_ALL: 上市個股日成交資訊。
     * */
    @GET("exchangeReport/STOCK_DAY_ALL")
    suspend fun getStockDays(): List<StockDayDto>
}
