package com.example.data.model

enum class ShivaMood(
    val displayTitle: String,
    val subtitle: String,
    val emoji: String,
    val showHeart: Boolean = false
) {
    PYAAR("Pyaar", "Sab badhiya", "💕", showHeart = true),
    HAPPY("Khush", "Mast mood!", "😊"),
    LISTENING("Sun raha", "Bolo dost...", "👂"),
    THINKING("Soch raha", "Ek sec...", "🤔"),
    TALKING("Bol raha", "Sunna dhyaan se", "🗣️"),
    STUDY("Study", "Full focus mode", "📚"),
    SAD("Udaas", "Mat jao yaar", "🥺"),
    SHY("Shy", "Arre thanks!", "☺️"),
    CHEER("Josh!", "Kamaal kar diya!", "🎉")
}

enum class ShivaPersonality(
    val label: String,
    val description: String,
    val systemHint: String
) {
    DOST(
        "Dost Mode",
        "Friendly Hinglish buddy, warm aur helpful",
        "Talk like a warm, helpful close friend in natural Hinglish. Keep replies crisp, upbeat, and human."
    ),
    GIRLFRIEND(
        "Care Mode",
        "Sweet, caring companion tone",
        "Talk with an extra sweet, gentle, and caring companion vibe in Hinglish, always respectful and cheerful."
    ),
    STUDY_COACH(
        "Study Coach",
        "Clear notes, quizzes & exam focus",
        "Act as a sharp, encouraging study coach in Hinglish. Break answers into simple steps and offer quick revision tips."
    ),
    JARVIS_PRO(
        "Jarvis Pro",
        "Direct, sharp, executive assistant",
        "Respond like a crisp, intelligent, calm personal AI executive assistant named Shiva. Concise, smart, zero fluff."
    ),
    PLAYFUL(
        "Masti Mode",
        "Witty jokes, games & playful banter",
        "Respond with witty, light-hearted humor and playful Hinglish energy while still answering accurately."
    )
}

enum class ShivaLanguage(val label: String, val instruction: String) {
    HINGLISH("Hinglish", "Always reply in natural, easy Hinglish (Hindi written in English script, mixed with simple English words)."),
    HINDI("Hindi", "Always reply in natural, clear Hindi (Devanagari script)."),
    ENGLISH("English", "Always reply in clear, friendly, concise English.")
}

enum class VoiceGender(val label: String) {
    GIRL("Girls (5)"),
    BOY("Boys (5)")
}

data class VoicePreset(
    val id: String,
    val name: String,
    val gender: VoiceGender,
    val roleLabel: String,
    val localeTag: String,
    val pitch: Float,
    val speechRate: Float,
    val sampleLine: String
)

enum class FeatureStatus(val badgeText: String) {
    CHALU("CHALU"),
    NAYA("NAYA"),
    APP_AI("APP + AI")
}

enum class FeatureActionType {
    AI_PROMPT,
    TORCH,
    BATTERY,
    VOLUME_UP,
    ALARM,
    MAPS,
    OPEN_SCAN,
    OPEN_YAADEIN,
    OPEN_SETTINGS,
    OPEN_VOICES,
    OPEN_DOCTOR,
    TOGGLE_BUBBLE,
    OPEN_GAMES,
    OPEN_TERMINAL,
    OPEN_SMART_HOME,
    DIAL_PROMPT,
    SMS_PROMPT,
    MUSIC,
    WEB_SEARCH,
    CLIPBOARD,
    OPEN_CAMERA,
    OPEN_APP_PROMPT,
    SET_MOOD_SAD
}

data class UltraFeature(
    val id: Int,
    val category: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val status: FeatureStatus,
    val sampleCommand: String,
    val actionType: FeatureActionType = FeatureActionType.AI_PROMPT,
    val permissionNote: String? = null
)

enum class ShivaDestination {
    HOME,
    SCAN,
    YAADEIN,
    CHAT,
    ULTRA_FEATURES,
    SETTINGS,
    FEATURE_DOCTOR,
    SMART_HOME,
    RULES,
    PRIVACY,
    ABOUT
}

data class PermissionCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val isSystemSetting: Boolean,
    val actionLabel: String
)

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Loaded(val tempCelsius: Int, val city: String, val condition: String) : WeatherUiState
    data class Unavailable(val reason: String) : WeatherUiState
}

sealed interface AssistantActivityState {
    data object Idle : AssistantActivityState
    data class Listening(val partialText: String) : AssistantActivityState
    data object Thinking : AssistantActivityState
    data class Streaming(val text: String) : AssistantActivityState
    data class Speaking(val text: String) : AssistantActivityState
    data class Error(val message: String) : AssistantActivityState
}

data class ShivaActionPayload(
    val action: String,
    val target: String = "",
    val value: String = ""
)

data class ShivaPreferencesState(
    val selectedVoiceId: String = "aanya",
    val personality: ShivaPersonality = ShivaPersonality.DOST,
    val language: ShivaLanguage = ShivaLanguage.HINGLISH,
    val honestyMode: Boolean = true,
    val emotionalMode: Boolean = true,
    val floatingBubbleEnabled: Boolean = false,
    val userCity: String = "Jaipur",
    val smartHomeWebhookUrl: String = ""
)
