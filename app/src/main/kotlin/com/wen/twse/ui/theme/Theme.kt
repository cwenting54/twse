package com.wen.twse.ui.theme

import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import com.wen.twse.R

/** 台股漲跌色，Material ColorScheme 沒有對應角色，另外以 CompositionLocal 提供。 */
@Immutable
data class StockColors(val up: Color, val down: Color, val flat: Color)

val LocalStockColors = staticCompositionLocalOf { StockColors(Color.Red, Color.Green, Color.Gray) }

/**
 * Compose 主題。顏色一律從 `res/values(-night)/colors.xml` 讀取，與 XML 主題共用同一份色票；
 * 深淺色由 AppCompatDelegate 決定的 Configuration 帶入，因此會跟著使用者設定切換。
 */
@Composable
fun TwseComposeTheme(content: @Composable () -> Unit) {
  val isDark =
    (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
  val stockColors =
    StockColors(
      up = colorResource(R.color.stock_up),
      down = colorResource(R.color.stock_down),
      flat = colorResource(R.color.stock_flat),
    )

  CompositionLocalProvider(LocalStockColors provides stockColors) {
    MaterialTheme(colorScheme = resourceColorScheme(isDark), typography = Typography, content = content)
  }
}

@Composable
private fun resourceColorScheme(isDark: Boolean): ColorScheme {
  val base = if (isDark) darkColorScheme() else lightColorScheme()
  return base.copy(
    primary = colorResource(R.color.md_theme_primary),
    onPrimary = colorResource(R.color.md_theme_on_primary),
    primaryContainer = colorResource(R.color.md_theme_primary_container),
    onPrimaryContainer = colorResource(R.color.md_theme_on_primary_container),
    secondary = colorResource(R.color.md_theme_secondary),
    onSecondary = colorResource(R.color.md_theme_on_secondary),
    secondaryContainer = colorResource(R.color.md_theme_secondary_container),
    onSecondaryContainer = colorResource(R.color.md_theme_on_secondary_container),
    tertiary = colorResource(R.color.md_theme_tertiary),
    onTertiary = colorResource(R.color.md_theme_on_tertiary),
    tertiaryContainer = colorResource(R.color.md_theme_tertiary_container),
    onTertiaryContainer = colorResource(R.color.md_theme_on_tertiary_container),
    error = colorResource(R.color.md_theme_error),
    onError = colorResource(R.color.md_theme_on_error),
    errorContainer = colorResource(R.color.md_theme_error_container),
    onErrorContainer = colorResource(R.color.md_theme_on_error_container),
    background = colorResource(R.color.md_theme_background),
    onBackground = colorResource(R.color.md_theme_on_background),
    surface = colorResource(R.color.md_theme_surface),
    onSurface = colorResource(R.color.md_theme_on_surface),
    surfaceVariant = colorResource(R.color.md_theme_surface_variant),
    onSurfaceVariant = colorResource(R.color.md_theme_on_surface_variant),
    outline = colorResource(R.color.md_theme_outline),
    outlineVariant = colorResource(R.color.md_theme_outline_variant),
    inverseSurface = colorResource(R.color.md_theme_inverse_surface),
    inverseOnSurface = colorResource(R.color.md_theme_inverse_on_surface),
    inversePrimary = colorResource(R.color.md_theme_inverse_primary),
    surfaceContainerLowest = colorResource(R.color.md_theme_surface_container_lowest),
    surfaceContainerLow = colorResource(R.color.md_theme_surface_container_low),
    surfaceContainer = colorResource(R.color.md_theme_surface_container),
    surfaceContainerHigh = colorResource(R.color.md_theme_surface_container_high),
    surfaceContainerHighest = colorResource(R.color.md_theme_surface_container_highest),
  )
}
