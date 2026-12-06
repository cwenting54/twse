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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class StockListViewModel @Inject constructor(private val repository: StockRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    val uiState: StateFlow<StockListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return

        val previous = _uiState.value as? StockListUiState.Content
        _uiState.value = previous?.copy(isRefreshing = true, refreshError = null) ?: StockListUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value =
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

    fun onRefreshErrorShown() {
        _uiState.update { state ->
            if (state is StockListUiState.Content) state.copy(refreshError = null) else state
        }
    }
}