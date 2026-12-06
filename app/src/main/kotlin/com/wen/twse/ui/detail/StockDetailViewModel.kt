package com.wen.twse.ui.detail

import androidx.lifecycle.SavedStateHandle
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
import kotlinx.coroutines.launch

@HiltViewModel
class StockDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: StockRepository,
) : ViewModel() {

    private val code: String = checkNotNull(savedStateHandle[ARG_CODE])

    private val _uiState = MutableStateFlow<StockDetailUiState>(StockDetailUiState.Loading)
    val uiState: StateFlow<StockDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return

        _uiState.value = StockDetailUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value =
                try {
                    val snapshot = repository.getCachedMarketSnapshot()
                    val stock = snapshot.stocks.find { it.code == code }
                    if (stock == null) {
                        StockDetailUiState.NotFound(code)
                    } else {
                        StockDetailUiState.Content(stock.toStockDetail())
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    StockDetailUiState.Error(e.toDataError())
                }
        }
    }

    companion object {
        const val ARG_CODE = "code"
    }
}