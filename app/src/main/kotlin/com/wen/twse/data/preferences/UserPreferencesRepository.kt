package com.wen.twse.data.preferences

import androidx.datastore.core.DataStore
import java.io.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Singleton
class UserPreferencesRepository @Inject constructor(private val dataStore: DataStore<Preferences>) {

  val themeMode: Flow<ThemeMode> =
    dataStore.data
      .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
      .map { prefs -> ThemeMode.fromName(prefs[Keys.THEME_MODE]) }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }
}
