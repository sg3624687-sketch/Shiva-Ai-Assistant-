package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ShivaAiService
import com.example.data.local.ActivityLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.ShivaDatabase
import com.example.data.local.ShivaPreferences
import com.example.data.model.AssistantActivityState
import com.example.data.model.PermissionCheckItem
import com.example.data.model.ShivaDestination
import com.example.data.model.ShivaLanguage
import com.example.data.model.ShivaMood
import com.example.data.model.ShivaPersonality
import com.example.data.model.ShivaPreferencesState
import com.example.data.model.UltraFeature
import com.example.data.model.VoiceCatalog
import com.example.data.model.VoicePreset
import com.example.data.model.WeatherUiState
import com.example.data.repository.ShivaRepository
import com.example.platform.FloatingBubbleService
import com.example.platform.OfflineCommandParser
import com.example.platform.PermissionHelper
import com.example.platform.PhoneActionExecutor
import com.example.platform.ShivaVoiceEngine
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "ShivaViewModel"

class ShivaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ShivaDatabase.getInstance(application)
    private val prefsStore = ShivaPreferences(application)
    private val repository = ShivaRepository(db.chatDao(), db.memoryDao(), db.activityLogDao(), prefsStore)
    private val aiService = ShivaAiService()
    private val actionExecutor = PhoneActionExecutor(application)

    private val _currentDestination = MutableStateFlow(ShivaDestination.HOME)
    val currentDestination: StateFlow<ShivaDestination> = _currentDestination.asStateFlow()

    private val _activityState = MutableStateFlow<AssistantActivityState>(AssistantActivityState.Idle)
    val activityState: StateFlow<AssistantActivityState> = _activityState.asStateFlow()

    private val _currentMood = MutableStateFlow(ShivaMood.PYAAR)
    val currentMood: StateFlow<ShivaMood> = _currentMood.asStateFlow()

    private val _batteryPercent = MutableStateFlow(actionExecutor.getBatteryPercent())
    val batteryPercent: StateFlow<Int> = _batteryPercent.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _attachedImageUri = MutableStateFlow<Uri?>(null)
    val attachedImageUri: StateFlow<Uri?> = _attachedImageUri.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionHelper.buildChecklist(application))
    val permissions: StateFlow<List<PermissionCheckItem>> = _permissions.asStateFlow()

    private val _showNotificationsSheet = MutableStateFlow(false)
    val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

    private val _showGamesDialog = MutableStateFlow(false)
    val showGamesDialog: StateFlow<Boolean> = _showGamesDialog.asStateFlow()

    private val _showTerminalDialog = MutableStateFlow(false)
    val showTerminalDialog: StateFlow<Boolean> = _showTerminalDialog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = repository.messagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryEntity>> = repository.memoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLogEntity>> = repository.logsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<ShivaPreferencesState> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShivaPreferencesState())

    private val voiceEngine = ShivaVoiceEngine(
        context = application,
        onListeningPartial = { partial ->
            _activityState.value = AssistantActivityState.Listening(partial)
            _currentMood.value = ShivaMood.LISTENING
        },
        onListeningFinal = { finalText ->
            _activityState.value = AssistantActivityState.Idle
            sendUserMessage(finalText, autoSpeak = true)
        },
        onListeningError = { msg ->
            _activityState.value = AssistantActivityState.Error(msg)
            _currentMood.value = ShivaMood.THINKING
            emitToast(msg)
        },
        onSpeakingStateChanged = { isSpeaking, spokenText ->
            if (isSpeaking) {
                _activityState.value = AssistantActivityState.Speaking(spokenText)
                _currentMood.value = ShivaMood.TALKING
            } else if (_activityState.value is AssistantActivityState.Speaking) {
                _activityState.value = AssistantActivityState.Idle
                _currentMood.value = ShivaMood.HAPPY
            }
        }
    )

    init {
        refreshBattery()
        viewModelScope.launch {
            repository.preferencesFlow.collect { pref ->
                if (_weatherState.value is WeatherUiState.Loading) {
                    refreshWeather(pref.userCity)
                }
            }
        }
    }

    fun navigateTo(destination: ShivaDestination) {
        _currentDestination.value = destination
        if (destination == ShivaDestination.FEATURE_DOCTOR) refreshPermissions()
        if (destination == ShivaDestination.HOME) refreshBattery()
    }

    fun toggleNotificationsSheet(show: Boolean) { _showNotificationsSheet.value = show }
    fun toggleGamesDialog(show: Boolean) { _showGamesDialog.value = show }
    fun toggleTerminalDialog(show: Boolean) { _showTerminalDialog.value = show }

    fun setAttachedImage(uri: Uri?) { _attachedImageUri.value = uri }

    fun cycleMood() {
        val list = listOf(ShivaMood.PYAAR, ShivaMood.HAPPY, ShivaMood.STUDY, ShivaMood.CHEER, ShivaMood.SHY)
        val idx = list.indexOf(_currentMood.value)
        val next = list[(idx + 1) % list.size]
        _currentMood.value = next
        emitToast("Shiva mood: ${next.displayTitle} ${next.emoji}")
    }

    fun refreshBattery() {
        _batteryPercent.value = actionExecutor.getBatteryPercent()
    }

    fun refreshPermissions() {
        _permissions.value = PermissionHelper.buildChecklist(getApplication())
    }

    fun refreshWeather(city: String = preferences.value.userCity) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            _weatherState.value = repository.fetchWeatherForCity(city)
        }
    }

    fun getGreetingText(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun getTodayDayNumber(): String = SimpleDateFormat("dd", Locale.getDefault()).format(Date())
    fun getTodaySubtitle(): String = SimpleDateFormat("EEE MMM", Locale.getDefault()).format(Date())

    fun startOrInterruptVoice() {
        when (_activityState.value) {
            is AssistantActivityState.Listening -> {
                voiceEngine.stopListening()
                _activityState.value = AssistantActivityState.Idle
            }
            is AssistantActivityState.Speaking -> {
                // Barge-in interrupt: stop TTS and immediately start listening
                val langTag = when (preferences.value.language) {
                    ShivaLanguage.HINDI -> "hi-IN"
                    ShivaLanguage.ENGLISH -> "en-US"
                    ShivaLanguage.HINGLISH -> "en-IN"
                }
                voiceEngine.startListening(langTag)
            }
            else -> {
                val langTag = when (preferences.value.language) {
                    ShivaLanguage.HINDI -> "hi-IN"
                    ShivaLanguage.ENGLISH -> "en-US"
                    ShivaLanguage.HINGLISH -> "en-IN"
                }
                voiceEngine.startListening(langTag)
            }
        }
    }

    fun stopSpeaking() {
        voiceEngine.stopSpeaking()
    }

    fun speakText(text: String) {
        val voice = VoiceCatalog.byId(preferences.value.selectedVoiceId)
        voiceEngine.speak(text, voice)
    }

    fun previewVoice(preset: VoicePreset) {
        voiceEngine.speak(preset.sampleLine, preset)
        emitToast("Preview: ${preset.name} (${preset.roleLabel})")
    }

    fun sendUserMessage(
        text: String,
        autoSpeak: Boolean = false,
        switchToChat: Boolean = true,
        overrideImageUri: Uri? = null
    ) {
        val imageUri = overrideImageUri ?: _attachedImageUri.value
        val trimmed = text.trim()
        if (trimmed.isBlank() && imageUri == null) return

        val prompt = trimmed.ifBlank { "Is photo ko explain karo dost." }
        _attachedImageUri.value = null
        if (switchToChat) _currentDestination.value = ShivaDestination.CHAT

        viewModelScope.launch {
            repository.saveMessage(
                ChatMessageEntity(
                    role = "USER",
                    text = prompt,
                    moodName = _currentMood.value.name,
                    imageUri = imageUri?.toString()
                )
            )

            // Instant offline fast-path (skips network when no photo is attached)
            if (imageUri == null) {
                val offline = OfflineCommandParser.tryMatch(prompt)
                if (offline != null) {
                    var actionTag: String? = null
                    var finalReply = offline.replyText
                    if (offline.action != null) {
                        val res = actionExecutor.execute(offline.action)
                        actionTag = res.tag
                        finalReply = res.feedbackText
                        repository.logActivity(res.tag, res.feedbackText, if (res.success) "CHALU" else "APP + AI")
                        refreshBattery()
                    }
                    if (offline.saveMemoryContent != null) {
                        repository.addMemory("Saved Fact", offline.saveMemoryContent, "Note")
                        actionTag = "MEMORY"
                        repository.logActivity("Yaadein Saved", offline.saveMemoryContent, "NAYA")
                    }
                    _currentMood.value = offline.mood
                    repository.saveMessage(
                        ChatMessageEntity(
                            role = "SHIVA",
                            text = finalReply,
                            moodName = offline.mood.name,
                            actionTag = actionTag
                        )
                    )
                    if (autoSpeak) speakText(finalReply)
                    return@launch
                }
            }

            // Gemini AI via Firebase AI Logic
            _activityState.value = AssistantActivityState.Thinking
            _currentMood.value = ShivaMood.THINKING

            try {
                val bitmap = imageUri?.let { decodeScaledBitmap(it) }
                val history = buildRecentHistory()
                val topMemories = repository.getTopMemories()
                val reply = aiService.askStructured(
                    userMessage = prompt,
                    history = history,
                    prefs = preferences.value,
                    memories = topMemories,
                    attachedImage = bitmap,
                    onPartialUpdate = { partial ->
                        _activityState.value = AssistantActivityState.Streaming(partial)
                    }
                )

                var executedTag: String? = null
                var displayReply = reply.replyText

                if (reply.memoryToSaveContent != null) {
                    repository.addMemory(
                        title = reply.memoryToSaveTitle ?: "Yaad",
                        content = reply.memoryToSaveContent,
                        category = "Auto"
                    )
                    executedTag = "MEMORY"
                    repository.logActivity("Auto Memory", reply.memoryToSaveContent, "NAYA")
                } else if (reply.action != null) {
                    val result = actionExecutor.execute(reply.action)
                    executedTag = result.tag
                    displayReply = "$displayReply\n\n${result.feedbackText}"
                    repository.logActivity(result.tag, result.feedbackText, if (result.success) "CHALU" else "APP + AI")
                    refreshBattery()
                }

                _currentMood.value = reply.suggestedMood
                _activityState.value = AssistantActivityState.Idle

                repository.saveMessage(
                    ChatMessageEntity(
                        role = "SHIVA",
                        text = displayReply,
                        moodName = reply.suggestedMood.name,
                        actionTag = executedTag
                    )
                )
                if (autoSpeak) speakText(reply.replyText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI request failed", e)
                val errorMsg = e.localizedMessage ?: "Gemini connection failed. Network ya setup check karo."
                _activityState.value = AssistantActivityState.Error(errorMsg)
                repository.saveMessage(
                    ChatMessageEntity(
                        role = "SHIVA",
                        text = "Oops dost! $errorMsg",
                        moodName = ShivaMood.SAD.name,
                        isError = true
                    )
                )
                emitToast(errorMsg)
            }
        }
    }

    private fun buildRecentHistory(): List<Content> {
        val recent = messages.value.filter { !it.isError }.takeLast(8)
        return recent.map { msg ->
            if (msg.role == "USER") content("user") { text(msg.text) }
            else content("model") { text(msg.text) }
        }
    }

    private suspend fun decodeScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val resolver = getApplication<Application>().contentResolver
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
            val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            val maxDim = 1024
            val scaled = if (raw.width > maxDim || raw.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height)
                Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt(), (raw.height * ratio).toInt(), true)
            } else raw
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            val compressed = out.toByteArray()
            BitmapFactory.decodeByteArray(compressed, 0, compressed.size)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode attached image", e)
            null
        }
    }

    fun executeDirectAction(actionCode: String, target: String = "") {
        val res = actionExecutor.execute(com.example.data.model.ShivaActionPayload(actionCode, target))
        refreshBattery()
        emitToast(res.feedbackText)
        viewModelScope.launch {
            repository.logActivity(res.tag, res.feedbackText, if (res.success) "CHALU" else "APP + AI")
        }
    }

    fun triggerFeature(feature: UltraFeature) {
        when (feature.actionType) {
            com.example.data.model.FeatureActionType.TORCH -> executeDirectAction("TORCH_TOGGLE")
            com.example.data.model.FeatureActionType.BATTERY -> executeDirectAction("BATTERY_STATUS")
            com.example.data.model.FeatureActionType.VOLUME_UP -> executeDirectAction("VOLUME_UP")
            com.example.data.model.FeatureActionType.ALARM -> executeDirectAction("SET_ALARM", "07:00")
            com.example.data.model.FeatureActionType.MAPS -> executeDirectAction("OPEN_MAPS", feature.sampleCommand)
            com.example.data.model.FeatureActionType.WEB_SEARCH -> executeDirectAction("WEB_SEARCH", feature.sampleCommand)
            com.example.data.model.FeatureActionType.MUSIC -> executeDirectAction("PLAY_MUSIC", "")
            com.example.data.model.FeatureActionType.CLIPBOARD -> executeDirectAction("READ_CLIPBOARD")
            com.example.data.model.FeatureActionType.OPEN_CAMERA -> executeDirectAction("OPEN_CAMERA")
            com.example.data.model.FeatureActionType.DIAL_PROMPT -> executeDirectAction("DIAL_NUMBER", "")
            com.example.data.model.FeatureActionType.SMS_PROMPT -> executeDirectAction("COMPOSE_SMS", "")
            com.example.data.model.FeatureActionType.OPEN_SCAN -> navigateTo(ShivaDestination.SCAN)
            com.example.data.model.FeatureActionType.OPEN_YAADEIN -> navigateTo(ShivaDestination.YAADEIN)
            com.example.data.model.FeatureActionType.OPEN_SETTINGS,
            com.example.data.model.FeatureActionType.OPEN_VOICES -> navigateTo(ShivaDestination.SETTINGS)
            com.example.data.model.FeatureActionType.OPEN_DOCTOR -> navigateTo(ShivaDestination.FEATURE_DOCTOR)
            com.example.data.model.FeatureActionType.OPEN_SMART_HOME -> navigateTo(ShivaDestination.SMART_HOME)
            com.example.data.model.FeatureActionType.OPEN_GAMES -> toggleGamesDialog(true)
            com.example.data.model.FeatureActionType.OPEN_TERMINAL -> toggleTerminalDialog(true)
            com.example.data.model.FeatureActionType.TOGGLE_BUBBLE -> toggleFloatingBubble(!preferences.value.floatingBubbleEnabled)
            com.example.data.model.FeatureActionType.OPEN_APP_PROMPT -> sendUserMessage(feature.sampleCommand, autoSpeak = false)
            com.example.data.model.FeatureActionType.SET_MOOD_SAD -> {
                _currentMood.value = ShivaMood.SAD
                sendUserMessage(feature.sampleCommand, autoSpeak = true)
            }
            com.example.data.model.FeatureActionType.AI_PROMPT -> sendUserMessage(feature.sampleCommand, autoSpeak = false)
        }
    }

    fun toggleFloatingBubble(enable: Boolean) {
        val ctx = getApplication<Application>()
        if (enable && !PermissionHelper.canDrawOverlays(ctx)) {
            emitToast("Pehle 'Display over other apps' permission allow karo.")
            PermissionHelper.openOverlaySettings(ctx)
            return
        }
        viewModelScope.launch {
            repository.setFloatingBubbleEnabled(enable)
            if (enable) {
                FloatingBubbleService.start(ctx)
                emitToast("Floating Shiva Bubble chalu ho gaya! 💭")
                repository.logActivity("Floating Bubble", "Overlay pill started", "CHALU")
            } else {
                FloatingBubbleService.stop(ctx)
                emitToast("Floating Bubble band kar diya.")
            }
        }
    }

    // Memory CRUD
    fun addMemory(title: String, content: String, category: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.addMemory(title.trim(), content.trim(), category)
            repository.logActivity("Memory Saved", title.trim(), "CHALU")
            emitToast("Yaad save ho gayi! 🧠")
        }
    }

    fun updateMemory(memory: MemoryEntity) {
        viewModelScope.launch {
            repository.updateMemory(memory)
            emitToast("Yaad update ho gayi!")
        }
    }

    fun deleteMemory(memory: MemoryEntity) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
            emitToast("Yaad delete ho gayi.")
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearMessages()
            emitToast("Chat history clear ho gayi.")
        }
    }

    fun clearActivityLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            emitToast("Activity logs cleared.")
        }
    }

    // Preferences
    fun selectVoice(voice: VoicePreset) {
        viewModelScope.launch {
            repository.setVoiceId(voice.id)
            emitToast("Active voice: ${voice.name}")
        }
    }

    fun selectPersonality(personality: ShivaPersonality) {
        viewModelScope.launch {
            repository.setPersonality(personality)
            emitToast("Personality: ${personality.label}")
        }
    }

    fun selectLanguage(language: ShivaLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
            emitToast("Language: ${language.label}")
        }
    }

    fun setHonestyMode(enabled: Boolean) {
        viewModelScope.launch { repository.setHonestyMode(enabled) }
    }

    fun setEmotionalMode(enabled: Boolean) {
        viewModelScope.launch { repository.setEmotionalMode(enabled) }
    }

    fun updateCity(city: String) {
        viewModelScope.launch {
            repository.setUserCity(city)
            refreshWeather(city)
            emitToast("Mausam city updated: $city")
        }
    }

    fun updateSmartHomeWebhook(url: String) {
        viewModelScope.launch {
            repository.setSmartHomeWebhookUrl(url)
            emitToast("Smart Home webhook saved!")
        }
    }

    fun triggerSmartHomeDevice(deviceName: String) {
        val url = preferences.value.smartHomeWebhookUrl
        viewModelScope.launch {
            val result = repository.sendSmartHomeWebhook(url, deviceName)
            result.onSuccess {
                emitToast(it)
                repository.logActivity("Smart Home", it, "APP + AI")
            }.onFailure {
                emitToast(it.localizedMessage ?: "Webhook failed")
            }
        }
    }

    private fun emitToast(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    override fun onCleared() {
        voiceEngine.release()
        super.onCleared()
    }
}
