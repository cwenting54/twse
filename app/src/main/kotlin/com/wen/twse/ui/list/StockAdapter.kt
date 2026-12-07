package com.wen.twse.ui.list

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wen.twse.R
import com.wen.twse.databinding.ItemStockBinding

class StockAdapter(
    private val onItemClick: (StockItem) -> Unit,
) : ListAdapter<StockItem, StockAdapter.StockViewHolder>(StockDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StockViewHolder(private val binding: ItemStockBinding) : RecyclerView.ViewHolder(binding.root) {

        private val context = binding.root.context

        private val defaultPriceColor = binding.closingPriceText.textColors

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onItemClick(getItem(position))
            }
        }

        fun bind(item: StockItem) {
            binding.nameText.text = item.name
            binding.codeText.text = item.code
            binding.metricText.text =
                context.getString(R.string.stock_metric, context.getString(item.metric.label), item.metricValue)
            binding.closingPriceText.text = item.closingPrice
            binding.closingPriceText.setTextColor(priceColor(item.closingTrend))
            binding.changeText.text = item.change
            bindChangeChip(item.changeTrend)
        }

        private fun priceColor(trend: PriceTrend): ColorStateList =
            when (trend) {
                PriceTrend.UP -> context.getColorStateList(R.color.stock_on_up_container)
                PriceTrend.DOWN -> context.getColorStateList(R.color.stock_on_down_container)
                PriceTrend.FLAT,
                PriceTrend.NONE -> defaultPriceColor
            }

        private fun bindChangeChip(trend: PriceTrend) {
            val (container, content) =
                when (trend) {
                    PriceTrend.UP -> R.color.stock_up_container to R.color.stock_on_up_container
                    PriceTrend.DOWN -> R.color.stock_down_container to R.color.stock_on_down_container
                    PriceTrend.FLAT,
                    PriceTrend.NONE -> R.color.md_theme_surface_container_high to R.color.md_theme_on_surface_variant
                }
            binding.changeText.backgroundTintList = ColorStateList.valueOf(context.getColor(container))
            binding.changeText.setTextColor(context.getColor(content))
        }
    }

    private object StockDiffCallback : DiffUtil.ItemCallback<StockItem>() {
        override fun areItemsTheSame(oldItem: StockItem, newItem: StockItem) = oldItem.code == newItem.code

        override fun areContentsTheSame(oldItem: StockItem, newItem: StockItem) = oldItem == newItem
    }
}