package com.wen.twse.ui.list

import com.wen.twse.data.error.DataError
import com.wen.twse.ui.list.sort.SortOption

sealed interface StockListUiState {

    data object Loading : StockListUiState

    data class Error(val error: DataError) : StockListUiState

    data class NoResult(val query: String) : StockListUiState

    /**
     * 有資料可顯示。
     *
     * @property isRefreshing 下拉重新整理中，保留目前列表。
     * @property refreshError 重新整理失敗，以 Snackbar 提示一次後清除。
     */
    data class Content(
        val tradeDate: String?,
        val items: List<StockItem>,
        val sort: SortOption,
        val isRefreshing: Boolean = false,
        val refreshError: DataError? = null,
    ) : StockListUiState
}