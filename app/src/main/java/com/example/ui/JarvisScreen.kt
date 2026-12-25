package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Bolt
import com.example.ui.components.AccountLoginSheet
import com.example.ui.components.CapCutEditingSheet
import com.example.ui.components.DefaultAssistantSheet
import com.example.ui.components.PinLockGateOverlay
import com.example.ui.components.ProductHunterSheet
import com.example.ui.components.FeaturesHubSheet
import com.example.ui.components.AuraControlSheet
import com.example.ui.components.ChatHistorySheet
import com.example.ui.components.DeepResearchSheet
import com.example.ui.components.AmoledMapSheet
import com.example.ui.components.MasterPromptDefenseSheet
import com.example.ui.components.PersonalMemorySheet
import com.example.ui.components.QuickDirectivesGrid
import com.example.ui.components.suite.CommandSuite2Sheet
import com.example.ui.components.astra.AstraHubSheet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.AiCamSheet
import com.example.ui.components.ArcReactorOrb
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.ControlsDeck
import com.example.ui.components.CustomCommandsSheet
import com.example.ui.components.FeedbackSheet
import com.example.ui.components.NetflixHubSheet
import com.example.ui.components.NotesRemindersSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.components.TermuxSheet
import com.example.ui.components.TranscriptsView
import com.example.ui.components.VideoScrollSheet
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.components.ToolsDrawerSheet
import com.example.ui.components.VoiceFocusOverlay
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.LocalJarvisDarkTheme
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisCyanDim
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusError
import com.example.ui.theme.JarvisStatusListening
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisStatusSpeaking
import com.example.ui.theme.JarvisStatusThinking
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun JarvisScreen(
    viewModel: JarvisViewModel,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showPermissionRationale by remember { mutableStateOf(false) }
    var isToolsDrawerOpen by remember { mutableStateOf(false) }
    var isVoiceOverlayMinimized by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isConversationActive) {
        if (uiState.isConversationActive) {
            isVoiceOverlayMinimized = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        if (isGranted) {
            viewModel.toggleLiveSession()
        } else {
            showPermissionRationale = true
        }
    }

    val phonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.toggleMissedCallAlert(true)
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearErrorMessage()
        }
    }

    LaunchedEffect(uiState.feedbackSubmittedMessage) {
        uiState.feedbackSubmittedMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackSubmittedMessage()
        }
    }

    LaunchedEffect(uiState.noiseFilteredToast) {
        uiState.noiseFilteredToast?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNoiseFilteredToast()
        }
    }

    val activity = context as? Activity
    val anySheetOpen = isToolsDrawerOpen || uiState.isSettingsOpen || uiState.isCommandsOpen || uiState.isNotesOpen || uiState.isTermuxSheetOpen || uiState.isFeedbackOpen || uiState.isVideoHubOpen || uiState.isAiCamOpen || uiState.isNetflixHubOpen || uiState.isProductHunterOpen || uiState.isDefaultAssistantSheetOpen || uiState.isFeaturesHubOpen || uiState.isAuraControlOpen || uiState.isDeepResearchOpen || uiState.isAmoledMapOpen || uiState.isChatHistoryOpen || uiState.isPersonalMemoryOpen || uiState.isMasterDefenseOpen || uiState.isCapCutStudioOpen || uiState.isAccountLoginOpen || uiState.isCommandSuite2Open || uiState.isAstraHubOpen

    BackHandler(enabled = anySheetOpen) {
        if (isToolsDrawerOpen) isToolsDrawerOpen = false
        if (uiState.isAstraHubOpen) viewModel.openAstraHub(false)
        if (uiState.isCommandSuite2Open) viewModel.openCommandSuite2(false)
        if (uiState.isCapCutStudioOpen) viewModel.openCapCutStudio(false)
        if (uiState.isAccountLoginOpen) viewModel.openAccountLogin(false)
        if (uiState.isMasterDefenseOpen) viewModel.openMasterDefenseHub(false)
        if (uiState.isChatHistoryOpen) viewModel.openChatHistory(false)
        if (uiState.isPersonalMemoryOpen) viewModel.openPersonalMemory(false)
        if (uiState.isAuraControlOpen) viewModel.openAuraControl(false)
        if (uiState.isDeepResearchOpen) viewModel.openDeepResearch(false)
        if (uiState.isAmoledMapOpen) viewModel.openAmoledMap(false)
        if (uiState.isFeaturesHubOpen) viewModel.openFeaturesHub(false)
        if (uiState.isDefaultAssistantSheetOpen) viewModel.openDefaultAssistantSheet(false)
        if (uiState.isProductHunterOpen) viewModel.openProductHunter(false)
        if (uiState.isNetflixHubOpen) viewModel.openNetflixHub(false)
        if (uiState.isAiCamOpen) viewModel.openAiCam(false)
        if (uiState.isSettingsOpen) viewModel.openSettings(false)
        if (uiState.isCommandsOpen) viewModel.openCommands(false)
        if (uiState.isNotesOpen) viewModel.openNotes(false)
        if (uiState.isTermuxSheetOpen) viewModel.openTermuxSheet(false)
        if (uiState.isFeedbackOpen) viewModel.openFeedback(false)
        if (uiState.isVideoHubOpen) viewModel.openVideoHub(false)
    }

    val handleBackNavigation: () -> Unit = {
        if (anySheetOpen) {
            isToolsDrawerOpen = false
            viewModel.openAstraHub(false)
            viewModel.openCommandSuite2(false)
            viewModel.openCapCutStudio(false)
            viewModel.openAccountLogin(false)
            viewModel.openMasterDefenseHub(false)
            viewModel.openChatHistory(false)
            viewModel.openPersonalMemory(false)
            viewModel.openAuraControl(false)
            viewModel.openDeepResearch(false)
            viewModel.openAmoledMap(false)
            viewModel.openFeaturesHub(false)
            viewModel.openDefaultAssistantSheet(false)
            viewModel.openProductHunter(false)
            viewModel.openNetflixHub(false)
            viewModel.openAiCam(false)
            viewModel.openSettings(false)
            viewModel.openCommands(false)
            viewModel.openNotes(false)
            viewModel.openTermuxSheet(false)
            viewModel.openFeedback(false)
            viewModel.openVideoHub(false)
        } else {
            activity?.moveTaskToBack(true)
        }
    }

    val auraBorderTransition = rememberInfiniteTransition(label = "aura_border")
    val auraBorderAlpha by auraBorderTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )
    val auraAccentColor = Color.hsv(uiState.orbColorHue.coerceIn(0f, 360f), 0.9f, 1f)

    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    val orbGlowColor = when (uiState.status) {
        AssistantStatus.LISTENING -> if (isDark) Color(0xFF00E676) else Color(0xFF059669)
        AssistantStatus.SPEAKING -> cs.tertiary
        AssistantStatus.THINKING -> if (isDark) JarvisGold else Color(0xFFD97706)
        AssistantStatus.ERROR -> cs.error
        else -> cs.primary
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = cs.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF05080C), Color(0xFF0A1118), Color(0xFF060A0E))
                        } else {
                            listOf(cs.background, cs.surface, cs.background)
                        }
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDark) JarvisCyan else cs.primary).copy(alpha = if (isDark) 0.08f else 0.04f),
                                Color.Transparent
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.34f),
                            radius = size.minDimension * 0.85f
                        ),
                        radius = size.minDimension * 0.85f,
                        center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.34f)
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimalist Top Bar: [Menu]  JARVIS •   [Theme] [Settings]
            TopHudBar(
                status = uiState.status,
                voiceName = uiState.selectedVoice,
                modelPersona = uiState.selectedModelPersona,
                launcherIdentity = uiState.launcherIdentity,
                themeMode = uiState.themeMode,
                isDarkTheme = isDark,
                onCycleTheme = { viewModel.cycleThemeMode() },
                onBack = handleBackNavigation,
                onOpenToolsMenu = { isToolsDrawerOpen = true },
                onOpenAiCam = { viewModel.openAiCam(true) },
                onOpenSettings = { viewModel.openSettings(true) }
            )

            // Main Stage: Refined Circular Breathing Orb + Greeting OR Full-Height Open Chat
            val hasChat = uiState.messages.isNotEmpty() || uiState.liveUserSpeech.isNotBlank()
            AnimatedContent(
                targetState = hasChat,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "main_stage_transition"
            ) { showingChat ->
                if (!showingChat) {
                    EmptyChatGreeting(
                        status = uiState.status,
                        amplitude = uiState.amplitude,
                        isSpeaking = uiState.isSpeaking,
                        orbType = uiState.orbType,
                        colorHue = uiState.orbColorHue,
                        selectedLanguage = uiState.selectedLanguage,
                        isVoiceActive = uiState.isConversationActive || uiState.status == AssistantStatus.LISTENING,
                        onOpenResearch = { viewModel.openDeepResearch(true) },
                        onOpenCamera = { viewModel.openAiCam(true) },
                        onToggleVoice = {
                            if (!hasMicPermission) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                isVoiceOverlayMinimized = false
                                viewModel.toggleConversationSession()
                            }
                        },
                        onOpenAstra = { viewModel.openAstraHub(true) }
                    )
                } else {
                    TranscriptsView(
                        messages = uiState.messages,
                        liveUserSpeech = uiState.liveUserSpeech,
                        onReplaySpeech = { text -> viewModel.replayMessageSpeech(text) },
                        onSendNow = { viewModel.commitCurrentSpeech() },
                        onOpenFullHistory = { viewModel.openChatHistory(true) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Minimal inline bar when voice session is active but overlay is minimized
            AnimatedVisibility(visible = uiState.isConversationActive && isVoiceOverlayMinimized) {
                Surface(
                    onClick = { isVoiceOverlayMinimized = false },
                    shape = RoundedCornerShape(20.dp),
                    color = cs.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(0.75.dp, cs.primary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) JarvisEmerald else Color(0xFF008F6B))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Voice session active — tap to expand",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Expand voice view",
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom Controls Deck
            ControlsDeck(
                status = uiState.status,
                isSpeaking = uiState.isSpeaking,
                isMuted = uiState.isMuted,
                isVoiceOutputEnabled = uiState.isVoiceOutputEnabled,
                selectedLanguage = uiState.selectedLanguage,
                selectedMode = uiState.selectedMode,
                selectedModelPersona = uiState.selectedModelPersona,
                isConversationActive = uiState.isConversationActive,
                speechRate = uiState.speechRate,
                onCycleSpeechRate = { viewModel.cycleSpeechRate() },
                onToggleLive = {
                    if (!hasMicPermission) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        isVoiceOverlayMinimized = false
                        viewModel.toggleConversationSession()
                    }
                },
                onStopSpeaking = { viewModel.stopSpeaking() },
                onToggleMute = { viewModel.toggleMute() },
                onToggleVoiceOutput = { viewModel.toggleVoiceOutput() },
                onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                onModeChanged = { mode -> viewModel.setMode(mode) },
                onModelPersonaChanged = { persona -> viewModel.setModelPersona(persona) },
                onQuickCommand = { cmd -> viewModel.processUserPrompt(cmd) },
                onOpenFeedback = { viewModel.openFeedback(true) },
                onOpenTools = { isToolsDrawerOpen = true }
            )
        }

        // Sheets
        if (uiState.isSettingsOpen) {
            SettingsSheet(
                apiKey = uiState.apiKey,
                selectedVoice = uiState.selectedVoice,
                selectedVoiceGender = uiState.selectedVoiceGender,
                selectedLanguage = uiState.selectedLanguage,
                selectedModelPersona = uiState.selectedModelPersona,
                isVoiceOutputEnabled = uiState.isVoiceOutputEnabled,
                speechVolume = uiState.speechVolume,
                speechRate = uiState.speechRate,
                speechPitch = uiState.speechPitch,
                isNoiseSuppressionEnabled = uiState.isNoiseSuppressionEnabled,
                noiseSuppressionLevel = uiState.noiseSuppressionLevel,
                isVoiceIsolationEnabled = uiState.isVoiceIsolationEnabled,
                voiceIsolationLevel = uiState.voiceIsolationLevel,
                themeMode = uiState.themeMode,
                onThemeModeSelected = { mode -> viewModel.setThemeMode(mode) },
                selectedAiModel = uiState.selectedAiModel,
                isRunInBackgroundEnabled = uiState.isRunInBackgroundEnabled,
                isMissedCallAlertEnabled = uiState.isMissedCallAlertEnabled,
                isContinuousListening = uiState.isContinuousListening,
                bargeInSensitivity = uiState.bargeInSensitivity,
                isWakeWordEnabled = uiState.isWakeWordEnabled,
                wakeWordSensitivity = uiState.wakeWordSensitivity,
                onSaveApiKey = { key -> viewModel.updateApiKey(key) },
                onVoiceSelected = { v -> viewModel.setVoice(v) },
                onVoiceGenderSelected = { g -> viewModel.setVoiceGender(g) },
                onLanguageSelected = { l -> viewModel.setLanguage(l) },
                onModelPersonaChanged = { p -> viewModel.setModelPersona(p) },
                onAiModelSelected = { m -> viewModel.setSelectedAiModel(m) },
                onRunInBackgroundToggled = { enabled -> viewModel.toggleRunInBackground(enabled) },
                onMissedCallAlertToggled = { enabled ->
                    if (enabled) {
                        val permissionsToRequest = mutableListOf(Manifest.permission.READ_PHONE_STATE)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        val needsPermission = permissionsToRequest.any {
                            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
                        }
                        if (needsPermission) {
                            phonePermissionLauncher.launch(permissionsToRequest.toTypedArray())
                        } else {
                            viewModel.toggleMissedCallAlert(true)
                        }
                    } else {
                        viewModel.toggleMissedCallAlert(false)
                    }
                },
                onTestMissedCall = { viewModel.testMissedCallAlert() },
                onRequestBatteryOptimization = { viewModel.requestBatteryOptimization(context) },
                onVoiceOutputToggled = { enabled -> viewModel.setVoiceOutputEnabled(enabled) },
                onSpeechVolumeChanged = { vol -> viewModel.setSpeechVolume(vol) },
                onSpeechRateChanged = { r -> viewModel.setSpeechRate(r) },
                onSpeechPitchChanged = { p -> viewModel.setSpeechPitch(p) },
                onNoiseSuppressionToggled = { enabled -> viewModel.toggleNoiseSuppression(enabled) },
                onNoiseSuppressionLevelChanged = { lvl -> viewModel.setNoiseSuppressionLevel(lvl) },
                onToggleVoiceIsolation = { enabled -> viewModel.toggleVoiceIsolation(enabled) },
                onVoiceIsolationLevelChanged = { lvl -> viewModel.setVoiceIsolationLevel(lvl) },
                onContinuousListeningToggled = { c -> viewModel.setContinuousListening(c) },
                onBargeInSensitivityChanged = { s -> viewModel.setBargeInSensitivity(s) },
                onWakeWordToggled = { enabled -> viewModel.toggleWakeWord(enabled) },
                onWakeWordSensitivityChanged = { s -> viewModel.setWakeWordSensitivity(s) },
                onClearConversationHistory = { viewModel.clearConversationHistory() },
                onTestVoice = {
                    val testMsg = when (uiState.selectedLanguage) {
                        "hi" -> "नमस्ते! मैं जार्विस हूँ। वॉयस आउटपुट और वॉल्यूम बिल्कुल ठीक काम कर रहा है।"
                        "ur" -> "السلام علیکم! میں جاروس ہوں۔ آواز اور والیوم بہترین کام کر رہا ہے۔"
                        "pa" -> "ست شری اکال! میں جاروس آں، آواز تے والیوم بالکل ٹھیک چل ریا اے۔"
                        else -> "Hello! JARVIS voice output and volume are functioning smoothly."
                    }
                    viewModel.replayMessageSpeech(testMsg)
                },
                onSubmitFeedback = { rating, category, comment ->
                    viewModel.submitFeedback(rating, category, comment)
                },
                onOpenFeedback = {
                    viewModel.openSettings(false)
                    viewModel.openFeedback(true)
                },
                onOpenDefaultAssistant = {
                    viewModel.openSettings(false)
                    viewModel.openDefaultAssistantSheet(true)
                },
                userDisplayName = uiState.userDisplayName,
                userEmail = uiState.userEmail,
                isCloudSyncActive = uiState.isCloudSyncActive,
                localStorageLabel = uiState.localStorageLabel,
                onClearLocalCache = { viewModel.clearLocalCacheNow() },
                onSignOut = {
                    viewModel.openSettings(false)
                    onSignOut()
                },
                commandMode = uiState.commandMode,
                isWebsiteDefenseEnabled = uiState.isWebsiteDefenseEnabled,
                isDefenseLockedByMisuse = uiState.isDefenseLockedByMisuse,
                monitoredWebsiteUrl = uiState.monitoredWebsiteUrl,
                lastDefenseReport = uiState.lastDefenseReport,
                isDefenseScanning = uiState.isDefenseScanning,
                customMasterRules = uiState.personalMemories.filter { it.category.equals("MasterRule", true) },
                onSelectCommandMode = { mode -> viewModel.setCommandMode(mode) },
                onToggleWebsiteDefense = { enabled -> viewModel.toggleWebsiteDefense(enabled) },
                onAuditWebsite = { url -> viewModel.runWebsiteDefenseAudit(url) },
                onExecuteMasterCommand = { cmd ->
                    viewModel.openSettings(false)
                    viewModel.processUserPrompt(cmd)
                },
                onAddMasterRule = { rule -> viewModel.addMasterPromptRule(rule) },
                onDeleteMasterRule = { id -> viewModel.deletePersonalMemory(id) },
                onEmergencyStop = { viewModel.triggerEmergencyStopAll() },
                sarcasmLevel = uiState.sarcasmLevel,
                verbosityLevel = uiState.verbosityLevel,
                customPersonaPrompt = uiState.customPersonaPrompt,
                antiRoboticGuardrails = uiState.antiRoboticGuardrails,
                isNocturnalWhisperEnabled = uiState.isNocturnalWhisperEnabled,
                isNocturnalWhisperAuto = uiState.isNocturnalWhisperAuto,
                onSarcasmLevelChanged = { viewModel.setSarcasmLevel(it) },
                onVerbosityLevelChanged = { viewModel.setVerbosityLevel(it) },
                onCustomPersonaPromptChanged = { viewModel.setCustomPersonaPrompt(it) },
                onAntiRoboticGuardrailsToggled = { viewModel.setAntiRoboticGuardrails(it) },
                onNocturnalWhisperToggled = { viewModel.setNocturnalWhisperEnabled(it) },
                onNocturnalWhisperAutoToggled = { viewModel.setNocturnalWhisperAuto(it) },
                onDismiss = { viewModel.openSettings(false) }
            )
        }

        if (uiState.isCommandsOpen) {
            CustomCommandsSheet(
                commands = uiState.customCommands,
                onAddCommand = { t, u, d -> viewModel.addCustomCommand(t, u, d) },
                onDeleteCommand = { cmd -> viewModel.deleteCustomCommand(cmd) },
                onTestCommand = { cmd -> viewModel.testCustomCommand(cmd) },
                onDismiss = { viewModel.openCommands(false) }
            )
        }

        if (uiState.isNotesOpen) {
            NotesRemindersSheet(
                notes = uiState.notes,
                reminders = uiState.reminders,
                onDeleteNote = { note -> viewModel.deleteNote(note) },
                onDeleteReminder = { rem -> viewModel.deleteReminder(rem) },
                onReadNotesAloud = { viewModel.readNotesAloud() },
                onDismiss = { viewModel.openNotes(false) }
            )
        }

        if (uiState.isTermuxSheetOpen) {
            TermuxSheet(
                termuxState = uiState.termuxState,
                selectedLanguage = uiState.selectedLanguage,
                onStartApp = { appName -> viewModel.startTermuxPython(appName) },
                onStopPython = { viewModel.stopTermuxPython() },
                onOpenBrowser = { viewModel.openTermuxWebApp() },
                onDismiss = { viewModel.openTermuxSheet(false) }
            )
        }

        if (uiState.isFeedbackOpen) {
            FeedbackSheet(
                feedbackList = uiState.feedbackList,
                onSubmitFeedback = { rating, category, comment ->
                    viewModel.submitFeedback(rating, category, comment)
                },
                onDeleteFeedback = { id ->
                    viewModel.deleteFeedback(id)
                },
                onDismiss = { viewModel.openFeedback(false) }
            )
        }

        if (uiState.isVideoHubOpen) {
            VideoScrollSheet(
                isOpen = true,
                onDismiss = { viewModel.openVideoHub(false) },
                scrollTrigger = uiState.activeVideoScrollTrigger,
                scrollDirection = uiState.activeVideoDirection,
                onScrollNext = { viewModel.scrollVideo("down") },
                onScrollPrevious = { viewModel.scrollVideo("up") },
                onSendVideo = { title, url, recipient ->
                    viewModel.sendCurrentVideo(title, url, recipient)
                },
                onSearchYouTube = { query ->
                    viewModel.searchInApp("youtube", query)
                },
                onCallContact = { name ->
                    viewModel.callContact(name)
                },
                onOpenApp = { appName ->
                    viewModel.openAnyApp(appName)
                }
            )
        }

        if (uiState.isAiCamOpen) {
            AiCamSheet(
                apiKey = uiState.apiKey,
                selectedLanguage = uiState.selectedLanguage,
                onSpeakResult = { text -> viewModel.replayMessageSpeech(text) },
                onDismiss = { viewModel.openAiCam(false) }
            )
        }

        if (uiState.isNetflixHubOpen) {
            NetflixHubSheet(
                isOpen = true,
                onDismiss = { viewModel.openNetflixHub(false) },
                onSearchNetflix = { q -> viewModel.searchNetflix(q) },
                onOpenNetflixApp = { viewModel.openNetflixApp() },
                onSpeakRecommendation = { text -> viewModel.replayMessageSpeech(text) }
            )
        }

        if (uiState.isProductHunterOpen) {
            ProductHunterSheet(
                isOpen = true,
                activeHuntedProduct = uiState.activeHuntedProduct,
                selectedLanguage = uiState.selectedLanguage,
                onHuntProduct = { product, store ->
                    viewModel.huntAndNavigateProduct(product, store)
                },
                onDismiss = { viewModel.openProductHunter(false) }
            )
        }

        if (uiState.isDefaultAssistantSheetOpen) {
            DefaultAssistantSheet(
                isOpen = true,
                selectedLanguage = uiState.selectedLanguage,
                onDismiss = { viewModel.openDefaultAssistantSheet(false) }
            )
        }

        if (uiState.isFeaturesHubOpen) {
            FeaturesHubSheet(
                isOpen = true,
                selectedLanguage = uiState.selectedLanguage,
                onExecuteFeature = { cmd -> viewModel.processUserPrompt(cmd) },
                onDismiss = { viewModel.openFeaturesHub(false) }
            )
        }

        if (uiState.isAuraControlOpen) {
            AuraControlSheet(
                currentOrbType = uiState.orbType,
                currentOrbSize = uiState.orbSize,
                currentColorHue = uiState.orbColorHue,
                isAuraBorderMode = uiState.isAuraBorderMode,
                showVoiceSpectrum = uiState.showVoiceSpectrum,
                launcherIdentity = uiState.launcherIdentity,
                isHapticFeedbackEnabled = uiState.isHapticFeedbackEnabled,
                onSaveAuraSettings = { orbType, orbSize, colorHue, auraBorder, spectrum, identity, haptics ->
                    viewModel.updateAuraSettings(orbType, orbSize, colorHue, auraBorder, spectrum, identity, haptics)
                },
                onDismiss = { viewModel.openAuraControl(false) }
            )
        }

        if (uiState.isDeepResearchOpen) {
            DeepResearchSheet(
                initialQuery = uiState.deepResearchQuery,
                isResearching = uiState.isDeepResearching,
                researchStep = uiState.deepResearchStep,
                researchResult = uiState.deepResearchResult,
                sources = uiState.deepResearchSources,
                errorMessage = uiState.deepResearchError,
                selectedLanguage = uiState.selectedLanguage,
                selectedStyle = uiState.deepResearchStyle,
                researchIteration = uiState.deepResearchIteration,
                researchHistory = uiState.deepResearchHistory,
                selectedAiModel = uiState.selectedAiModel,
                onStyleSelected = { style -> viewModel.setDeepResearchStyle(style) },
                onStartResearch = { topic -> viewModel.startDeepResearch(topic, autoSpeak = true) },
                onReResearchWithDirection = { direction, style ->
                    viewModel.reResearchWithDirection(direction, style)
                },
                onSelectHistoryTurn = { turn -> viewModel.selectDeepResearchTurn(turn) },
                onClearSession = { viewModel.clearDeepResearchSession() },
                onSpeakSummary = { summary -> viewModel.replayMessageSpeech(summary) },
                onDismiss = { viewModel.openDeepResearch(false) }
            )
        }

        if (uiState.isAmoledMapOpen) {
            AmoledMapSheet(
                onTriggerVoiceWeather = { city ->
                    viewModel.processUserPrompt("What is the weather and radar report for $city?")
                },
                onDismiss = { viewModel.openAmoledMap(false) }
            )
        }

        if (uiState.isChatHistoryOpen) {
            ChatHistorySheet(
                messages = uiState.messages,
                selectedLanguage = uiState.selectedLanguage,
                onReplaySpeech = { text -> viewModel.replayMessageSpeech(text) },
                onDeleteMessage = { id -> viewModel.deleteConversationMessage(id) },
                onClearAll = { viewModel.clearConversationHistory() },
                onDismiss = { viewModel.openChatHistory(false) }
            )
        }

        if (uiState.isPersonalMemoryOpen) {
            PersonalMemorySheet(
                memories = uiState.personalMemories.filter { !it.category.equals("MasterRule", true) },
                activeCopilotPersona = uiState.activeCopilotPersona,
                selectedLanguage = uiState.selectedLanguage,
                telemetrySummary = uiState.telemetrySummary,
                onSelectCopilotPersona = { persona -> viewModel.setCopilotPersona(persona) },
                onAddMemory = { key, category, content ->
                    viewModel.addPersonalMemory(key, category, content)
                },
                onDeleteMemory = { id -> viewModel.deletePersonalMemory(id) },
                onExecuteCommand = { cmd -> viewModel.processUserPrompt(cmd) },
                onRefreshTelemetry = { viewModel.refreshSystemTelemetry() },
                onDismiss = { viewModel.openPersonalMemory(false) }
            )
        }

        if (uiState.isMasterDefenseOpen) {
            MasterPromptDefenseSheet(
                commandMode = uiState.commandMode,
                isWebsiteDefenseEnabled = uiState.isWebsiteDefenseEnabled,
                isDefenseLockedByMisuse = uiState.isDefenseLockedByMisuse,
                monitoredWebsiteUrl = uiState.monitoredWebsiteUrl,
                lastDefenseReport = uiState.lastDefenseReport,
                isDefenseScanning = uiState.isDefenseScanning,
                customRules = uiState.personalMemories.filter { it.category.equals("MasterRule", true) },
                selectedLanguage = uiState.selectedLanguage,
                onSelectCommandMode = { mode -> viewModel.setCommandMode(mode) },
                onToggleWebsiteDefense = { enabled -> viewModel.toggleWebsiteDefense(enabled) },
                onAuditWebsite = { url -> viewModel.runWebsiteDefenseAudit(url) },
                onExecuteCommand = { cmd -> viewModel.processUserPrompt(cmd) },
                onAddMasterRule = { rule -> viewModel.addMasterPromptRule(rule) },
                onDeleteMasterRule = { id -> viewModel.deletePersonalMemory(id) },
                onEmergencyStop = { viewModel.triggerEmergencyStopAll() },
                onDismiss = { viewModel.openMasterDefenseHub(false) }
            )
        }

        if (uiState.isCapCutStudioOpen) {
            CapCutEditingSheet(
                initialPrompt = uiState.capCutInitialPrompt,
                selectedLanguage = uiState.selectedLanguage,
                onSpeakResult = { text -> viewModel.replayMessageSpeech(text) },
                onDismiss = { viewModel.openCapCutStudio(false) }
            )
        }

        if (uiState.isAccountLoginOpen) {
            AccountLoginSheet(
                userDisplayName = uiState.userDisplayName,
                userEmail = uiState.userEmail,
                currentUserId = uiState.currentUserId,
                isCloudSyncActive = uiState.isCloudSyncActive,
                isPinLockEnabled = uiState.isPinLockEnabled,
                hasConfiguredPin = uiState.hasConfiguredPin,
                selectedLanguage = uiState.selectedLanguage,
                onTogglePinLock = { enabled -> viewModel.togglePinLock(enabled) },
                onSavePin = { pin -> viewModel.saveAppPin(pin) },
                onLockNow = { viewModel.lockAppNow() },
                onSwitchAccount = {
                    viewModel.openAccountLogin(false)
                    onSignOut()
                },
                onSignOut = {
                    viewModel.openAccountLogin(false)
                    onSignOut()
                },
                onDismiss = { viewModel.openAccountLogin(false) }
            )
        }

        if (uiState.isCommandSuite2Open) {
            CommandSuite2Sheet(
                initialTab = uiState.activeSuite2Tab,
                multiAgentState = uiState.multiAgentState,
                mcpPingResult = uiState.mcpPingResult,
                mcpDryRunPreview = uiState.mcpDryRunPreview,
                mcpAuditLogs = uiState.mcpAuditLogs,
                webhookWorkflows = uiState.webhookWorkflows,
                webhookExecutions = uiState.webhookExecutions,
                crmClients = uiState.crmClients,
                crmDraftOutput = uiState.crmDraftOutput,
                priceWatchOrders = uiState.priceWatchOrders,
                studioDocuments = uiState.studioDocuments,
                isGeneratingDoc = uiState.isGeneratingDoc,
                docStatusMessage = uiState.docStatusMessage,
                activeMeetingAnalysis = uiState.activeMeetingAnalysis,
                meetingSessions = uiState.meetingSessions,
                videoSummaries = uiState.videoSummaries,
                isSummarizingMedia = uiState.isSummarizingMedia,
                onRunMultiAgent = { obj, includeCoder -> viewModel.runMultiAgentObjective(obj, includeCoder) },
                onCancelMultiAgent = { viewModel.cancelMultiAgentRun() },
                onPingMcp = { spec -> viewModel.pingMcpConnector(spec) },
                onBuildMcpDryRun = { spec, argsJson -> viewModel.buildMcpDryRun(spec, argsJson) },
                onConfirmMcpExecute = { spec, preview -> viewModel.confirmMcpExecution(spec, preview) },
                onSaveWebhook = { name, provider, url, secret, payload -> viewModel.saveWebhookWorkflow(name, provider, url, secret, payload) },
                onTriggerWebhook = { wf -> viewModel.triggerWebhookWorkflow(wf) },
                onDeleteWebhook = { wf -> viewModel.deleteWebhookWorkflow(wf) },
                onAddCrmClient = { name, proj, amt, status, notes, days -> viewModel.addCrmClient(name, proj, amt, status, notes, days) },
                onMarkCrmPaid = { client -> viewModel.markCrmClientPaid(client) },
                onDraftCrmDoc = { client, draftType -> viewModel.draftCrmClientDocument(client, draftType) },
                onDeleteCrmClient = { client -> viewModel.deleteCrmClient(client) },
                onAddWatchOrder = { name, store, price, target, tracking, days -> viewModel.addPriceWatchOrder(name, store, price, target, tracking, days) },
                onDeleteWatchOrder = { item -> viewModel.deletePriceWatchOrder(item) },
                onGenerateDocPdf = { title, docType, brief, watermark -> viewModel.generateStudioPdfDocument(title, docType, brief, watermark) },
                onShareDocPdf = { doc -> viewModel.shareStudioDocumentPdf(context, doc) },
                onDeleteDoc = { doc -> viewModel.deleteStudioDocument(doc) },
                onAnalyzeMeeting = { title, transcript, save -> viewModel.analyzeMeetingTranscript(title, transcript, save) },
                onOffTheRecordWipe = { viewModel.triggerOffTheRecordWipe() },
                onSummarizeMedia = { url, notes, watchLater -> viewModel.summarizeMediaUrl(url, notes, watchLater) },
                onSpeakText = { text -> viewModel.replayMessageSpeech(text) },
                onDismiss = { viewModel.openCommandSuite2(false) }
            )
        }

        if (uiState.isAstraHubOpen) {
            AstraHubSheet(
                initialTab = uiState.activeAstraTab,
                selectedAiModel = uiState.selectedAiModel,
                dots = uiState.astraDots,
                dotActivities = uiState.astraDotActivities,
                projects = uiState.astraProjects,
                longRuns = uiState.astraLongRuns,
                activeWidget = uiState.astraWidget,
                attachmentResult = uiState.astraAttachmentResult,
                coderOutput = uiState.astraCoderOutput,
                coderTarget = uiState.astraCoderTarget,
                isBusy = uiState.isAstraBusy,
                statusMessage = uiState.astraStatusMessage,
                onSelectModel = { model -> viewModel.setSelectedAiModel(model) },
                onCreateDotFromPreset = { preset -> viewModel.createDotFromPreset(preset) },
                onCreateCustomDot = { name, role, goal, mode, tools -> viewModel.createCustomDot(name, role, goal, mode, tools) },
                onToggleDotEnabled = { dot, enabled -> viewModel.toggleDotEnabled(dot, enabled) },
                onRunDotCheckIn = { dot -> viewModel.runDotCheckIn(dot) },
                onDeleteDot = { dot -> viewModel.deleteAstraDot(dot) },
                onResolveDotActivity = { act, status -> viewModel.resolveDotActivity(act, status) },
                onVoiceCallDot = { dot -> viewModel.voiceCallDot(dot) },
                onGenerateWidget = { prompt -> viewModel.generateAstraWidget(prompt) },
                onAnalyzeAttachment = { uri, mime, q -> viewModel.analyzeAstraAttachment(uri, mime, q) },
                onOpenLiveLens = {
                    viewModel.openAstraHub(false)
                    viewModel.openAiCam(true)
                },
                onStartLongRun = { goal -> viewModel.startAstraLongRun(goal) },
                onPauseLongRun = { run -> viewModel.pauseAstraLongRun(run) },
                onResumeLongRun = { run -> viewModel.resumeAstraLongRun(run) },
                onDeleteLongRun = { run -> viewModel.deleteAstraLongRun(run) },
                onGenerateCode = { prompt, target -> viewModel.generateAstraCode(prompt, target) },
                onCreateProjectFromPreset = { preset -> viewModel.createProjectFromPreset(preset) },
                onCreateCustomProject = { t, d, i, n -> viewModel.createCustomProject(t, d, i, n) },
                onActivateProject = { proj -> viewModel.activateAstraProject(proj) },
                onClearActiveProject = { viewModel.clearActiveAstraProject() },
                onTogglePinProject = { proj -> viewModel.togglePinAstraProject(proj) },
                onDeleteProject = { proj -> viewModel.deleteAstraProject(proj) },
                onSendPromptToChat = { prompt ->
                    viewModel.openAstraHub(false)
                    viewModel.processUserPrompt(prompt)
                },
                onSpeakText = { text -> viewModel.replayMessageSpeech(text) },
                onDismiss = { viewModel.openAstraHub(false) }
            )
        }

        if (isToolsDrawerOpen) {
            ToolsDrawerSheet(
                userDisplayName = uiState.userDisplayName,
                messageCount = uiState.messages.size,
                isTorchOn = uiState.isTorchOn,
                isTermuxRunning = uiState.termuxState.isRunning,
                isEthicalSecurityOn = uiState.isWebsiteDefenseEnabled,
                isDefenseLockedByMisuse = uiState.isDefenseLockedByMisuse,
                selectedLanguage = uiState.selectedLanguage,
                onDismiss = { isToolsDrawerOpen = false },
                onOpenAstra = { viewModel.openAstraHub(true) },
                onOpenDeepResearch = { viewModel.openDeepResearch(true) },
                onOpenSuperpowers = { viewModel.openFeaturesHub(true) },
                onOpenSuite2 = { viewModel.openCommandSuite2(true) },
                onOpenProductHunter = { viewModel.openProductHunter(true) },
                onOpenAiCam = { viewModel.openAiCam(true) },
                onOpenCapCutEditing = { viewModel.openCapCutStudio(true) },
                onOpenVideoHub = { viewModel.openVideoHub(true) },
                onOpenNetflixHub = { viewModel.openNetflixHub(true) },
                onOpenAmoledMap = { viewModel.openAmoledMap(true) },
                onOpenAuraControl = { viewModel.openAuraControl(true) },
                onActivateEthicalSecurity = { viewModel.activateEthicalSecurityMode(openHub = true) },
                onOpenTermux = { viewModel.openTermuxSheet(true) },
                onToggleTorch = { viewModel.toggleTorch() },
                onOpenNotes = { viewModel.openNotes(true) },
                onOpenCommands = { viewModel.openCommands(true) },
                onOpenDefaultAssistant = { viewModel.openDefaultAssistantSheet(true) },
                onOpenChatHistory = { viewModel.openChatHistory(true) },
                onOpenPersonalMemory = { viewModel.openPersonalMemory(true) },
                onOpenAccountLogin = { viewModel.openAccountLogin(true) },
                onOpenFeedback = { viewModel.openFeedback(true) },
                onOpenSettings = { viewModel.openSettings(true) }
            )
        }

        AnimatedVisibility(
            visible = uiState.isConversationActive && !isVoiceOverlayMinimized,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            VoiceFocusOverlay(
                status = uiState.status,
                amplitude = uiState.amplitude,
                isSpeaking = uiState.isSpeaking,
                isMuted = uiState.isMuted,
                liveUserSpeech = uiState.liveUserSpeech,
                lastAssistantReply = uiState.messages.lastOrNull { it.role != "user" }?.text,
                selectedLanguage = uiState.selectedLanguage,
                orbType = uiState.orbType,
                colorHue = uiState.orbColorHue,
                onToggleMute = { viewModel.toggleMute() },
                onSendNow = { viewModel.commitCurrentSpeech() },
                onStopSpeaking = { viewModel.stopSpeaking() },
                onMinimize = { isVoiceOverlayMinimized = true },
                onEndSession = {
                    isVoiceOverlayMinimized = false
                    viewModel.toggleConversationSession()
                }
            )
        }

        if (uiState.isAppPinLocked && uiState.isPinLockEnabled && uiState.hasConfiguredPin) {
            PinLockGateOverlay(
                userDisplayName = uiState.userDisplayName,
                userEmail = uiState.userEmail,
                onVerifyPin = { pin -> viewModel.verifyAppPin(pin) },
                onSignOutFallback = onSignOut
            )
        }

        // Permission Rationale Dialog
        if (showPermissionRationale) {
            AlertDialog(
                onDismissRequest = { showPermissionRationale = false },
                containerColor = cs.surface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = cs.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (uiState.selectedLanguage == "hi") "माइक्रोफ़ोन एक्सेस की अनुमति चाहिए" else "Microphone Access Required",
                            color = cs.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                text = {
                    Text(
                        if (uiState.selectedLanguage == "hi")
                            "जार्विस (JARVIS) को आपकी आवाज़ सुनने और लाइव वॉयस कमांड निष्पादित करने के लिए माइक्रोफ़ोन अनुमति आवश्यक है।"
                        else
                            "JARVIS requires microphone permission to listen to your voice and execute spoken commands.",
                        color = cs.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showPermissionRationale = false
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
                    ) {
                        Text(if (uiState.selectedLanguage == "hi") "अनुमति दें" else "Grant Permission", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showPermissionRationale = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = cs.onSurfaceVariant)
                    ) {
                        Text(if (uiState.selectedLanguage == "hi") "रद्द करें" else "Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun TopHudBar(
    status: AssistantStatus,
    voiceName: String,
    modelPersona: String,
    launcherIdentity: String = "DEFAULT",
    themeMode: String = "DARK",
    isDarkTheme: Boolean = LocalJarvisDarkTheme.current,
    onCycleTheme: () -> Unit = {},
    onBack: () -> Unit = {},
    onOpenToolsMenu: () -> Unit = {},
    onOpenAiCam: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val statusDotColor = when (status) {
        AssistantStatus.LISTENING -> if (isDarkTheme) JarvisEmerald else Color(0xFF008F6B)
        AssistantStatus.THINKING -> cs.secondary
        AssistantStatus.ERROR -> cs.error
        else -> cs.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            IconButton(
                onClick = onOpenToolsMenu,
                modifier = Modifier.testTag("top_tools_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open tools menu",
                    tint = cs.secondary,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = if (isDarkTheme) JarvisGold.copy(alpha = 0.78f) else cs.secondary.copy(alpha = 0.6f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.jarvis_emblem_core),
                    contentDescription = "JARVIS emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(9.dp))

            Text(
                text = "JARVIS",
                color = if (isDarkTheme) JarvisGold else cs.secondary,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onCycleTheme,
                modifier = Modifier.testTag("top_theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Switch theme ($themeMode)",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("top_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyChatGreeting(
    status: AssistantStatus,
    amplitude: Float,
    isSpeaking: Boolean,
    orbType: String,
    colorHue: Float,
    selectedLanguage: String,
    isVoiceActive: Boolean,
    onOpenResearch: () -> Unit,
    onOpenCamera: () -> Unit,
    onToggleVoice: () -> Unit,
    onOpenAstra: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ArcReactorOrb(
            status = status,
            amplitude = amplitude,
            isSpeaking = isSpeaking,
            orbType = orbType,
            colorHue = colorHue,
            size = 196.dp,
            onClick = onToggleVoice
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = when {
                isHindi -> "नमस्ते, बॉस"
                isUrdu -> "السلام علیکم، باس"
                else -> "Hello, Boss"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = cs.onBackground,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = when {
                isHindi -> "आज मैं आपकी क्या मदद कर सकता हूँ?"
                isUrdu -> "آج میں آپ کی کیا مدد کر سکتا ہوں؟"
                else -> "How can I help you today?"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(26.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MinimalPromptChip(
                icon = Icons.Default.Search,
                label = if (isUrdu) "ڈیپ ریسرچ" else if (isHindi) "डीप रिसर्च" else "Deep Research",
                testTag = "prompt_chip_research",
                onClick = onOpenResearch
            )
            MinimalPromptChip(
                icon = Icons.Default.CameraAlt,
                label = if (isUrdu) "کیمرہ اسکین" else if (isHindi) "कैमरा स्कैन" else "Scan with Camera",
                testTag = "prompt_chip_camera",
                onClick = onOpenCamera
            )
            MinimalPromptChip(
                icon = Icons.Default.GraphicEq,
                label = if (isVoiceActive) (if (isUrdu) "وائس جاری" else "Voice Active") else (if (isUrdu) "وائس موڈ" else if (isHindi) "वॉयस मोड" else "Voice Mode"),
                testTag = "prompt_chip_voice",
                onClick = onToggleVoice
            )
            MinimalPromptChip(
                icon = Icons.Default.AutoAwesome,
                label = if (isUrdu) "ایسٹرا ہب" else if (isHindi) "Astra हब" else "Astra Hub",
                testTag = "directive_card_astra_hub",
                onClick = onOpenAstra
            )
        }
    }
}

@Composable
private fun MinimalPromptChip(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = cs.surfaceVariant.copy(alpha = if (isDark) 0.76f else 0.9f),
        border = BorderStroke(0.85.dp, cs.outline.copy(alpha = if (isDark) 0.62f else 0.45f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = cs.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun QuickHudStrip(
    isTermuxRunning: Boolean,
    isTorchOn: Boolean = false,
    messageCount: Int = 0,
    userDisplayName: String? = null,
    onOpenAccountLogin: () -> Unit = {},
    onOpenAstra: () -> Unit = {},
    onOpenSuite2: () -> Unit = {},
    onOpenCapCutEditing: () -> Unit = {},
    onOpenFeaturesHub: () -> Unit = {},
    onOpenChatHistory: () -> Unit = {},
    onOpenPersonalMemory: () -> Unit = {},
    onOpenDefaultAssistant: () -> Unit = {},
    onOpenProductHunter: () -> Unit = {},
    onOpenAiCam: () -> Unit = {},
    onToggleTorch: () -> Unit = {},
    onOpenNetflixHub: () -> Unit = {},
    onOpenTermux: () -> Unit,
    onOpenVideoHub: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenCommands: () -> Unit,
    onOpenFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickPillButton(
            icon = Icons.Default.AccountCircle,
            label = userDisplayName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() }?.let { "Account: $it" } ?: "Preview Mode",
            tint = JarvisStatusReady,
            testTag = "top_account_login_button",
            onClick = onOpenAccountLogin
        )
        QuickPillButton(
            icon = Icons.Default.AutoAwesome,
            label = "GPT-6.3 Astra",
            tint = JarvisCyan,
            testTag = "top_astra_hub_button",
            onClick = onOpenAstra
        )
        QuickPillButton(
            icon = Icons.Default.AutoAwesome,
            label = "AI Suite 2.0",
            tint = Color(0xFF00E676),
            testTag = "top_ai_suite2_button",
            onClick = onOpenSuite2
        )
        QuickPillButton(
            icon = Icons.Default.MovieCreation,
            label = "CapCut AI",
            tint = Color(0xFFFF4081),
            testTag = "top_capcut_pill",
            onClick = onOpenCapCutEditing
        )
        QuickPillButton(
            icon = Icons.Default.Bolt,
            label = "95 AI Superpowers 🚀",
            tint = JarvisCyan,
            testTag = "top_90_features_button",
            onClick = onOpenFeaturesHub
        )
        QuickPillButton(
            icon = Icons.Default.History,
            label = if (messageCount > 0) "History ($messageCount)" else "History",
            tint = JarvisCyan,
            testTag = "top_chat_history_button",
            onClick = onOpenChatHistory
        )
        QuickPillButton(
            icon = Icons.Default.Psychology,
            label = "Memory & Core",
            tint = JarvisPurple,
            testTag = "top_personal_memory_button",
            onClick = onOpenPersonalMemory
        )
        QuickPillButton(
            icon = Icons.Default.PowerSettingsNew,
            label = "Power Agent ⚡",
            tint = JarvisCyan,
            testTag = "top_power_agent_button",
            onClick = onOpenDefaultAssistant
        )
        QuickPillButton(
            icon = Icons.Default.ShoppingBag,
            label = "AI Shopping 🛍️",
            tint = JarvisCyan,
            testTag = "top_shopping_button",
            onClick = onOpenProductHunter
        )
        QuickPillButton(
            icon = Icons.Default.CameraAlt,
            label = "AI Vision",
            tint = JarvisPurple,
            testTag = "top_ai_cam_pill",
            onClick = onOpenAiCam
        )
        QuickPillButton(
            icon = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
            label = if (isTorchOn) "Torch ON" else "Torch",
            tint = if (isTorchOn) JarvisGold else JarvisCyanDim,
            testTag = "top_torch_button",
            onClick = onToggleTorch
        )
        QuickPillButton(
            icon = Icons.Default.Tv,
            label = "Netflix 🍿",
            tint = Color(0xFFE50914),
            testTag = "top_netflix_pill",
            onClick = onOpenNetflixHub
        )
        QuickPillButton(
            icon = Icons.Default.Terminal,
            label = "Termux",
            tint = if (isTermuxRunning) JarvisStatusReady else JarvisCyanDim,
            testTag = "top_termux_button",
            onClick = onOpenTermux
        )
        QuickPillButton(
            icon = Icons.Default.SmartDisplay,
            label = "Video Hub",
            tint = JarvisCyan,
            testTag = "top_video_hub_button",
            onClick = onOpenVideoHub
        )
        QuickPillButton(
            icon = Icons.Default.Bookmark,
            label = "Notes",
            tint = JarvisCyanDim,
            testTag = "top_notes_button",
            onClick = onOpenNotes
        )
        QuickPillButton(
            icon = Icons.Default.Code,
            label = "Commands",
            tint = JarvisCyanDim,
            testTag = "top_commands_button",
            onClick = onOpenCommands
        )
        QuickPillButton(
            icon = Icons.Default.Feedback,
            label = "Feedback",
            tint = JarvisPurple,
            testTag = "top_feedback_button",
            onClick = onOpenFeedback
        )
    }
}

@Composable
private fun QuickPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.9f),
        border = BorderStroke(0.75.dp, cs.outlineVariant),
        modifier = Modifier
            .height(34.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDark) tint else cs.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = cs.onSurface,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusDisplayLabel(
    status: AssistantStatus,
    isHindi: Boolean = false,
    isConversationActive: Boolean = false,
    language: String = "auto"
) {
    val (statusText, statusColor) = when {
        isConversationActive && status == AssistantStatus.LISTENING -> {
            when (language) {
                "ur" -> "ہینڈز فری: آپ کی بات سن رہا ہوں…"
                "hi" -> "हैंड्स-फ्री: सुन रहा हूँ… बोलिए"
                else -> "HANDS-FREE: LISTENING… (SPEAK NOW)"
            } to JarvisStatusListening
        }
        isConversationActive && status == AssistantStatus.SPEAKING -> {
            when (language) {
                "ur" -> "جواب دے رہا ہوں…"
                "hi" -> "उत्तर दे रहा हूँ…"
                else -> "JARVIS SPEAKING…"
            } to JarvisStatusSpeaking
        }
        isConversationActive && status == AssistantStatus.THINKING -> {
            when (language) {
                "ur" -> "سوچ رہا ہوں…"
                "hi" -> "प्रोसेसिंग… (न्यूरल कोर)"
                else -> "PROCESSING INSTRUCTION…"
            } to JarvisStatusThinking
        }
        status == AssistantStatus.READY -> (if (language == "ur") "سسٹم تیار (READY)" else if (isHindi) "सिस्टम तैयार (READY)" else "SYSTEM READY") to JarvisStatusReady
        status == AssistantStatus.CONNECTING -> (if (language == "ur") "کنیکٹ ہو رہا ہے…" else if (isHindi) "वॉयस लिंक कनेक्ट हो रहा है…" else "INITIALIZING VOICE LINK…") to JarvisCyan
        status == AssistantStatus.LISTENING -> (if (language == "ur") "سن رہا ہوں… فرمائیے" else if (isHindi) "सुन रहा हूँ… बोलिए" else "LISTENING… (SPEAK NOW)") to JarvisStatusListening
        status == AssistantStatus.THINKING -> (if (language == "ur") "نیورل پروسیسنگ جاری ہے…" else if (isHindi) "प्रोसेसिंग… (NEURAL CORE)" else "PROCESSING NEURAL CORE…") to JarvisStatusThinking
        status == AssistantStatus.SPEAKING -> (if (language == "ur") "بول رہا ہوں…" else if (isHindi) "बोल रहा हूँ… (SPEAKING)" else "SPEAKING…") to JarvisStatusSpeaking
        status == AssistantStatus.INTERRUPTED -> (if (language == "ur") "انٹرپٹڈ — سن رہا ہوں" else if (isHindi) "इंटरप्टेड — सुन रहा हूँ" else "INTERRUPTED — LISTENING") to JarvisCrimson
        status == AssistantStatus.DISCONNECTED -> (if (isHindi) "स्टैंडबाय मोड" else "OFFLINE / STANDBY") to Color(0xFF64748B)
        status == AssistantStatus.RECONNECTING -> (if (isHindi) "री-कनेक्ट हो रहा है…" else "RECONNECTING…") to JarvisGold
        status == AssistantStatus.ERROR -> (if (isHindi) "सिस्टम एरर" else "SYSTEM ALERT") to JarvisStatusError
        else -> "STANDBY" to JarvisStatusReady
    }

    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    val resolvedStatusColor = when {
        status == AssistantStatus.LISTENING -> if (isDark) JarvisStatusListening else Color(0xFF059669)
        status == AssistantStatus.THINKING -> if (isDark) JarvisStatusThinking else Color(0xFFD97706)
        status == AssistantStatus.SPEAKING -> cs.tertiary
        status == AssistantStatus.ERROR || status == AssistantStatus.INTERRUPTED -> cs.error
        status == AssistantStatus.DISCONNECTED -> cs.onSurfaceVariant
        else -> cs.primary
    }

    AnimatedContent(
        targetState = statusText to resolvedStatusColor,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "status_pill_transition"
    ) { (text, color) ->
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = color.copy(alpha = if (isDark) 0.16f else 0.12f),
            border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = text,
                    color = color,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}
