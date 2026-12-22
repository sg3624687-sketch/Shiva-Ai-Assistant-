package com.example.platform

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.model.VoicePreset
import java.util.Locale
import java.util.UUID

private const val TAG = "ShivaVoiceEngine"

class ShivaVoiceEngine(
    private val context: Context,
    private val onListeningPartial: (String) -> Unit,
    private val onListeningFinal: (String) -> Unit,
    private val onListeningError: (String) -> Unit,
    private val onSpeakingStateChanged: (Boolean, String) -> Unit
) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var lastSpokenText: String = ""

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        onSpeakingStateChanged(true, lastSpokenText)
                    }

                    override fun onDone(utteranceId: String?) {
                        onSpeakingStateChanged(false, "")
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakingStateChanged(false, "")
                    }
                })
                Log.d(TAG, "TTS initialized successfully.")
            } else {
                Log.w(TAG, "TTS initialization failed: $status")
            }
        }
    }

    fun speak(text: String, preset: VoicePreset) {
        val clean = text
            .replace(Regex("[*_`#]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (clean.isBlank()) return
        if (!ttsReady) {
            Log.w(TAG, "TTS not ready yet.")
            return
        }
        stopSpeaking()
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(preset.localeTag)
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.forLanguageTag("en-IN"))
        }
        engine.setPitch(preset.pitch.coerceIn(0.6f, 1.5f))
        engine.setSpeechRate(preset.speechRate.coerceIn(0.7f, 1.4f))

        // Try matching a voice gender/locale if available on the device engine
        val targetIsFemale = preset.gender.name == "GIRL"
        val matchingVoice = runCatching {
            engine.voices?.firstOrNull { v ->
                val vName = v.name.lowercase()
                val sameLang = v.locale.language == locale.language
                val genderHint = if (targetIsFemale) {
                    vName.contains("female") || vName.contains("f_") || vName.contains("swara") || vName.contains("neerja") || vName.contains("sfg")
                } else {
                    vName.contains("male") || vName.contains("m_") || vName.contains("madhur") || vName.contains("prabhat") || vName.contains("sfb")
                }
                sameLang && genderHint
            }
        }.getOrNull()
        if (matchingVoice != null) {
            engine.voice = matchingVoice
        }

        lastSpokenText = clean
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        tts?.stop()
        onSpeakingStateChanged(false, "")
    }

    fun startListening(languageTag: String = "en-IN") {
        // Barge-in: immediately interrupt TTS whenever mic starts listening
        stopSpeaking()

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onListeningError("Is device par Speech Recognition available nahi hai.")
            return
        }

        stopListening()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onListeningPartial("Sun raha hoon dost...")
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio capture error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission chahiye."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network slow hai. Type karke try karo."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Awaaz samajh nahi aayi. Phir se bolo!"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Kuch sunai nahi diya."
                        else -> "Mic error ($error). Dobara try karo."
                    }
                    onListeningError(msg)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull()?.trim().orEmpty()
                    if (best.isNotBlank()) onListeningFinal(best)
                    else onListeningError("Awaaz samajh nahi aayi.")
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull()?.trim().orEmpty()
                    if (partial.isNotBlank()) onListeningPartial(partial)
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            onListeningError("Mic start nahi ho saka: ${e.localizedMessage}")
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        tts?.shutdown()
        tts = null
    }
}
