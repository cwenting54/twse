package com.wen.twse.ui.detail

import com.wen.twse.data.error.DataError

sealed interface StockDetailUiState {

    data object Loading : StockDetailUiState

    data class Error(val error: DataError) : StockDetailUiState

    data class NotFound(val code: String) : StockDetailUiState

    data class Content(val detail: StockDetail) : StockDetailUiState
}