package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ShivaLanguage
import com.example.data.model.ShivaPersonality
import com.example.data.model.ShivaPreferencesState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shivaDataStore by preferencesDataStore(name = "shiva_preferences")

class ShivaPreferences(private val context: Context) {

    private object Keys {
        val VOICE_ID = stringPreferencesKey("selected_voice_id")
        val PERSONALITY = stringPreferencesKey("personality")
        val LANGUAGE = stringPreferencesKey("language")
        val HONESTY_MODE = booleanPreferencesKey("honesty_mode")
        val EMOTIONAL_MODE = booleanPreferencesKey("emotional_mode")
        val FLOATING_BUBBLE = booleanPreferencesKey("floating_bubble_enabled")
        val USER_CITY = stringPreferencesKey("user_city")
        val SMART_HOME_WEBHOOK = stringPreferencesKey("smart_home_webhook_url")
    }

    val preferencesFlow: Flow<ShivaPreferencesState> = context.shivaDataStore.data.map { prefs ->
        val personalityName = prefs[Keys.PERSONALITY] ?: ShivaPersonality.DOST.name
        val languageName = prefs[Keys.LANGUAGE] ?: ShivaLanguage.HINGLISH.name
        ShivaPreferencesState(
            selectedVoiceId = prefs[Keys.VOICE_ID] ?: "aanya",
            personality = runCatching { ShivaPersonality.valueOf(personalityName) }
                .getOrDefault(ShivaPersonality.DOST),
            language = runCatching { ShivaLanguage.valueOf(languageName) }
                .getOrDefault(ShivaLanguage.HINGLISH),
            honestyMode = prefs[Keys.HONESTY_MODE] ?: true,
            emotionalMode = prefs[Keys.EMOTIONAL_MODE] ?: true,
            floatingBubbleEnabled = prefs[Keys.FLOATING_BUBBLE] ?: false,
            userCity = prefs[Keys.USER_CITY] ?: "Jaipur",
            smartHomeWebhookUrl = prefs[Keys.SMART_HOME_WEBHOOK] ?: ""
        )
    }

    suspend fun setVoiceId(id: String) {
        context.shivaDataStore.edit { it[Keys.VOICE_ID] = id }
    }

    suspend fun setPersonality(personality: ShivaPersonality) {
        context.shivaDataStore.edit { it[Keys.PERSONALITY] = personality.name }
    }

    suspend fun setLanguage(language: ShivaLanguage) {
        context.shivaDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setHonestyMode(enabled: Boolean) {
        context.shivaDataStore.edit { it[Keys.HONESTY_MODE] = enabled }
    }

    suspend fun setEmotionalMode(enabled: Boolean) {
        context.shivaDataStore.edit { it[Keys.EMOTIONAL_MODE] = enabled }
    }

    suspend fun setFloatingBubbleEnabled(enabled: Boolean) {
        context.shivaDataStore.edit { it[Keys.FLOATING_BUBBLE] = enabled }
    }

    suspend fun setUserCity(city: String) {
        context.shivaDataStore.edit { it[Keys.USER_CITY] = city.trim().ifBlank { "Jaipur" } }
    }

    suspend fun setSmartHomeWebhookUrl(url: String) {
        context.shivaDataStore.edit { it[Keys.SMART_HOME_WEBHOOK] = url.trim() }
    }
}
