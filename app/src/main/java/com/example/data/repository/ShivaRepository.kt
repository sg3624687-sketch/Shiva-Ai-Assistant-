package com.example.data.repository

import android.util.Log
import com.example.data.local.ActivityLogDao
import com.example.data.local.ActivityLogEntity
import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.MemoryDao
import com.example.data.local.MemoryEntity
import com.example.data.local.ShivaPreferences
import com.example.data.model.ShivaLanguage
import com.example.data.model.ShivaPersonality
import com.example.data.model.ShivaPreferencesState
import com.example.data.model.WeatherUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "ShivaRepository"

class ShivaRepository(
    private val chatDao: ChatDao,
    private val memoryDao: MemoryDao,
    private val logDao: ActivityLogDao,
    private val prefs: ShivaPreferences
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val messagesFlow: Flow<List<ChatMessageEntity>> = chatDao.observeMessages()
    val memoriesFlow: Flow<List<MemoryEntity>> = memoryDao.observeMemories()
    val logsFlow: Flow<List<ActivityLogEntity>> = logDao.observeLogs()
    val preferencesFlow: Flow<ShivaPreferencesState> = prefs.preferencesFlow

    suspend fun saveMessage(message: ChatMessageEntity): Long = chatDao.insertMessage(message)
    suspend fun clearMessages() = chatDao.clearAllMessages()

    suspend fun getTopMemories(): List<MemoryEntity> = memoryDao.getTopMemories()
    suspend fun addMemory(title: String, content: String, category: String): Long =
        memoryDao.insertMemory(MemoryEntity(title = title, content = content, category = category))

    suspend fun updateMemory(memory: MemoryEntity) = memoryDao.updateMemory(memory)
    suspend fun deleteMemory(memory: MemoryEntity) = memoryDao.deleteMemory(memory)

    suspend fun logActivity(title: String, detail: String, status: String = "CHALU") {
        logDao.insertLog(ActivityLogEntity(title = title, detail = detail, status = status))
    }

    suspend fun clearLogs() = logDao.clearLogs()

    suspend fun setVoiceId(id: String) = prefs.setVoiceId(id)
    suspend fun setPersonality(personality: ShivaPersonality) = prefs.setPersonality(personality)
    suspend fun setLanguage(language: ShivaLanguage) = prefs.setLanguage(language)
    suspend fun setHonestyMode(enabled: Boolean) = prefs.setHonestyMode(enabled)
    suspend fun setEmotionalMode(enabled: Boolean) = prefs.setEmotionalMode(enabled)
    suspend fun setFloatingBubbleEnabled(enabled: Boolean) = prefs.setFloatingBubbleEnabled(enabled)
    suspend fun setUserCity(city: String) = prefs.setUserCity(city)
    suspend fun setSmartHomeWebhookUrl(url: String) = prefs.setSmartHomeWebhookUrl(url)

    /**
     * Fetches real current weather from free Open-Meteo API (no API key required).
     */
    suspend fun fetchWeatherForCity(cityName: String): WeatherUiState = withContext(Dispatchers.IO) {
        val cleanCity = cityName.trim().ifBlank { "Jaipur" }
        try {
            val encoded = URLEncoder.encode(cleanCity, "UTF-8")
            val geoReq = Request.Builder()
                .url("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&format=json")
                .build()
            val geoBody = httpClient.newCall(geoReq).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext WeatherUiState.Unavailable("Offline")
                resp.body?.string().orEmpty()
            }
            val geoJson = JSONObject(geoBody)
            val results = geoJson.optJSONArray("results")
            if (results == null || results.length() == 0) {
                return@withContext WeatherUiState.Unavailable("City not found")
            }
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val resolvedName = first.optString("name", cleanCity)

            val weatherReq = Request.Builder()
                .url("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code")
                .build()
            val weatherBody = httpClient.newCall(weatherReq).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext WeatherUiState.Unavailable("Offline")
                resp.body?.string().orEmpty()
            }
            val current = JSONObject(weatherBody).getJSONObject("current")
            val temp = current.getDouble("temperature_2m").toInt()
            val code = current.optInt("weather_code", 0)
            WeatherUiState.Loaded(
                tempCelsius = temp,
                city = resolvedName,
                condition = weatherCodeLabel(code)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Weather fetch failed for $cleanCity", e)
            WeatherUiState.Unavailable("Offline")
        }
    }

    suspend fun sendSmartHomeWebhook(webhookUrl: String, command: String): Result<String> =
        withContext(Dispatchers.IO) {
            if (webhookUrl.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Webhook URL khali hai. Settings me add karo."))
            }
            try {
                val request = Request.Builder()
                    .url(webhookUrl)
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    if (resp.isSuccessful) {
                        Result.success("Smart Home triggered ($command) — HTTP ${resp.code}")
                    } else {
                        Result.failure(IllegalStateException("HTTP ${resp.code}: Smart Home error"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun weatherCodeLabel(code: Int): String = when (code) {
        0 -> "Saaf aasman"
        1, 2, 3 -> "Halke baadal"
        45, 48 -> "Dhund"
        51, 53, 55, 61, 63, 65 -> "Baarish"
        71, 73, 75 -> "Barf"
        95, 96, 99 -> "Toofan"
        else -> "Suhana"
    }
}
