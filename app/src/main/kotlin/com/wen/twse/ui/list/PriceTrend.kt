package com.wen.twse.ui.list

import java.math.BigDecimal

enum class PriceTrend {
    UP,
    DOWN,
    FLAT,
    NONE;

    companion object {
        fun compare(value: BigDecimal?, base: BigDecimal?): PriceTrend {
            if (value == null || base == null) return NONE
            val result = value.compareTo(base)
            return when {
                result > 0 -> UP
                result < 0 -> DOWN
                else -> FLAT
            }
        }
    }
}