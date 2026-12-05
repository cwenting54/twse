package com.wen.twse

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.wen.twse.data.preferences.UserPreferencesRepository
import com.wen.twse.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class TwseApplication : Application() {

  @Inject lateinit var userPreferencesRepository: UserPreferencesRepository

  @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

  override fun onCreate() {
    super.onCreate()
    applyThemeMode()
  }

  private fun applyThemeMode() {
    val initial = runBlocking { userPreferencesRepository.themeMode.first() }
    AppCompatDelegate.setDefaultNightMode(initial.nightMode)

    applicationScope.launch(Dispatchers.Main) {
      userPreferencesRepository.themeMode.distinctUntilChanged().collect { mode ->
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
      }
    }
  }
}
