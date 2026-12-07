package com.wen.twse.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.wen.twse.data.model.MarketSnapshot
import com.wen.twse.data.repository.StockRepository
import com.wen.twse.testing.MainDispatcherRule
import com.wen.twse.testing.stock
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StockDetailViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<StockRepository>()

    @Before
    fun setUp() {
        coEvery { repository.getCachedMarketSnapshot() } returns MarketSnapshot(
            tradeDate = null,
            stocks = listOf(stock("2330", "台積電"), stock("2317", "鴻海")),
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `shows the stock matching the navigation argument`() = runTest {
        val viewModel = createViewModel(code = "2317")
        advanceUntilIdle()

        val content = viewModel.uiState.value as StockDetailUiState.Content
        assertEquals("2317", content.detail.code)
        assertEquals("鴻海", content.detail.name)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `unknown code shows NotFound`() = runTest {
        val viewModel = createViewModel(code = "9999")
        advanceUntilIdle()

        assertEquals(StockDetailUiState.NotFound("9999"), viewModel.uiState.value)
    }

    private fun createViewModel(code: String) =
        StockDetailViewModel(SavedStateHandle(mapOf(StockDetailViewModel.ARG_CODE to code)), repository)
}