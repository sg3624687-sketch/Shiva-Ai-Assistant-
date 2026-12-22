package com.example.platform

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import com.example.data.model.ShivaActionPayload
import java.net.URLEncoder

private const val TAG = "PhoneActionExecutor"

data class ActionResult(
    val success: Boolean,
    val tag: String,
    val feedbackText: String
)

class PhoneActionExecutor(private val context: Context) {

    private var torchEnabled = false

    fun getBatteryPercent(): Int {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level >= 0 && scale > 0) {
            return (level * 100f / scale.toFloat()).toInt()
        }
        val bm = context.getSystemService(BatteryManager::class.java)
        return bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
    }

    fun execute(payload: ShivaActionPayload): ActionResult {
        return when (payload.action.uppercase()) {
            "TORCH_ON" -> setTorch(true)
            "TORCH_OFF" -> setTorch(false)
            "TORCH_TOGGLE" -> setTorch(!torchEnabled)
            "BATTERY_STATUS" -> {
                val pct = getBatteryPercent()
                ActionResult(true, "BATTERY", "Battery abhi $pct% hai dost! 🔋")
            }
            "VOLUME_UP" -> adjustVolume(AudioManager.ADJUST_RAISE)
            "VOLUME_DOWN" -> adjustVolume(AudioManager.ADJUST_LOWER)
            "SET_ALARM" -> openAlarm(payload.target)
            "OPEN_APP" -> openAppByName(payload.target)
            "OPEN_MAPS" -> openMaps(payload.target)
            "WEB_SEARCH" -> webSearch(payload.target)
            "PLAY_MUSIC" -> openMusic(payload.target)
            "DIAL_NUMBER" -> openDialer(payload.target)
            "COMPOSE_SMS" -> composeSms(payload.target, payload.value)
            "OPEN_CAMERA" -> openCamera()
            "READ_CLIPBOARD" -> readClipboard()
            else -> ActionResult(false, payload.action, "Ye action abhi supported nahi hai.")
        }
    }

    fun setTorch(on: Boolean): ActionResult {
        return try {
            val cameraManager = context.getSystemService(CameraManager::class.java)
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return ActionResult(false, "TORCH", "Is device par flashlight nahi mili.")
            cameraManager.setTorchMode(cameraId, on)
            torchEnabled = on
            ActionResult(
                true,
                if (on) "TORCH_ON" else "TORCH_OFF",
                if (on) "Torch chalu kar di! 🔦" else "Torch band kar di!"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Torch toggle failed", e)
            ActionResult(false, "TORCH", "Torch control fail hua: ${e.localizedMessage}")
        }
    }

    private fun adjustVolume(direction: Int): ActionResult {
        return try {
            val audio = context.getSystemService(AudioManager::class.java)
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
            val msg = if (direction == AudioManager.ADJUST_RAISE) "Volume badha diya! 🔊" else "Volume kam kar diya! 🔉"
            ActionResult(true, "VOLUME", msg)
        } catch (e: Exception) {
            ActionResult(false, "VOLUME", "Volume change nahi ho paya.")
        }
    }

    private fun openAlarm(timeHint: String): ActionResult {
        val (hour, minute) = parseTimeHint(timeHint)
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Shiva AI Reminder")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntentSafe(
            intent,
            "ALARM",
            "Alarm set screen khol diya (${String.format("%02d:%02d", hour, minute)})! ⏰",
            "Alarm app nahi mila."
        )
    }

    private fun parseTimeHint(hint: String): Pair<Int, Int> {
        val match = Regex("(\\d{1,2})(?::(\\d{2}))?").find(hint)
        val h = match?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
        val m = match?.groupValues?.get(2)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return h to m
    }

    private fun openAppByName(nameRaw: String): ActionResult {
        val target = nameRaw.trim().lowercase()
        if (target.isBlank()) return ActionResult(false, "OPEN_APP", "Kis app ko kholna hai?")

        if (target.contains("setting")) {
            return launchIntentSafe(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                "OPEN_APP", "Settings khol di!", "Settings nahi khul saki."
            )
        }
        if (target.contains("camera")) return openCamera()
        if (target.contains("map")) return openMaps("")

        val knownPackages = mapOf(
            "whatsapp" to "com.whatsapp",
            "youtube" to "com.google.android.youtube",
            "instagram" to "com.instagram.android",
            "chrome" to "com.android.chrome",
            "spotify" to "com.spotify.music",
            "gmail" to "com.google.android.gm",
            "telegram" to "org.telegram.messenger",
            "calculator" to "com.google.android.calculator"
        )
        knownPackages.entries.firstOrNull { target.contains(it.key) }?.let { (_, pkg) ->
            context.packageManager.getLaunchIntentForPackage(pkg)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return launchIntentSafe(intent, "OPEN_APP", "$nameRaw khol diya! 🚀", "$nameRaw installed nahi hai.")
            }
        }

        // Dynamic installed launcher app search
        val mainIntent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = context.packageManager.queryIntentActivities(mainIntent, 0)
        val matched = apps.firstOrNull { info ->
            val label = info.loadLabel(context.packageManager).toString().lowercase()
            label.contains(target) || info.activityInfo.packageName.lowercase().contains(target)
        }
        if (matched != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(matched.activityInfo.packageName)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val appLabel = matched.loadLabel(context.packageManager).toString()
                return launchIntentSafe(launch, "OPEN_APP", "$appLabel khol diya! 🚀", "App launch fail hua.")
            }
        }
        return ActionResult(false, "OPEN_APP", "\"$nameRaw\" phone me nahi mila.")
    }

    private fun openMaps(query: String): ActionResult {
        val uri = if (query.isBlank()) {
            Uri.parse("geo:0,0?q=near+me")
        } else {
            Uri.parse("geo:0,0?q=${URLEncoder.encode(query, "UTF-8")}")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val label = if (query.isBlank()) "Maps khol diya! 📍" else "Maps me \"$query\" dhoond raha hoon! 📍"
        return launchIntentSafe(intent, "MAPS", label, "Maps app nahi mila.")
    }

    private fun webSearch(query: String): ActionResult {
        val q = query.trim().ifBlank { "latest news" }
        val uri = Uri.parse("https://www.google.com/search?q=${URLEncoder.encode(q, "UTF-8")}")
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntentSafe(intent, "WEB_SEARCH", "Browser me \"$q\" search kar raha hoon! 🔎", "Browser nahi mila.")
    }

    private fun openMusic(query: String): ActionResult {
        val intent = if (query.isNotBlank()) {
            Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
                putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
                putExtra(android.app.SearchManager.QUERY, query)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val res = launchIntentSafe(intent, "MUSIC", "Music chala raha hoon! 🎵", "Music app nahi mila.")
        return if (res.success) res else webSearch("${query.ifBlank { "relaxing hindi songs" }} youtube music")
    }

    private fun openDialer(number: String): ActionResult {
        val clean = number.replace(Regex("[^0-9+]"), "")
        val uri = Uri.parse("tel:$clean")
        val intent = Intent(Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntentSafe(intent, "DIAL", "Dialer khol diya! 📞", "Phone dialer nahi khul saka.")
    }

    private fun composeSms(number: String, body: String): ActionResult {
        val clean = number.replace(Regex("[^0-9+]"), "")
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean")).apply {
            if (body.isNotBlank()) putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntentSafe(intent, "SMS", "SMS composer khol diya! 📩", "SMS app nahi mila.")
    }

    private fun openCamera(): ActionResult {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntentSafe(intent, "CAMERA", "Camera khol diya! 📷", "Camera app nahi mila.")
    }

    private fun readClipboard(): ActionResult {
        val cm = context.getSystemService(ClipboardManager::class.java)
        val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        return if (clip.isBlank()) {
            ActionResult(true, "CLIPBOARD", "Clipboard abhi khali hai dost.")
        } else {
            ActionResult(true, "CLIPBOARD", "Clipboard me ye likha hai:\n\"${clip.take(300)}\"")
        }
    }

    private fun launchIntentSafe(
        intent: Intent,
        tag: String,
        successMsg: String,
        failMsg: String
    ): ActionResult {
        return try {
            context.startActivity(intent)
            ActionResult(true, tag, successMsg)
        } catch (e: Exception) {
            Log.w(TAG, "Intent failed for $tag", e)
            ActionResult(false, tag, failMsg)
        }
    }
}
