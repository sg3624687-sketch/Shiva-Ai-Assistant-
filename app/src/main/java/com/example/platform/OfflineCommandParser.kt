package com.example.platform

import com.example.data.model.ShivaActionPayload
import com.example.data.model.ShivaMood
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OfflineMatch(
    val replyText: String,
    val mood: ShivaMood,
    val action: ShivaActionPayload? = null,
    val saveMemoryContent: String? = null
)

object OfflineCommandParser {

    fun tryMatch(rawInput: String): OfflineMatch? {
        val text = rawInput.trim()
        val lower = text.lowercase(Locale.getDefault())

        // Torch ON / OFF
        if ((lower.contains("torch") || lower.contains("flashlight") || lower.contains("flash")) &&
            (lower.contains("on") || lower.contains("chalu") || lower.contains("jala") || lower.contains("karo")) &&
            !lower.contains("band") && !lower.contains("off")
        ) {
            return OfflineMatch("Torch chalu kar raha hoon dost! 🔦", ShivaMood.HAPPY, ShivaActionPayload("TORCH_ON"))
        }
        if ((lower.contains("torch") || lower.contains("flashlight") || lower.contains("flash")) &&
            (lower.contains("off") || lower.contains("band") || lower.contains("bujha"))
        ) {
            return OfflineMatch("Torch band kar di!", ShivaMood.HAPPY, ShivaActionPayload("TORCH_OFF"))
        }

        // Battery
        if (lower.contains("battery") || lower.contains("charging") || lower.contains("energy kitni")) {
            return OfflineMatch("Battery status check kar raha hoon...", ShivaMood.HAPPY, ShivaActionPayload("BATTERY_STATUS"))
        }

        // Time / Date
        if (lower == "time" || lower.contains("time kya") || lower.contains("samay kya") || lower.contains("kitne baje")) {
            val now = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            return OfflineMatch("Abhi **$now** baj rahe hain dost! ⏰", ShivaMood.HAPPY)
        }
        if (lower.contains("aaj ki date") || lower.contains("tarikh kya") || lower.contains("today date")) {
            val today = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())
            return OfflineMatch("Aaj **$today** hai dost! 📅", ShivaMood.HAPPY)
        }

        // Volume
        if (lower.contains("volume badhao") || lower.contains("volume up") || lower.contains("awaaz badhao")) {
            return OfflineMatch("Volume badha raha hoon! 🔊", ShivaMood.HAPPY, ShivaActionPayload("VOLUME_UP"))
        }
        if (lower.contains("volume kam") || lower.contains("volume down") || lower.contains("awaaz kam")) {
            return OfflineMatch("Volume kam kar raha hoon! 🔉", ShivaMood.HAPPY, ShivaActionPayload("VOLUME_DOWN"))
        }

        // Clipboard
        if (lower.contains("clipboard")) {
            return OfflineMatch("Clipboard dekh raha hoon...", ShivaMood.THINKING, ShivaActionPayload("READ_CLIPBOARD"))
        }

        // Alarm
        if (lower.contains("alarm")) {
            val timeMatch = Regex("(\\d{1,2}(?::\\d{2})?)").find(lower)?.value.orEmpty()
            return OfflineMatch("Alarm screen khol raha hoon dost! ⏰", ShivaMood.HAPPY, ShivaActionPayload("SET_ALARM", target = timeMatch))
        }

        // Explicit open app commands: "whatsapp kholo" / "open youtube"
        val kholoMatch = Regex("^([a-zA-Z0-9 ]+?)\\s+(kholo|open karo|chalu karo)$").find(lower)
        if (kholoMatch != null) {
            val target = kholoMatch.groupValues[1].trim()
            if (target in listOf("map", "maps")) {
                return OfflineMatch("Maps khol raha hoon! 📍", ShivaMood.HAPPY, ShivaActionPayload("OPEN_MAPS"))
            }
            if (target in listOf("bubble", "floating bubble")) {
                return OfflineMatch("Floating Bubble Settings me jaakar toggle karo!", ShivaMood.HAPPY)
            }
            if (target.length in 3..25 && !target.contains("yaadein") && !target.contains("settings") && !target.contains("doctor")) {
                return OfflineMatch("$target khol raha hoon! 🚀", ShivaMood.HAPPY, ShivaActionPayload("OPEN_APP", target = target))
            }
        }
        val openPrefix = Regex("^open\\s+([a-zA-Z0-9 ]+)$").find(lower)
        if (openPrefix != null) {
            val target = openPrefix.groupValues[1].trim()
            if (target.length in 3..25) {
                return OfflineMatch("$target khol raha hoon! 🚀", ShivaMood.HAPPY, ShivaActionPayload("OPEN_APP", target = target))
            }
        }

        // Quick memory save: "yaad rakhna ..."
        val rememberMatch = Regex("^(?:yaad rakhna|remember(?: that)?)\\s+(.+)$", RegexOption.IGNORE_CASE).find(text)
        if (rememberMatch != null) {
            val note = rememberMatch.groupValues[1].trim()
            if (note.isNotBlank()) {
                return OfflineMatch(
                    "Pakka dost! Yaadein me save kar liya: \"$note\" 📝",
                    ShivaMood.PYAAR,
                    saveMemoryContent = note
                )
            }
        }

        return null
    }
}
