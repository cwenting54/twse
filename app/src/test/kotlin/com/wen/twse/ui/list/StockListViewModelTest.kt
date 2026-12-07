package com.wen.twse.ui.list

import com.wen.twse.data.error.DataError
import com.wen.twse.data.model.MarketSnapshot
import com.wen.twse.data.repository.StockRepository
import com.wen.twse.testing.MainDispatcherRule
import com.wen.twse.testing.stock
import com.wen.twse.ui.list.sort.SortField
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StockListViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<StockRepository>()

    private val snapshot = MarketSnapshot(
        tradeDate = "2026/12/04",
        stocks = listOf(
            stock("2330", "台積電", tradeValue = 500),
            stock("2317", "鴻海", tradeValue = 300),
            stock("1232", "大統益", tradeValue = 100),
            stock("4137", "麗豐-KY", tradeValue = 200),
        ),
    )

    @Test
    fun `initial load goes from Loading to Content sorted by trade value`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot
        val viewModel = createViewModel()

        assertEquals(StockListUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        val content = viewModel.uiState.value as StockListUiState.Content
        assertEquals("2026/12/04", content.tradeDate)
        assertEquals(listOf("2330", "2317", "4137", "1232"), content.codes())
    }

    @Test
    fun `first load failure shows Error`() = runTest {
        coEvery { repository.getMarketSnapshot() } throws IOException()
        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(StockListUiState.Error(DataError.NETWORK), viewModel.uiState.value)
    }

    @Test
    fun `refresh failure keeps existing content and reports refreshError once`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot andThenThrows IOException()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()

        val content = viewModel.uiState.value as StockListUiState.Content
        assertEquals(4, content.items.size)
        assertEquals(false, content.isRefreshing)
        assertEquals(DataError.NETWORK, content.refreshError)

        viewModel.onRefreshErrorShown()
        advanceUntilIdle()

        assertNull((viewModel.uiState.value as StockListUiState.Content).refreshError)
    }

    @Test
    fun `search matches code prefix or name ignoring case`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange(" 23 ")
        advanceUntilIdle()
        assertEquals(listOf("2330", "2317"), viewModel.uiState.value.codes())

        viewModel.onQueryChange("鴻")
        advanceUntilIdle()
        assertEquals(listOf("2317"), viewModel.uiState.value.codes())

        viewModel.onQueryChange("ky")
        advanceUntilIdle()
        assertEquals(listOf("4137"), viewModel.uiState.value.codes())
    }

    @Test
    fun `search without match shows NoResult`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("9999")
        advanceUntilIdle()

        assertEquals(StockListUiState.NoResult("9999"), viewModel.uiState.value)
    }

    @Test
    fun `changing sort field and direction reorders items`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onSortFieldChange(SortField.CODE)
        viewModel.onSortDirectionToggle()
        advanceUntilIdle()

        val content = viewModel.uiState.value as StockListUiState.Content
        assertEquals(SortField.CODE, content.sort.field)
        assertEquals(false, content.sort.descending)
        assertEquals(listOf("1232", "2317", "2330", "4137"), content.codes())
    }

    @Test
    fun `second line follows sort field`() = runTest {
        coEvery { repository.getMarketSnapshot() } returns snapshot
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(StockMetric.TRADE_VALUE, viewModel.uiState.value.metrics().single())

        viewModel.onSortFieldChange(SortField.PE_RATIO)
        advanceUntilIdle()
        val content = viewModel.uiState.value as StockListUiState.Content
        assertEquals(StockMetric.PE_RATIO, content.metrics().single())
        assertEquals("--", content.items.first().metricValue)

        viewModel.onSortFieldChange(SortField.CODE)
        advanceUntilIdle()
        assertEquals(StockMetric.TRADE_VALUE, viewModel.uiState.value.metrics().single())
    }

    private fun TestScope.createViewModel(): StockListViewModel =
        StockListViewModel(repository).also { viewModel ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        }

    private fun StockListUiState.codes() = (this as StockListUiState.Content).items.map { it.code }

    private fun StockListUiState.metrics() = (this as StockListUiState.Content).items.map { it.metric }.distinct()
}