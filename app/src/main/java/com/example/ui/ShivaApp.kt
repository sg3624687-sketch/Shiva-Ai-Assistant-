package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ShivaDestination
import com.example.data.model.ShivaPersonality
import com.example.data.model.VoiceCatalog
import com.example.platform.PermissionHelper
import com.example.ui.components.FrostSkyBackground
import com.example.ui.components.ShivaBottomBar
import com.example.ui.components.ShivaNavigationRail
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.FeatureDoctorScreen
import com.example.ui.screens.GamesWithShivaDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.NotificationsActivitySheet
import com.example.ui.screens.ScanVisionScreen
import com.example.ui.screens.SettingsVoicesScreen
import com.example.ui.screens.ShivaDrawerContent
import com.example.ui.screens.SmartHomeScreen
import com.example.ui.screens.TerminalCommandDialog
import com.example.ui.screens.UltraFeaturesScreen
import com.example.ui.screens.YaadeinScreen
import com.example.viewmodel.ShivaViewModel
import kotlinx.coroutines.launch

@Composable
fun ShivaApp(vm: ShivaViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val destination by vm.currentDestination.collectAsStateWithLifecycle()
    val activityState by vm.activityState.collectAsStateWithLifecycle()
    val currentMood by vm.currentMood.collectAsStateWithLifecycle()
    val batteryPercent by vm.batteryPercent.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()
    val attachedImageUri by vm.attachedImageUri.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val permissions by vm.permissions.collectAsStateWithLifecycle()
    val showNotifSheet by vm.showNotificationsSheet.collectAsStateWithLifecycle()
    val showGames by vm.showGamesDialog.collectAsStateWithLifecycle()
    val showTerminal by vm.showTerminalDialog.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back button closes drawer first, otherwise returns to Home
    BackHandler(enabled = drawerState.isOpen || destination != ShivaDestination.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            vm.navigateTo(ShivaDestination.HOME)
        }
    }

    // Runtime permission launchers
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.refreshPermissions()
        if (granted) {
            vm.startOrInterruptVoice()
        } else {
            scope.launch { snackbarHostState.showSnackbar("Voice chat ke liye Microphone permission allow karo.") }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.refreshPermissions()
        if (granted) {
            vm.executeDirectAction("OPEN_CAMERA")
        } else {
            scope.launch { snackbarHostState.showSnackbar("Camera kholne ke liye permission chahiye.") }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        vm.refreshPermissions()
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            vm.setAttachedImage(uri)
        }
    }

    val triggerVoiceOrb: () -> Unit = {
        if (PermissionHelper.hasRecordAudio(context)) {
            vm.startOrInterruptVoice()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val activeVoiceName = remember(prefs.selectedVoiceId) {
        VoiceCatalog.byId(prefs.selectedVoiceId).name
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ShivaDrawerContent(
                currentDestination = destination,
                onNavigate = { vm.navigateTo(it) },
                onOpenGames = { vm.toggleGamesDialog(true) },
                onOpenTerminal = { vm.toggleTerminalDialog(true) },
                onSendPrompt = { vm.sendUserMessage(it) },
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        FrostSkyBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 680.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        ShivaNavigationRail(
                            currentDestination = destination,
                            onNavigate = { vm.navigateTo(it) },
                            onVoiceOrbClick = triggerVoiceOrb
                        )
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.padding(bottom = if (useNavRail) 12.dp else 94.dp)
                            )
                        },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (destination) {
                                ShivaDestination.HOME -> HomeScreen(
                                    greeting = vm.getGreetingText(),
                                    batteryPercent = batteryPercent,
                                    dayNumber = vm.getTodayDayNumber(),
                                    daySubtitle = vm.getTodaySubtitle(),
                                    currentMood = currentMood,
                                    activityState = activityState,
                                    weatherState = weatherState,
                                    attachedImageUri = attachedImageUri,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onOpenNotifications = { vm.toggleNotificationsSheet(true) },
                                    onAvatarTap = triggerVoiceOrb,
                                    onMusicClick = { vm.executeDirectAction("PLAY_MUSIC") },
                                    onStudyClick = {
                                        vm.selectPersonality(ShivaPersonality.STUDY_COACH)
                                        vm.sendUserMessage("Study Coach mode active! Mujhe kisi topic ke smart notes banane me madad karo.")
                                    },
                                    onSketchClick = {
                                        vm.sendUserMessage("Mujhe ek creative sketch / design idea aur prompt suggest karo!")
                                    },
                                    onWeatherClick = { vm.refreshWeather() },
                                    onMoodClick = { vm.cycleMood() },
                                    onAttachClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onClearAttachment = { vm.setAttachedImage(null) },
                                    onSendPrompt = { vm.sendUserMessage(it) }
                                )

                                ShivaDestination.CHAT -> ChatScreen(
                                    messages = messages,
                                    activityState = activityState,
                                    activeVoiceName = activeVoiceName,
                                    attachedImageUri = attachedImageUri,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onClearChat = { vm.clearChatHistory() },
                                    onAttachClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onClearAttachment = { vm.setAttachedImage(null) },
                                    onVoiceClick = triggerVoiceOrb,
                                    onSpeakMessage = { vm.speakText(it) },
                                    onSendMessage = { vm.sendUserMessage(it) }
                                )

                                ShivaDestination.SCAN -> ScanVisionScreen(
                                    attachedImageUri = attachedImageUri,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onPickPhoto = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onOpenCamera = {
                                        if (PermissionHelper.hasCamera(context)) {
                                            vm.executeDirectAction("OPEN_CAMERA")
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    onAnalyzeWithPrompt = { prompt ->
                                        vm.sendUserMessage(prompt, overrideImageUri = attachedImageUri)
                                    }
                                )

                                ShivaDestination.YAADEIN -> YaadeinScreen(
                                    memories = memories,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onAddMemory = { t, c, cat -> vm.addMemory(t, c, cat) },
                                    onUpdateMemory = { vm.updateMemory(it) },
                                    onDeleteMemory = { vm.deleteMemory(it) }
                                )

                                ShivaDestination.ULTRA_FEATURES -> UltraFeaturesScreen(
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onTryFeature = { vm.triggerFeature(it) },
                                    onOpenDoctor = { vm.navigateTo(ShivaDestination.FEATURE_DOCTOR) }
                                )

                                ShivaDestination.SETTINGS -> SettingsVoicesScreen(
                                    prefs = prefs,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onSelectVoice = { vm.selectVoice(it) },
                                    onPreviewVoice = { vm.previewVoice(it) },
                                    onSelectPersonality = { vm.selectPersonality(it) },
                                    onSelectLanguage = { vm.selectLanguage(it) },
                                    onToggleHonesty = { vm.setHonestyMode(it) },
                                    onToggleEmotional = { vm.setEmotionalMode(it) },
                                    onToggleBubble = { vm.toggleFloatingBubble(it) },
                                    onSaveCity = { vm.updateCity(it) },
                                    onOpenDoctor = { vm.navigateTo(ShivaDestination.FEATURE_DOCTOR) }
                                )

                                ShivaDestination.FEATURE_DOCTOR -> FeatureDoctorScreen(
                                    items = permissions,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onRefresh = { vm.refreshPermissions() },
                                    onItemAction = { item ->
                                        when (item.id) {
                                            "mic" -> micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            "camera" -> cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                            "notifications" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            "overlay" -> PermissionHelper.openOverlaySettings(context)
                                            "battery" -> PermissionHelper.openBatteryOptimizationSettings(context)
                                            "accessibility" -> PermissionHelper.openAccessibilitySettings(context)
                                            "assistant" -> PermissionHelper.openDefaultAssistantSettings(context)
                                        }
                                    }
                                )

                                ShivaDestination.SMART_HOME -> SmartHomeScreen(
                                    webhookUrl = prefs.smartHomeWebhookUrl,
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) },
                                    onSaveWebhook = { vm.updateSmartHomeWebhook(it) },
                                    onTriggerDevice = { vm.triggerSmartHomeDevice(it) }
                                )

                                ShivaDestination.RULES -> InfoPageScreen(
                                    title = "Shiva AI ke Rules",
                                    iconType = "rules",
                                    points = listOf(
                                        "1. Honesty First" to "Pata na ho to Shiva seedha 'pata nahi' bolti hai, galat baat bana kar nahi batati.",
                                        "2. User Permission & Safety" to "Har phone action safe Android intents aur user confirmation ke saath chalta hai.",
                                        "3. Private by Default" to "Aapki Yaadein aur chat history sirf aapke phone ke local Room database me save rehti hai.",
                                        "4. Zero Hidden API Keys" to "Shiva AI built-in Gemini (Firebase AI Logic + App Check) se securely chalta hai."
                                    ),
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) }
                                )

                                ShivaDestination.PRIVACY -> InfoPageScreen(
                                    title = "Privacy Dashboard",
                                    iconType = "privacy",
                                    points = listOf(
                                        "Local Room Database" to "Saved Memories (Yaadein): ${memories.size} · Chat Messages: ${messages.size} · Activity Logs: ${logs.size}",
                                        "Zero Broad Storage Permissions" to "Images sirf Android Photo Picker se user select karta hai.",
                                        "On-Device Commands" to "Torch, Battery, Time, Volume, Clipboard aur App Launch bina internet ke phone par hi chalte hain.",
                                        "Overlay & Mic Control" to "Floating Bubble aur Microphone sirf aapke tap ya toggle se hi active hote hain."
                                    ),
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) }
                                )

                                ShivaDestination.ABOUT -> InfoPageScreen(
                                    title = "About Shiva AI",
                                    iconType = "about",
                                    points = listOf(
                                        "Shiva AI Companion v1.0" to "Personal Hinglish voice-first Android assistant with 10 switchable voices (5 Girls + 5 Boys), anime companion moods, real phone actions, Floating Bubble, and 171 searchable features.",
                                        "AI Brain" to "Powered by built-in Gemini AI (Firebase AI Logic with automatic fast failover) — no API key setup needed.",
                                        "Offline Voice & Actions" to "Works with Android SpeechRecognizer, 10-preset TextToSpeech, Flashlight, Battery, Volume, Alarm, Dialer, SMS, Maps, and App Launcher."
                                    ),
                                    onBack = { vm.navigateTo(ShivaDestination.HOME) }
                                )
                            }

                            if (!useNavRail) {
                                ShivaBottomBar(
                                    currentDestination = destination,
                                    activityState = activityState,
                                    onNavigate = { vm.navigateTo(it) },
                                    onVoiceOrbClick = triggerVoiceOrb,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotifSheet) {
        NotificationsActivitySheet(
            logs = logs,
            onDismiss = { vm.toggleNotificationsSheet(false) },
            onClearLogs = { vm.clearActivityLogs() }
        )
    }

    if (showGames) {
        GamesWithShivaDialog(
            onDismiss = { vm.toggleGamesDialog(false) },
            onStartGamePrompt = { vm.sendUserMessage(it) }
        )
    }

    if (showTerminal) {
        TerminalCommandDialog(
            onDismiss = { vm.toggleTerminalDialog(false) },
            onRunCommand = { vm.sendUserMessage(it) }
        )
    }
}
