package com.wen.twse.di

import com.wen.twse.data.repository.StockRepositoryImpl
import com.wen.twse.data.repository.StockRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStockRepository(repository: StockRepositoryImpl): StockRepository
}