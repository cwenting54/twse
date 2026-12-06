package com.wen.twse.ui.list

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.OnBackPressedCallback
import androidx.annotation.DrawableRes
import androidx.core.os.bundleOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.snackbar.Snackbar
import com.wen.twse.R
import com.wen.twse.data.error.DataError
import com.wen.twse.databinding.FragmentStockListBinding
import com.wen.twse.ui.common.toErrorContent
import com.wen.twse.ui.detail.StockDetailViewModel
import com.wen.twse.ui.list.sort.SortBottomSheet
import com.wen.twse.ui.list.sort.SortOption
import com.wen.twse.ui.settings.ThemeModeDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StockListFragment : Fragment(R.layout.fragment_stock_list) {

    private val viewModel: StockListViewModel by viewModels()

    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!

    private val adapter = StockAdapter(::openDetail)

    /** 搜尋文字改變後，列表更新完成時捲回最上方。 */
    private var scrollToTopOnUpdate = false
    private var lastSort: SortOption? = null

    private var lastQuery = ""

    /** 進詳情頁再返回時，記住搜尋列是否開啟 */
    private var isSearchOpen = false

    private val closeSearchOnBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = closeSearch()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isSearchOpen = savedInstanceState?.getBoolean(KEY_SEARCH_OPEN) == true
        lastQuery = savedInstanceState?.getString(KEY_LAST_QUERY).orEmpty()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStockListBinding.bind(view)

        setupList()
        setupSearch()
        binding.sortFieldButton.setOnClickListener { showSortSheet() }
        binding.sortDirectionButton.setOnClickListener { viewModel.onSortDirectionToggle() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        binding.retryButton.setOnClickListener { viewModel.refresh() }

        if (isSearchOpen) {
            showSearchBar(true)
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SEARCH_OPEN, isSearchOpen)
        outState.putString(KEY_LAST_QUERY, lastQuery)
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

    private fun setupSearch() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, closeSearchOnBack)

        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_search -> {
                    openSearch()
                    true
                }
                R.id.action_theme -> {
                    showThemeDialog()
                    true
                }
                else -> false
            }
        }
        binding.searchBackButton.setOnClickListener { closeSearch() }
        binding.searchClearButton.setOnClickListener { binding.searchInput.text = null }
        binding.searchInput.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            binding.searchClearButton.isVisible = query.isNotEmpty()
            if (query == lastQuery) return@doAfterTextChanged
            lastQuery = query
            scrollToTopOnUpdate = true
            viewModel.onQueryChange(query)
        }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    private fun openSearch() {
        showSearchBar(true)
        binding.searchInput.requestFocus()
        WindowCompat.getInsetsController(requireActivity().window, binding.searchInput)
            .show(WindowInsetsCompat.Type.ime())
    }

    private fun closeSearch() {
        hideKeyboard()
        binding.searchInput.text = null
        showSearchBar(false)
    }

    private fun openDetail(item: StockItem) {
        val navController = findNavController()
        if (navController.currentDestination?.id != R.id.stockListFragment) return
        hideKeyboard()
        navController.navigate(R.id.action_list_to_detail, bundleOf(StockDetailViewModel.ARG_CODE to item.code))
    }


    private fun showSearchBar(show: Boolean) {
        isSearchOpen = show
        binding.toolbar.isVisible = !show
        binding.searchBar.isVisible = show
        closeSearchOnBack.isEnabled = show
    }

    private fun hideKeyboard() {
        binding.searchInput.clearFocus()
        WindowCompat.getInsetsController(requireActivity().window, binding.searchInput)
            .hide(WindowInsetsCompat.Type.ime())
    }

    private fun showSortSheet() {
        if (childFragmentManager.findFragmentByTag(SortBottomSheet.TAG) == null) {
            SortBottomSheet().show(childFragmentManager, SortBottomSheet.TAG)
        }
    }

    private fun showThemeDialog() {
        if (childFragmentManager.findFragmentByTag(ThemeModeDialog.TAG) == null) {
            ThemeModeDialog().show(childFragmentManager, ThemeModeDialog.TAG)
        }
    }

    private fun render(state: StockListUiState) {
        val content = state as? StockListUiState.Content
        val sortChanged = content != null && lastSort != null && content.sort != lastSort
        if (content != null) lastSort = content.sort
        if (sortChanged) {
            adapter.submitList(null)
            scrollToTopOnUpdate = true
        }
        adapter.submitList(content?.items.orEmpty()) {
            if (scrollToTopOnUpdate) {
                scrollToTopOnUpdate = false
                _binding?.stockList?.scrollToPosition(0)
            }
        }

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
                renderSort(state.sort)
                state.refreshError?.let(::showRefreshError)
            }
        }
    }

    private fun renderSort(sort: SortOption) {
        val fieldLabel = getString(sort.field.label)
        binding.sortFieldButton.text = fieldLabel
        binding.sortFieldButton.contentDescription = getString(R.string.sort_field_description, fieldLabel)
        binding.sortDirectionButton.rotation = if (sort.descending) 0f else 180f
        binding.sortDirectionButton.contentDescription =
            getString(if (sort.descending) R.string.sort_direction_descending else R.string.sort_direction_ascending)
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

    private companion object {
        const val KEY_SEARCH_OPEN = "search_open"
        const val KEY_LAST_QUERY = "last_query"
    }
}