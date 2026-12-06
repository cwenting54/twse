package com.wen.twse.ui.detail

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.wen.twse.R
import com.wen.twse.databinding.FragmentStockDetailBinding
import com.wen.twse.databinding.ViewDetailFieldBinding
import com.wen.twse.databinding.ViewValuationTileBinding
import com.wen.twse.ui.common.toErrorContent
import com.wen.twse.ui.list.PriceTrend
import com.wen.twse.ui.theme.TwseComposeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StockDetailFragment : Fragment(R.layout.fragment_stock_detail) {

    private val viewModel: StockDetailViewModel by viewModels()

    private var _binding: FragmentStockDetailBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStockDetailBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.retryButton.setOnClickListener { viewModel.load() }
        setupLabels()
        setupPriceRange()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun setupLabels() {
        binding.openingField.setLabel(R.string.detail_opening_price)
        binding.closingField.setLabel(R.string.detail_closing_price)
        binding.highestField.setLabel(R.string.detail_highest_price)
        binding.lowestField.setLabel(R.string.detail_lowest_price)
        binding.volumeField.setLabel(R.string.detail_trade_volume)
        binding.transactionField.setLabel(R.string.detail_transaction)
        binding.tradeValueField.setLabel(R.string.detail_trade_value)
        binding.averageField.setLabel(R.string.detail_monthly_average)
        binding.peRatioTile.setLabel(R.string.detail_pe_ratio)
        binding.dividendYieldTile.setLabel(R.string.detail_dividend_yield)
        binding.pbRatioTile.setLabel(R.string.detail_pb_ratio)
    }

    private fun setupPriceRange() {
        binding.priceRangeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        binding.priceRangeView.setContent {
            TwseComposeTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val detail = (state as? StockDetailUiState.Content)?.detail
                detail?.priceRange?.let { PriceRangeCard(range = it, trend = detail.trend) }
            }
        }
    }

    private fun render(state: StockDetailUiState) {
        binding.loadingIndicator.isVisible = state is StockDetailUiState.Loading
        binding.scrollView.isVisible = state is StockDetailUiState.Content
        binding.statusView.isVisible = state is StockDetailUiState.Error || state is StockDetailUiState.NotFound

        when (state) {
            StockDetailUiState.Loading -> Unit
            is StockDetailUiState.Content -> showDetail(state.detail)
            is StockDetailUiState.Error -> {
                val content = state.error.toErrorContent()
                binding.statusIcon.setImageResource(content.icon)
                binding.statusTitle.setText(content.title)
                binding.statusMessage.setText(content.message)
                binding.retryButton.isVisible = true
            }
            is StockDetailUiState.NotFound -> {
                binding.statusIcon.setImageResource(R.drawable.ic_search_off)
                binding.statusTitle.text = getString(R.string.detail_not_found_title, state.code)
                binding.statusMessage.setText(R.string.detail_not_found_message)
                binding.retryButton.isVisible = false
            }
        }
    }

    private fun showDetail(detail: StockDetail) {
        binding.nameText.text = detail.name
        binding.codeText.text = detail.code

        val trendColor = requireContext().getColor(detail.trend.textColor())
        binding.closingPriceText.text = detail.closingPrice
        binding.closingPriceText.setTextColor(trendColor)
        binding.changeText.text = detail.change
        binding.changeText.setTextColor(trendColor)
        binding.openingField.valueText.text = detail.openingPrice
        binding.closingField.valueText.text = detail.closingPrice
        binding.highestField.valueText.text = detail.highestPrice
        binding.lowestField.valueText.text = detail.lowestPrice
        binding.volumeField.valueText.text = detail.tradeVolume
        binding.transactionField.valueText.text = detail.transaction
        binding.tradeValueField.valueText.text = detail.tradeValue
        binding.averageField.valueText.text = detail.monthlyAveragePrice
        binding.peRatioTile.valueText.text = detail.peRatio
        binding.dividendYieldTile.valueText.text = detail.dividendYield
        binding.pbRatioTile.valueText.text = detail.pbRatio
    }

    private fun PriceTrend.textColor(): Int =
        when (this) {
            PriceTrend.UP -> R.color.stock_on_up_container
            PriceTrend.DOWN -> R.color.stock_on_down_container
            PriceTrend.FLAT,
            PriceTrend.NONE -> R.color.md_theme_on_surface
        }

    private fun ViewDetailFieldBinding.setLabel(@StringRes label: Int) = labelText.setText(label)

    private fun ViewValuationTileBinding.setLabel(@StringRes label: Int) = labelText.setText(label)
}