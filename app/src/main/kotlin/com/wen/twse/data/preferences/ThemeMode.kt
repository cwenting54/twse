package com.wen.twse.data.preferences

import androidx.appcompat.app.AppCompatDelegate

enum class ThemeMode(val nightMode: Int) {
  SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
  LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
  DARK(AppCompatDelegate.MODE_NIGHT_YES);

  companion object {
    val DEFAULT = SYSTEM

    fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: DEFAULT
  }
}
