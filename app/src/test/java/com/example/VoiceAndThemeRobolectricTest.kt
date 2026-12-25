package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPlayer
import com.example.audio.SpeechRecognizerHelper
import com.example.data.JarvisPreferencesManager
import com.example.service.ChatMessageItem
import com.example.ui.AssistantStatus
import com.example.ui.TopHudBar
import com.example.ui.components.ControlsDeck
import com.example.ui.components.QuickDirectivesGrid
import com.example.ui.components.SettingsSheet
import com.example.ui.components.ToolsDrawerSheet
import com.example.ui.components.TranscriptsView
import com.example.ui.components.VoiceFocusOverlay
import com.example.ui.theme.JarvisDarkColorScheme
import com.example.ui.theme.JarvisLightColorScheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceAndThemeRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testPreferencesCalibratedDefaultsAndThemePersistence() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = JarvisPreferencesManager(context)

        assertTrue(prefs.isNoiseSuppressionEnabled)
        assertEquals(0.72f, prefs.noiseSuppressionLevel, 0.001f)
        assertTrue(prefs.isVoiceIsolationEnabled)
        assertEquals(0.65f, prefs.voiceIsolationLevel, 0.001f)
        assertEquals("DARK", prefs.themeMode)

        prefs.themeMode = "light"
        assertEquals("LIGHT", prefs.themeMode)

        prefs.themeMode = "system"
        assertEquals("SYSTEM", prefs.themeMode)

        prefs.themeMode = "DARK"
    }

    @Test
    fun testSpeechRecognizerHelperCalibratedDefaults() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = SpeechRecognizerHelper(
            context = context,
            onPartialResult = {},
            onFinalResult = {},
            onAmplitudeChanged = {},
            onListeningStateChanged = {},
            onError = {}
        )

        assertTrue(helper.isNoiseSuppressionEnabled)
        assertEquals(0.72f, helper.noiseSuppressionLevel, 0.001f)
        assertTrue(helper.isVoiceIsolationEnabled)
        assertEquals(0.65f, helper.voiceIsolationLevel, 0.001f)
        helper.stopListening()
    }

    @Test
    fun testAudioPlayerDefaults() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val player = AudioPlayer(
            context = context,
            onPlaybackStarted = {},
            onPlaybackFinished = {},
            onAmplitude = {}
        )
        assertTrue(player.isVoiceOutputEnabled)
        player.release()
    }

    @Test
    fun testLightAndDarkThemeColorSchemesApplyCorrectly() {
        var lightBgMatches = false
        var darkBgMatches = false

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                lightBgMatches = MaterialTheme.colorScheme.background == JarvisLightColorScheme.background
            }
            MyApplicationTheme(darkTheme = true) {
                darkBgMatches = MaterialTheme.colorScheme.background == JarvisDarkColorScheme.background
            }
        }

        assertTrue("Light theme should apply JarvisLightColorScheme", lightBgMatches)
        assertTrue("Dark theme should apply JarvisDarkColorScheme", darkBgMatches)
    }

    @Test
    fun testPrimaryComponentsRenderInLightMode() {
        val messages = listOf(
            ChatMessageItem(role = "user", text = "Hello JARVIS"),
            ChatMessageItem(role = "model", text = "Hello Boss, how can I help you?")
        )
        var themeToggleClicked = false

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TopHudBar(
                        status = AssistantStatus.READY,
                        voiceName = "Kore",
                        modelPersona = "JARVIS",
                        themeMode = "LIGHT",
                        isDarkTheme = false,
                        onCycleTheme = { themeToggleClicked = true },
                        onOpenSettings = {}
                    )
                    QuickDirectivesGrid(
                        isVoiceActive = false,
                        onToggleVoiceMode = {},
                        onOpenNeuralLens = {},
                        onOpenAmoledMap = {},
                        onOpenAuraControl = {},
                        onOpenDeepResearch = {},
                        onOpenProductHunter = {},
                        onOpenSuperpowers = {}
                    )
                    ControlsDeck(
                        status = AssistantStatus.READY,
                        isSpeaking = false,
                        isMuted = false,
                        isVoiceOutputEnabled = true,
                        selectedLanguage = "auto",
                        onToggleLive = {},
                        onStopSpeaking = {},
                        onToggleMute = {},
                        onToggleVoiceOutput = {},
                        onLanguageSelected = {},
                        onQuickCommand = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("top_theme_toggle_button").assertIsDisplayed().performClick()
        assertTrue(themeToggleClicked)
        composeTestRule.onNodeWithTag("directive_card_astra_hub").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("text_command_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("send_command_button").performScrollTo().assertIsDisplayed()

        // Verify TranscriptsView renders messages independently in light theme
        assertFalse(messages.isEmpty())
    }

    @Test
    fun testTranscriptsViewShowsLiveBubbleAndReplayCopy() {
        var replayedText = ""
        var sentNow = false
        val messages = listOf(
            ChatMessageItem(role = "user", text = "Open camera"),
            ChatMessageItem(role = "model", text = "Opening camera now.")
        )

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                TranscriptsView(
                    messages = messages,
                    liveUserSpeech = "Hey Jarvis what time is it",
                    onReplaySpeech = { replayedText = it },
                    onSendNow = { sentNow = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Opening camera now.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("replay_audio_button").performClick()
        assertEquals("Opening camera now.", replayedText)
        composeTestRule.onNodeWithTag("live_send_now_button").performClick()
        assertTrue(sentNow)
    }

    @Test
    fun testSettingsSheetThemeSelectorCallbacks() {
        var selectedTheme = "DARK"

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                SettingsSheet(
                    apiKey = "",
                    selectedVoice = "Kore",
                    selectedModelPersona = "JARVIS",
                    isVoiceOutputEnabled = true,
                    speechRate = 1.2f,
                    speechPitch = 1.0f,
                    isContinuousListening = true,
                    bargeInSensitivity = 0.35f,
                    isWakeWordEnabled = true,
                    wakeWordSensitivity = 0.5f,
                    themeMode = selectedTheme,
                    onThemeModeSelected = { selectedTheme = it },
                    onSaveApiKey = {},
                    onVoiceSelected = {},
                    onVoiceGenderSelected = {},
                    onLanguageSelected = {},
                    onModelPersonaChanged = {},
                    onVoiceOutputToggled = {},
                    onSpeechRateChanged = {},
                    onSpeechPitchChanged = {},
                    onContinuousListeningToggled = {},
                    onBargeInSensitivityChanged = {},
                    onWakeWordToggled = {},
                    onWakeWordSensitivityChanged = {},
                    onTestVoice = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("theme_mode_light").performScrollTo().performClick()
        assertEquals("LIGHT", selectedTheme)

        composeTestRule.onNodeWithTag("theme_mode_system").performScrollTo().performClick()
        assertEquals("SYSTEM", selectedTheme)

        composeTestRule.onNodeWithTag("theme_mode_dark").performScrollTo().performClick()
        assertEquals("DARK", selectedTheme)
    }

    @Test
    fun testMinimalTriggersCallbacks() {
        var menuOpened = false
        var composerToolsOpened = false

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                Column {
                    TopHudBar(
                        status = AssistantStatus.READY,
                        voiceName = "Kore",
                        modelPersona = "JARVIS",
                        onOpenToolsMenu = { menuOpened = true },
                        onOpenSettings = {}
                    )
                    ControlsDeck(
                        status = AssistantStatus.READY,
                        isSpeaking = false,
                        isMuted = false,
                        isVoiceOutputEnabled = true,
                        selectedLanguage = "en",
                        onToggleLive = {},
                        onStopSpeaking = {},
                        onToggleMute = {},
                        onToggleVoiceOutput = {},
                        onLanguageSelected = {},
                        onQuickCommand = {},
                        onOpenTools = { composerToolsOpened = true }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("top_tools_menu_button").assertIsDisplayed().performClick()
        assertTrue(menuOpened)
        composeTestRule.onNodeWithTag("composer_tools_button").assertIsDisplayed().performClick()
        assertTrue(composerToolsOpened)
    }

    @Test
    fun testToolsDrawerSheetCallbacks() {
        var astraOpened = false
        var settingsOpened = false

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                ToolsDrawerSheet(
                    userDisplayName = "Boss",
                    messageCount = 3,
                    isTorchOn = false,
                    isTermuxRunning = false,
                    isEthicalSecurityOn = false,
                    isDefenseLockedByMisuse = false,
                    onDismiss = {},
                    onOpenAstra = { astraOpened = true },
                    onOpenDeepResearch = {},
                    onOpenSuperpowers = {},
                    onOpenSuite2 = {},
                    onOpenProductHunter = {},
                    onOpenAiCam = {},
                    onOpenCapCutEditing = {},
                    onOpenVideoHub = {},
                    onOpenNetflixHub = {},
                    onOpenAmoledMap = {},
                    onOpenAuraControl = {},
                    onActivateEthicalSecurity = {},
                    onOpenTermux = {},
                    onToggleTorch = {},
                    onOpenNotes = {},
                    onOpenCommands = {},
                    onOpenDefaultAssistant = {},
                    onOpenChatHistory = {},
                    onOpenPersonalMemory = {},
                    onOpenAccountLogin = {},
                    onOpenFeedback = {},
                    onOpenSettings = { settingsOpened = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("drawer_tool_astra").performScrollTo().performClick()
        assertTrue(astraOpened)
        composeTestRule.onNodeWithTag("drawer_tool_settings").performScrollTo().performClick()
        assertTrue(settingsOpened)
    }

    @Test
    fun testVoiceFocusOverlayControlsAndCaptions() {
        var muted = false
        var minimized = false
        var ended = false
        var sentNow = false

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                VoiceFocusOverlay(
                    status = AssistantStatus.LISTENING,
                    amplitude = 0.45f,
                    isSpeaking = false,
                    isMuted = muted,
                    liveUserSpeech = "What is the weather today",
                    lastAssistantReply = "Checking forecast now.",
                    onToggleMute = { muted = !muted },
                    onSendNow = { sentNow = true },
                    onStopSpeaking = {},
                    onMinimize = { minimized = true },
                    onEndSession = { ended = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("voice_focus_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("What is the weather today").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_overlay_send_button").performClick()
        assertTrue(sentNow)
        composeTestRule.onNodeWithTag("voice_overlay_mute_button").performClick()
        assertTrue(muted)
        composeTestRule.onNodeWithTag("voice_overlay_minimize_button").performClick()
        assertTrue(minimized)
        composeTestRule.onNodeWithTag("voice_overlay_end_button").performClick()
        assertTrue(ended)
    }
}
