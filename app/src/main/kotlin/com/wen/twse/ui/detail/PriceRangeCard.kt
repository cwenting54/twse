package com.wen.twse.ui.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wen.twse.R
import com.wen.twse.ui.list.PriceTrend
import com.wen.twse.ui.list.StockFormatter
import com.wen.twse.ui.theme.LocalStockColors
import com.wen.twse.ui.theme.TwseComposeTheme
import java.math.BigDecimal
import kotlin.math.abs

/** 當日價格區間 */
@Composable
fun PriceRangeCard(range: PriceRange, trend: PriceTrend, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(colors.surfaceContainer, RoundedCornerShape(16.dp))
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.detail_price_range),
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
        )

        PriceRangeBar(range = range, trendColor = trendColor(trend))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val labelStyle = MaterialTheme.typography.bodySmall
            Text(
                text = stringResource(R.string.detail_range_low, StockFormatter.price(range.low)),
                style = labelStyle,
                color = colors.onSurfaceVariant,
            )
            range.average?.let {
                Text(
                    text = stringResource(R.string.detail_range_average, StockFormatter.price(it)),
                    style = labelStyle,
                    color = colors.primary,
                )
            }
            Text(
                text = stringResource(R.string.detail_range_high, StockFormatter.price(range.high)),
                style = labelStyle,
                color = colors.onSurfaceVariant,
            )
        }

        rangeSummary(range)?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSecondaryContainer,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(colors.secondaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun PriceRangeBar(range: PriceRange, trendColor: Color) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall
    val closeLabel = stringResource(R.string.detail_range_close, StockFormatter.price(range.close))
    val openLabel =
        range.open?.let { stringResource(R.string.detail_range_open, StockFormatter.price(it)) }
    val closeText = remember(closeLabel, labelStyle, trendColor) {
        measurer.measure(
            closeLabel,
            labelStyle.copy(color = trendColor, fontWeight = FontWeight.Bold)
        )
    }
    val openText = remember(openLabel, labelStyle) {
        openLabel?.let {
            measurer.measure(it, labelStyle.copy(color = colors.onSurfaceVariant))
        }
    }

    // 收盤點從開盤位置滑到收盤位置
    val closePosition = range.positionOf(range.close)
    val openPosition = range.open?.let(range::positionOf)
    val progress = remember(range) { Animatable(0f) }
    LaunchedEffect(range) {
        progress.animateTo(1f, tween(durationMillis = 600))
    }

    Canvas(modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)) {
        val trackTop = 22.dp.toPx()
        val trackHeight = 6.dp.toPx()
        val trackCenter = trackTop + trackHeight / 2
        val start = openPosition ?: 0f
        val thumbX = size.width * (start + (closePosition - start) * progress.value)

        drawRoundRect(
            color = colors.outlineVariant,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2),
        )

        val openX = openPosition?.let { size.width * it }
        if (openX != null) {
            // 開盤到收盤之間上色，目的是知道當天是收高還是收低
            drawRect(
                color = trendColor.copy(alpha = 0.5f),
                topLeft = Offset(minOf(openX, thumbX), trackTop),
                size = Size(abs(thumbX - openX), trackHeight),
            )
            drawRect(
                color = colors.onSurfaceVariant,
                topLeft = Offset(openX - 1.dp.toPx(), trackTop - 8.dp.toPx()),
                size = Size(2.dp.toPx(), trackHeight + 16.dp.toPx()),
            )
        }

        range.average?.let {
            drawAverageMarker(
                size.width * range.positionOf(it),
                trackTop + trackHeight + 4.dp.toPx(),
                colors.primary
            )
        }

        drawCircle(
            color = colors.surfaceContainer,
            radius = 9.dp.toPx(),
            center = Offset(thumbX, trackCenter)
        )
        drawCircle(color = trendColor, radius = 7.dp.toPx(), center = Offset(thumbX, trackCenter))

        val closeLeft = drawLabel(closeText, size.width * closePosition)
        if (openText != null && openX != null) {
            // 開盤、收盤太接近時只留收盤標籤，避免文字重疊
            val openLeft = labelLeft(openText, openX)
            val overlaps =
                openLeft < closeLeft + closeText.size.width && closeLeft < openLeft + openText.size.width
            if (!overlaps) drawLabel(openText, openX)
        }
    }
}

private fun DrawScope.labelLeft(text: TextLayoutResult, centerX: Float): Float =
    (centerX - text.size.width / 2f).coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))

private fun DrawScope.drawLabel(text: TextLayoutResult, centerX: Float): Float {
    val left = labelLeft(text, centerX)
    drawText(text, topLeft = Offset(left, 0f))
    return left
}

private fun DrawScope.drawAverageMarker(x: Float, top: Float, color: Color) {
    val half = 6.dp.toPx()
    val path = Path().apply {
        moveTo(x, top)
        lineTo(x + half, top + 8.dp.toPx())
        lineTo(x - half, top + 8.dp.toPx())
        close()
    }
    drawPath(path, color)
}

@Composable
private fun trendColor(trend: PriceTrend): Color {
    val stockColors = LocalStockColors.current
    return when (trend) {
        PriceTrend.UP -> stockColors.up
        PriceTrend.DOWN -> stockColors.down
        PriceTrend.FLAT,
        PriceTrend.NONE -> stockColors.flat
    }
}

@Composable
private fun rangeSummary(range: PriceRange): String? {
    val averagePart =
        range.averageDiffPercent?.let { diff ->
            when (diff.signum()) {
                1 -> stringResource(R.string.detail_above_average, StockFormatter.percent(diff))
                -1 -> stringResource(
                    R.string.detail_below_average,
                    StockFormatter.percent(diff.abs())
                )

                else -> stringResource(R.string.detail_equal_average)
            }
        }
    val amplitudePart =
        range.amplitudePercent?.let {
            stringResource(
                R.string.detail_amplitude,
                StockFormatter.percent(it)
            )
        }
    return listOfNotNull(averagePart, amplitudePart).joinToString("，").ifEmpty { null }
}

@Preview(showBackground = true)
@Composable
private fun PriceRangeCardPreview() {
    TwseComposeTheme {
        Surface {
            PriceRangeCard(
                range =
                    PriceRange(
                        low = BigDecimal("2280"),
                        high = BigDecimal("2350"),
                        close = BigDecimal("2310"),
                        open = BigDecimal("2340"),
                        average = BigDecimal("2295"),
                        previousClose = BigDecimal("2280"),
                    ),
                trend = PriceTrend.UP,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}