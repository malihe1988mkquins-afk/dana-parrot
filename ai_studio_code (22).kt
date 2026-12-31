package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.danaDataStore: DataStore<Preferences> by preferencesDataStore(name = "dana_preferences")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val dailyGoalMinutes: Int = 10,
    val textSizeScale: Float = 1.0f,
    val darkModeEnabled: Boolean = false,
)

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val TEXT_SIZE_SCALE = floatPreferencesKey("text_size_scale")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.danaDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
                vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
                dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 10,
                textSizeScale = prefs[Keys.TEXT_SIZE_SCALE] ?: 1.0f,
                darkModeEnabled = prefs[Keys.DARK_MODE_ENABLED] ?: false,
            )
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.danaDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.danaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.danaDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.danaDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        val valid = minutes.coerceIn(5, 20)
        context.danaDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = valid }
    }

    suspend fun setTextSizeScale(scale: Float) {
        context.danaDataStore.edit { it[Keys.TEXT_SIZE_SCALE] = scale.coerceIn(0.9f, 1.18f) }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.danaDataStore.edit { it[Keys.DARK_MODE_ENABLED] = enabled }
    }

    suspend fun resetPreferences() {
        context.danaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = false
            prefs[Keys.SOUND_ENABLED] = true
            prefs[Keys.MUSIC_ENABLED] = false
            prefs[Keys.VIBRATION_ENABLED] = true
            prefs[Keys.DAILY_GOAL_MINUTES] = 10
            prefs[Keys.TEXT_SIZE_SCALE] = 1.0f
            prefs[Keys.DARK_MODE_ENABLED] = false
        }
    }
}