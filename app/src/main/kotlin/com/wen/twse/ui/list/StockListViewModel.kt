package com.wen.twse.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wen.twse.data.error.toDataError
import com.wen.twse.data.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class StockListViewModel @Inject constructor(private val repository: StockRepository) : ViewModel() {

    private val loadState = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    private val query = MutableStateFlow("")

    val uiState: StateFlow<StockListUiState> =
        combine(loadState, query, ::applyQuery)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StockListUiState.Loading)

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return

        val previous = loadState.value as? StockListUiState.Content
        loadState.value = previous?.copy(isRefreshing = true, refreshError = null) ?: StockListUiState.Loading

        loadJob = viewModelScope.launch {
            loadState.value =
                try {
                    val snapshot = repository.getMarketSnapshot()
                    StockListUiState.Content(
                        tradeDate = snapshot.tradeDate,
                        items = snapshot.stocks.sortedByDescending { it.tradeValue }.map { it.toStockItem() },
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val error = e.toDataError()
                    previous?.copy(isRefreshing = false, refreshError = error) ?: StockListUiState.Error(error)
                }
        }
    }

    fun onQueryChange(text: String) {
        query.value = text.trim()
    }

    fun onRefreshErrorShown() {
        loadState.update { state ->
            if (state is StockListUiState.Content) state.copy(refreshError = null) else state
        }
    }

    private fun applyQuery(state: StockListUiState, query: String): StockListUiState {
        if (state !is StockListUiState.Content || query.isEmpty()) return state
        val matched = state.items.filter { it.matches(query) }
        return if (matched.isEmpty()) StockListUiState.NoResult(query) else state.copy(items = matched)
    }
}

private fun StockItem.matches(query: String): Boolean =
    code.startsWith(query, ignoreCase = true) || name.contains(query, ignoreCase = true)
