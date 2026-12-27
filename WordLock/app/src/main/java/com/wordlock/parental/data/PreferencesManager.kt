package com.wordlock.parental.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "word_lock_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_PARENT_PIN = stringPreferencesKey("parent_pin")
        val KEY_KID_NAME = stringPreferencesKey("kid_name")
        val KEY_KID_AGE_GROUP = stringPreferencesKey("kid_age_group")
        val KEY_POPUP_INTERVAL_MINUTES = intPreferencesKey("popup_interval_minutes")
        val KEY_WORDS_PER_BREAK = intPreferencesKey("words_per_break")
        val KEY_MONITORED_APPS = stringSetPreferencesKey("monitored_apps")
        val KEY_IS_MONITORING_ENABLED = booleanPreferencesKey("is_monitoring_enabled")
        val KEY_IS_SETUP_COMPLETED = booleanPreferencesKey("is_setup_completed")
        val KEY_RECENT_WORDS = stringSetPreferencesKey("recent_words")
    }

    val parentPin: Flow<String> = context.dataStore.data.map { it[KEY_PARENT_PIN] ?: "1234" }
    val kidName: Flow<String> = context.dataStore.data.map { it[KEY_KID_NAME] ?: "Kid" }
    val kidAgeGroup: Flow<String> = context.dataStore.data.map { it[KEY_KID_AGE_GROUP] ?: "7-9 Years" }
    val popupIntervalMinutes: Flow<Int> = context.dataStore.data.map { it[KEY_POPUP_INTERVAL_MINUTES] ?: 1 }
    val wordsPerBreak: Flow<Int> = context.dataStore.data.map { it[KEY_WORDS_PER_BREAK] ?: 1 }
    val isMonitoringEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_MONITORING_ENABLED] ?: false }
    val isSetupCompleted: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_SETUP_COMPLETED] ?: false }
    val recentWords: Flow<Set<String>> = context.dataStore.data.map { it[KEY_RECENT_WORDS] ?: emptySet() }
    val monitoredApps: Flow<Set<String>> = context.dataStore.data.map {
        it[KEY_MONITORED_APPS] ?: setOf(
            "com.google.android.youtube",
            "com.google.android.apps.youtube.kids",
            "com.instagram.android"
        )
    }

    suspend fun saveSetup(
        pin: String,
        name: String,
        ageGroup: String,
        intervalMinutes: Int,
        wordsPerBreak: Int,
        apps: Set<String>
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PARENT_PIN] = pin
            prefs[KEY_KID_NAME] = name
            prefs[KEY_KID_AGE_GROUP] = ageGroup
            prefs[KEY_POPUP_INTERVAL_MINUTES] = intervalMinutes
            prefs[KEY_WORDS_PER_BREAK] = wordsPerBreak
            prefs[KEY_MONITORED_APPS] = apps
            prefs[KEY_IS_SETUP_COMPLETED] = true
            prefs[KEY_IS_MONITORING_ENABLED] = true
        }
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_MONITORING_ENABLED] = enabled
        }
    }

    suspend fun updatePin(newPin: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PARENT_PIN] = newPin
        }
    }

    suspend fun updateRecentWords(words: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_RECENT_WORDS] = words
        }
    }
}
