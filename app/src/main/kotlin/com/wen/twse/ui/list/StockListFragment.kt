package com.wen.twse.ui.list

import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.snackbar.Snackbar
import com.wen.twse.R
import com.wen.twse.data.error.DataError
import com.wen.twse.databinding.FragmentStockListBinding
import com.wen.twse.ui.common.toErrorContent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StockListFragment : Fragment(R.layout.fragment_stock_list) {

    private val viewModel: StockListViewModel by viewModels()

    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!

    private val adapter = StockAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStockListBinding.bind(view)

        setupList()
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        binding.retryButton.setOnClickListener { viewModel.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    override fun onDestroyView() {
        binding.stockList.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun setupList() {
        binding.stockList.adapter = adapter
        val divider = MaterialDividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
        divider.isLastItemDecorated = false
        binding.stockList.addItemDecoration(divider)
    }

    private fun render(state: StockListUiState) {
        val content = state as? StockListUiState.Content
        adapter.submitList(content?.items.orEmpty())

        binding.toolbar.subtitle = content?.tradeDate?.let { getString(R.string.stock_trade_date, it) }
        binding.summaryBar.isVisible = content != null
        binding.loadingIndicator.isVisible = state is StockListUiState.Loading
        binding.swipeRefresh.isEnabled = state !is StockListUiState.Loading
        binding.swipeRefresh.isRefreshing = content?.isRefreshing == true
        binding.statusView.isVisible = state is StockListUiState.Error || state is StockListUiState.NoResult

        when (state) {
            StockListUiState.Loading -> Unit
            is StockListUiState.Error -> showError(state.error)
            is StockListUiState.NoResult -> showNoResult(state.query)
            is StockListUiState.Content -> {
                binding.countText.text = getString(R.string.stock_count, state.items.size)
                state.refreshError?.let(::showRefreshError)
            }
        }
    }

    private fun showError(error: DataError) {
        val content = error.toErrorContent()
        showStatus(content.icon, getString(content.title), getString(content.message), showRetry = true)
    }

    private fun showNoResult(query: String) {
        showStatus(
            icon = R.drawable.ic_search_off,
            title = getString(R.string.search_no_result_title, query),
            message = getString(R.string.search_no_result_message),
            showRetry = false,
        )
    }

    private fun showStatus(@DrawableRes icon: Int, title: String, message: String, showRetry: Boolean) {
        binding.statusIcon.setImageResource(icon)
        binding.statusTitle.text = title
        binding.statusMessage.text = message
        binding.retryButton.isVisible = showRetry
    }

    private fun showRefreshError(error: DataError) {
        val title = getString(error.toErrorContent().title)
        Snackbar.make(binding.root, getString(R.string.refresh_failed, title), Snackbar.LENGTH_LONG)
            .setAction(R.string.retry) { viewModel.refresh() }
            .show()
        viewModel.onRefreshErrorShown()
    }
}