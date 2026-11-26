package com.example.data.firebase

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cc_coin_prefs")

class OnboardingPreferences(private val context: Context) {
  private val keyOnboardingSeen = booleanPreferencesKey("has_seen_onboarding")
  private val keyAutoTicker = booleanPreferencesKey("auto_ticker_enabled")

  val hasSeenOnboarding: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[keyOnboardingSeen] ?: false }

  val autoTickerEnabled: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[keyAutoTicker] ?: true }

  suspend fun markOnboardingSeen() {
    context.dataStore.edit { prefs -> prefs[keyOnboardingSeen] = true }
  }

  suspend fun setAutoTickerEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[keyAutoTicker] = enabled }
  }
}
