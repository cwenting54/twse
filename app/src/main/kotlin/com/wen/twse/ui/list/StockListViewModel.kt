package com.wen.twse.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wen.twse.data.error.DataError
import com.wen.twse.data.error.toDataError
import com.wen.twse.data.model.Stock
import com.wen.twse.data.repository.StockRepository
import com.wen.twse.ui.list.sort.SortField
import com.wen.twse.ui.list.sort.SortOption
import com.wen.twse.ui.list.sort.comparator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class StockListViewModel @Inject constructor(private val repository: StockRepository) : ViewModel() {

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val query = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption())
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    val uiState: StateFlow<StockListUiState> =
        combine(loadState, query, _sortOption, ::toUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StockListUiState.Loading)

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return

        val previous = loadState.value as? LoadState.Loaded
        loadState.value = previous?.copy(isRefreshing = true, refreshError = null) ?: LoadState.Loading

        loadJob = viewModelScope.launch {
            loadState.value =
                try {
                    val snapshot = repository.getMarketSnapshot()
                    LoadState.Loaded(
                        tradeDate = snapshot.tradeDate,
                        rows = snapshot.stocks.map { StockRow(it, it.toStockItems()) },
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val error = e.toDataError()
                    previous?.copy(isRefreshing = false, refreshError = error) ?: LoadState.Failed(error)
                }
        }
    }

    fun onQueryChange(text: String) {
        query.value = text.trim()
    }

    fun onSortFieldChange(field: SortField) {
        _sortOption.update { it.copy(field = field) }
    }

    fun onSortDirectionToggle() {
        _sortOption.update { it.copy(descending = !it.descending) }
    }

    fun onRefreshErrorShown() {
        loadState.update { state ->
            if (state is LoadState.Loaded) state.copy(refreshError = null) else state
        }
    }

    private fun toUiState(load: LoadState, query: String, sort: SortOption): StockListUiState =
        when (load) {
            LoadState.Loading -> StockListUiState.Loading
            is LoadState.Failed -> StockListUiState.Error(load.error)
            is LoadState.Loaded -> {
                val matched = load.rows.filter { it.stock.matches(query) }
                if (matched.isEmpty() && query.isNotEmpty()) {
                    StockListUiState.NoResult(query)
                } else {
                    val comparator = sort.comparator()
                    val metric = sort.field.metric
                    StockListUiState.Content(
                        tradeDate = load.tradeDate,
                        items = matched.sortedWith(compareBy(comparator) { it.stock })
                            .map { it.items.getValue(metric) },
                        sort = sort,
                        isRefreshing = load.isRefreshing,
                        refreshError = load.refreshError,
                    )
                }
            }
        }

    private data class StockRow(val stock: Stock, val items: Map<StockMetric, StockItem>)

    private sealed interface LoadState {
        data object Loading : LoadState

        data class Failed(val error: DataError) : LoadState

        data class Loaded(
            val tradeDate: String?,
            val rows: List<StockRow>,
            val isRefreshing: Boolean = false,
            val refreshError: DataError? = null,
        ) : LoadState
    }
}

private fun Stock.matches(query: String): Boolean =
    code.startsWith(query, ignoreCase = true) || name.contains(query, ignoreCase = true)