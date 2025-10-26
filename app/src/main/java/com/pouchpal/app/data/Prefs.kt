package com.pouchpal.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesRepository private constructor(private val dataStore: DataStore<Preferences>) {

    val dailyLimit: Flow<Int> = dataStore.data.map { preferences ->
        preferences[DAILY_LIMIT_KEY] ?: DEFAULT_DAILY_LIMIT
    }

    val onboardingDone: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ONBOARDING_DONE_KEY] ?: true
    }

    suspend fun setDailyLimit(limit: Int) {
        dataStore.edit { preferences ->
            preferences[DAILY_LIMIT_KEY] = limit.coerceAtLeast(0)
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        dataStore.edit { preferences ->
            preferences[ONBOARDING_DONE_KEY] = done
        }
    }

    companion object {
        private val DAILY_LIMIT_KEY = intPreferencesKey("daily_limit")
        private val ONBOARDING_DONE_KEY = booleanPreferencesKey("onboarding_done")
        private const val DEFAULT_DAILY_LIMIT = 8

        fun getInstance(context: Context): PreferencesRepository {
            return PreferencesRepository(context.settingsDataStore)
        }
    }
}
