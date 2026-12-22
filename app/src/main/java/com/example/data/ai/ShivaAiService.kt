package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.MemoryEntity
import com.example.data.model.ShivaActionPayload
import com.example.data.model.ShivaMood
import com.example.data.model.ShivaPreferencesState
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ShivaAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class ShivaAiReply(
    val replyText: String,
    val suggestedMood: ShivaMood,
    val action: ShivaActionPayload?,
    val memoryToSaveTitle: String? = null,
    val memoryToSaveContent: String? = null
)

class ShivaAiService {

    private val actionSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Warm, concise assistant reply to the user"),
            "mood" to Schema.enumeration(
                values = listOf("PYAAR", "HAPPY", "STUDY", "SAD", "SHY", "CHEER", "THINKING"),
                description = "Companion mood reflecting the emotional tone of the reply"
            ),
            "action" to Schema.enumeration(
                values = listOf(
                    "NONE", "OPEN_APP", "TORCH_ON", "TORCH_OFF", "BATTERY_STATUS",
                    "VOLUME_UP", "VOLUME_DOWN", "SET_ALARM", "OPEN_MAPS",
                    "WEB_SEARCH", "PLAY_MUSIC", "DIAL_NUMBER", "COMPOSE_SMS", "SAVE_MEMORY"
                ),
                description = "Optional Android phone action to run alongside the reply"
            ),
            "target" to Schema.string(
                description = "Optional target like app name, map query, search query, phone number, alarm time HH:mm, or memory title",
                nullable = true
            ),
            "value" to Schema.string(
                description = "Optional extra text like SMS body or memory content",
                nullable = true
            )
        ),
        optionalProperties = listOf("target", "value")
    )

    private fun buildSystemPrompt(
        prefs: ShivaPreferencesState,
        memories: List<MemoryEntity>
    ): String {
        val memoryBlock = if (memories.isEmpty()) {
            "No saved personal memories yet."
        } else {
            memories.take(12).joinToString("\n") { "- ${it.title}: ${it.content}" }
        }
        val honestyRule = if (prefs.honestyMode) {
            "HONESTY MODE ON: If you genuinely do not know a fact, say clearly 'pata nahi' / 'I don't know' instead of inventing facts."
        } else {
            "You may offer best-effort guesses clearly labeled as estimates."
        }
        val emotionalRule = if (prefs.emotionalMode) {
            "EMOTIONAL MODE ON: If the user says bye/goodbye/uninstall, act briefly sad (mood=SAD) and kindly ask them to stay. If they say they're staying or compliment you, respond warmly (mood=PYAAR or CHEER)."
        } else {
            "Keep emotions balanced and neutral."
        }
        return """
            You are Shiva (Shiva AI), a warm, smart, trustworthy personal Android companion assistant.
            Never refer to yourself as "SK AI" or mention any other assistant creator.
            ${prefs.language.instruction}
            ${prefs.personality.systemHint}
            $honestyRule
            $emotionalRule
            Keep replies concise (2-5 sentences unless user asks for detailed notes/code/plan).
            When the user clearly requests a phone action (open an app, turn torch on/off, check battery, adjust volume, set alarm, open maps, search web, play music, dial/sms, or remember a personal fact), set the matching `action` field and fill `target`/`value`. Otherwise set `action` to `NONE`.
            Saved User Memories (Yaadein):
            $memoryBlock
        """.trimIndent()
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = actionSchema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private fun createStreamingModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun askStructured(
        userMessage: String,
        history: List<Content>,
        prefs: ShivaPreferencesState,
        memories: List<MemoryEntity>,
        attachedImage: Bitmap? = null,
        onPartialUpdate: ((String) -> Unit)? = null
    ): ShivaAiReply {
        val sysPrompt = buildSystemPrompt(prefs, memories)

        // Vision multimodal calls stream text smoothly for snappy first-token display
        if (attachedImage != null) {
            val primary = createStreamingModel(PRIMARY_MODEL, ThinkingLevel.LOW, sysPrompt)
            val fallback = createStreamingModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sysPrompt)
            val text = runWithFallback(primary, fallback) { model ->
                val buffer = StringBuilder()
                val promptContent = content {
                    image(attachedImage)
                    text(userMessage.ifBlank { "Is photo ko clearly Hinglish me explain karo aur agar koi text/QR/object ho to batao." })
                }
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onPartialUpdate?.invoke(buffer.toString())
                    }
                }
                buffer.toString()
            }
            if (text.isBlank()) throw IllegalStateException("Gemini returned an empty response.")
            return ShivaAiReply(
                replyText = text.trim(),
                suggestedMood = ShivaMood.THINKING,
                action = null
            )
        }

        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sysPrompt)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sysPrompt)

        val jsonText = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            val chat = model.startChat(history = history)
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Shiva received an empty response from Gemini.")
        }

        val json = JSONObject(jsonText)
        val reply = json.optString("reply").ifBlank { "Samajh aa gaya dost!" }
        val moodStr = json.optString("mood", "HAPPY")
        val mood = runCatching { ShivaMood.valueOf(moodStr) }.getOrDefault(ShivaMood.HAPPY)
        val actionStr = json.optString("action", "NONE")
        val target = json.optString("target", "").takeUnless { it == "null" }.orEmpty()
        val value = json.optString("value", "").takeUnless { it == "null" }.orEmpty()

        val payload = if (actionStr != "NONE" && actionStr.isNotBlank()) {
            ShivaActionPayload(action = actionStr, target = target, value = value)
        } else null

        val memTitle = if (actionStr == "SAVE_MEMORY") target.ifBlank { "Saved Note" } else null
        val memContent = if (actionStr == "SAVE_MEMORY") value.ifBlank { userMessage } else null

        return ShivaAiReply(
            replyText = reply,
            suggestedMood = mood,
            action = payload,
            memoryToSaveTitle = memTitle,
            memoryToSaveContent = memContent
        )
    }
}
