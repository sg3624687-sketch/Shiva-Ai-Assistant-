package com.example.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.model.PermissionCheckItem

object PermissionHelper {

    fun hasRecordAudio(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    fun hasCamera(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun hasNotifications(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(PowerManager::class.java)
        return pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    fun buildChecklist(context: Context): List<PermissionCheckItem> = listOf(
        PermissionCheckItem(
            id = "mic",
            title = "Microphone (Voice Chat)",
            description = "SHIVA orb aur voice commands sunne ke liye zaroori.",
            isGranted = hasRecordAudio(context),
            isSystemSetting = false,
            actionLabel = if (hasRecordAudio(context)) "Active" else "Allow"
        ),
        PermissionCheckItem(
            id = "camera",
            title = "Camera (Live Vision & Torch)",
            description = "Camera capture aur photo vision ke liye helpful.",
            isGranted = hasCamera(context),
            isSystemSetting = false,
            actionLabel = if (hasCamera(context)) "Active" else "Allow"
        ),
        PermissionCheckItem(
            id = "notifications",
            title = "Notifications",
            description = "Floating bubble service aur reminders dikhane ke liye.",
            isGranted = hasNotifications(context),
            isSystemSetting = false,
            actionLabel = if (hasNotifications(context)) "Active" else "Allow"
        ),
        PermissionCheckItem(
            id = "overlay",
            title = "Display Over Other Apps",
            description = "Gemini jaisa draggable Floating Shiva Bubble chalane ke liye.",
            isGranted = canDrawOverlays(context),
            isSystemSetting = true,
            actionLabel = if (canDrawOverlays(context)) "Active" else "Open"
        ),
        PermissionCheckItem(
            id = "battery",
            title = "Battery Optimization Exemption",
            description = "Shiva ko background me band hone se bachane ke liye.",
            isGranted = isIgnoringBatteryOptimizations(context),
            isSystemSetting = true,
            actionLabel = if (isIgnoringBatteryOptimizations(context)) "Active" else "Open"
        ),
        PermissionCheckItem(
            id = "accessibility",
            title = "Accessibility Service (Manual Setup)",
            description = "Advanced UI automation (app close, quick tiles) Android settings se user control me hota hai.",
            isGranted = false,
            isSystemSetting = true,
            actionLabel = "Settings"
        ),
        PermissionCheckItem(
            id = "assistant",
            title = "Default Assistant Role (ASSIST)",
            description = "Power button hold / corner swipe se Shiva kholne ke liye Android settings me select karein.",
            isGranted = false,
            isSystemSetting = true,
            actionLabel = "Settings"
        )
    )

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openDefaultAssistantSettings(context: Context) {
        val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
