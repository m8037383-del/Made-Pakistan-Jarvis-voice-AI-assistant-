package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.JarvisDatabase
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.data.model.AstraLongRunEntity
import com.example.data.model.AstraProjectEntity
import com.example.data.model.CrmClientEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.ReminderEntity
import com.example.service.ActionOrchestrationEngine
import com.example.service.AstraEngine
import com.example.service.AstraTab
import com.example.service.CodeTarget
import com.example.service.GeminiRestService
import com.example.service.IntelligentUiWidget
import com.example.service.JarvisToolManager
import com.example.ui.components.QuickDirectivesGrid
import com.example.ui.components.SettingsSheet
import com.example.ui.components.astra.AstraHubSheet
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AstraFeaturesRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testBuildAstraModelDirectiveAndModelMapping() {
        val project = AstraProjectEntity(
            title = "Mobile App Launch",
            description = "Build release APK",
            customInstructions = "Prefer concise Kotlin snippets",
            referenceNotes = "48dp touch targets required",
            isActive = true
        )
        val astraDirective = AstraEngine.buildAstraModelDirective("GPT-6.3 Astra", project)
        assertTrue(astraDirective.contains("GPT-6.3 Astra"))
        assertTrue(astraDirective.contains("Mobile App Launch"))
        assertTrue(astraDirective.contains("Prefer concise Kotlin snippets"))

        val liveDirective = AstraEngine.buildAstraModelDirective("GPT-Live-1.2", null)
        assertTrue(liveDirective.contains("GPT-Live-1.2"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val rest = GeminiRestService(JarvisToolManager(context))
        assertEquals(GeminiRestService.PRO_MODEL_NAME, rest.resolveModelName("GPT-6.3 Astra"))
        assertEquals(GeminiRestService.DEFAULT_MODEL_NAME, rest.resolveModelName("GPT-Live-1.2"))
    }

    @Test
    fun testIntelligentUiParsingAndOfflineGeneration() = runBlocking {
        val calcJson = """
            ```json
            {"type":"SLIDER_CALC","title":"Budget Planner","subtitle":"Live","primaryLabel":"Rate","primaryMin":10,"primaryMax":100,"primaryDefault":50,"primaryUnit":"$","secondaryLabel":"Hours","secondaryMin":1,"secondaryMax":40,"secondaryDefault":10,"secondaryUnit":"h","formula":"MULTIPLY","resultLabel":"Total","resultUnit":"$"}
            ```
        """.trimIndent()
        val parsedCalc = AstraEngine.parseIntelligentUiWidget(calcJson)
        assertTrue(parsedCalc is IntelligentUiWidget.SliderCalc)
        assertEquals("Budget Planner", parsedCalc?.title)

        val tableJson = """{"type":"TABLE","title":"Plans","subtitle":"Compare","headers":["Tier","Cost"],"rows":[["Free","$0"],["Pro","$20"]]}"""
        val parsedTable = AstraEngine.parseIntelligentUiWidget(tableJson)
        assertTrue(parsedTable is IntelligentUiWidget.ComparisonTable)

        val chartJson = """{"type":"BAR_CHART","title":"Scores","subtitle":"Metrics","unit":"%","bars":[{"label":"Speed","value":90},{"label":"UX","value":85}]}"""
        val parsedChart = AstraEngine.parseIntelligentUiWidget(chartJson)
        assertTrue(parsedChart is IntelligentUiWidget.BarChart)

        val offlineLoan = AstraEngine.generateIntelligentUiWidget("Calculate my loan EMI", useAi = false)
        assertTrue(offlineLoan is IntelligentUiWidget.SliderCalc)

        val offlineChecklist = AstraEngine.generateIntelligentUiWidget("Launch plan steps", useAi = false)
        assertTrue(offlineChecklist is IntelligentUiWidget.Checklist)
    }

    @Test
    fun testRunDotCheckInEvaluatesRealLocalRecords() = runBlocking {
        val dot = AstraDotEntity(
            id = 7L,
            name = "Executive Dot",
            roleBadge = "PERSONAL DOT",
            goal = "Watch overdue invoices, target prices, and study notes",
            autonomyMode = "CHECK_IN",
            connectedToolsCsv = "NOTES,REMINDERS,PRICE_WATCH,CRM"
        )
        val now = System.currentTimeMillis()
        val result = AstraEngine.runDotCheckIn(
            dot = dot,
            notes = listOf(NoteEntity(content = "Review study notes for Astra launch")),
            reminders = listOf(ReminderEntity(title = "Send proposal", triggerTime = now - 3600_000L)),
            priceOrders = listOf(
                PriceWatchOrderEntity(
                    itemName = "Pixel Buds",
                    storeName = "StoreX",
                    currentPrice = 99.0,
                    targetPrice = 120.0
                )
            ),
            crmClients = listOf(
                CrmClientEntity(
                    clientName = "Acme Corp",
                    projectTitle = "Landing Page",
                    rateOrBudget = 500.0,
                    deadlineMillis = now - 86_400_000L,
                    invoiceStatus = "OVERDUE"
                )
            ),
            useAi = false
        )
        assertTrue(result.summary.isNotBlank())
        assertTrue(result.activities.any { it.title.contains("Acme Corp") && it.kind == "APPROVAL_NEEDED" })
        assertTrue(result.activities.any { it.title.contains("Pixel Buds") })
        assertTrue(result.activities.any { it.title.contains("Send proposal") })
    }

    @Test
    fun testLongRunStepAndCodeArtifactSanitization() = runBlocking {
        val step0 = AstraEngine.executeLongRunStep("Ship mobile app", 0, "", useAi = false)
        assertTrue(step0.contains("Ship mobile app"))

        val html = AstraEngine.generateCodeArtifact("Countdown App", CodeTarget.HTML_APP, useAi = false)
        assertTrue(html.contains("<html"))
        val svg = AstraEngine.generateCodeArtifact("Astra Badge", CodeTarget.SVG_ART, useAi = false)
        val preview = AstraEngine.preparePreviewHtml(svg + "<script>alert(1)</script>", CodeTarget.SVG_ART)
        assertTrue(preview.contains("<svg"))
        assertTrue(!preview.contains("alert(1)"))
    }

    @Test
    fun testActionOrchestrationRoutesAstraCommandsInEnglishAndUrdu() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = ActionOrchestrationEngine(context, JarvisToolManager(context))

        val r1 = engine.orchestrateCommand("open gpt astra", "en")
        assertEquals("DOTS", r1.openAstraTab)

        val r2 = engine.orchestrateCommand("open dots", "en")
        assertEquals("DOTS", r2.openAstraTab)

        val r3 = engine.orchestrateCommand("start long run mode", "en")
        assertEquals("LONG_RUN", r3.openAstraTab)

        val r4 = engine.orchestrateCommand("open intelligent ui", "en")
        assertEquals("LAB", r4.openAstraTab)

        val r5 = engine.orchestrateCommand("open astra coder", "en")
        assertEquals("CODER", r5.openAstraTab)

        val r6 = engine.orchestrateCommand("پروجیکٹس کھولو", "ur")
        assertEquals("PROJECTS", r6.openAstraTab)

        val r7 = engine.orchestrateCommand("ایسٹرا کھولو", "ur")
        assertEquals("DOTS", r7.openAstraTab)
    }

    @Test
    fun testAstraDaoRoomPersistence() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, JarvisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.astraDao()
            val dotId = dao.insertDot(AstraDotEntity(name = "Deal Scout", roleBadge = "DOT", goal = "Track deals"))
            assertTrue(dotId > 0)
            dao.insertDotActivity(
                AstraDotActivityEntity(dotId = dotId, dotName = "Deal Scout", title = "Deal found", detail = "20% off")
            )
            assertEquals(1, dao.getAllDots().first().size)
            assertEquals(1, dao.getAllDotActivities().first().size)

            val p1 = dao.insertProject(AstraProjectEntity(title = "P1", isActive = true))
            val p2 = dao.insertProject(AstraProjectEntity(title = "P2", isActive = false))
            dao.clearActiveProjects()
            dao.activateProjectById(p2)
            val projects = dao.getAllProjects().first()
            assertEquals(p2, projects.firstOrNull { it.isActive }?.id)
            assertNotNull(projects.firstOrNull { it.id == p1 && !it.isActive })

            val lrId = dao.insertLongRun(AstraLongRunEntity(goal = "Research", status = "RUNNING"))
            assertTrue(lrId > 0)
            assertEquals(1, dao.getAllLongRuns().first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun testAstraHubTabsAndQuickDirectiveCardRender() {
        var opened = false
        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    QuickDirectivesGrid(
                        isVoiceActive = false,
                        onToggleVoiceMode = {},
                        onOpenNeuralLens = {},
                        onOpenAmoledMap = {},
                        onOpenAuraControl = {},
                        onOpenDeepResearch = {},
                        onOpenProductHunter = {},
                        onOpenSuperpowers = {},
                        onOpenAstra = { opened = true }
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("directive_card_astra_hub").performScrollTo().performClick()
        assertTrue(opened)
    }

    @Test
    fun testAstraHubSheetTabSwitchingAndSettingsModels() {
        composeTestRule.setContent {
            MyApplicationTheme {
                AstraHubSheet(
                    initialTab = AstraTab.DOTS,
                    selectedAiModel = "GPT-6.3 Astra",
                    dots = emptyList(),
                    dotActivities = emptyList(),
                    projects = emptyList(),
                    longRuns = emptyList(),
                    activeWidget = null,
                    attachmentResult = null,
                    coderOutput = "",
                    coderTarget = CodeTarget.HTML_APP,
                    isBusy = false,
                    statusMessage = "",
                    onSelectModel = {},
                    onCreateDotFromPreset = {},
                    onCreateCustomDot = { _, _, _, _, _ -> },
                    onToggleDotEnabled = { _, _ -> },
                    onRunDotCheckIn = {},
                    onDeleteDot = {},
                    onResolveDotActivity = { _, _ -> },
                    onVoiceCallDot = {},
                    onGenerateWidget = {},
                    onAnalyzeAttachment = { _, _, _ -> },
                    onOpenLiveLens = {},
                    onStartLongRun = {},
                    onPauseLongRun = {},
                    onResumeLongRun = {},
                    onDeleteLongRun = {},
                    onGenerateCode = { _, _ -> },
                    onCreateProjectFromPreset = {},
                    onCreateCustomProject = { _, _, _, _ -> },
                    onActivateProject = {},
                    onClearActiveProject = {},
                    onTogglePinProject = {},
                    onDeleteProject = {},
                    onSendPromptToChat = {},
                    onSpeakText = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("astra_tab_lab").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("astra_pick_media_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("astra_tab_long_run").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("start_long_run_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("astra_tab_coder").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("coder_generate_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("astra_tab_projects").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("toggle_project_creator_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testSettingsSheetShowsGptAstraAndLiveModels() {
        composeTestRule.setContent {
            MyApplicationTheme {
                SettingsSheet(
                    apiKey = "",
                    selectedVoice = "Kore",
                    selectedModelPersona = "JARVIS",
                    isVoiceOutputEnabled = true,
                    speechRate = 1.0f,
                    speechPitch = 1.0f,
                    isContinuousListening = true,
                    bargeInSensitivity = 0.35f,
                    isWakeWordEnabled = false,
                    wakeWordSensitivity = 0.5f,
                    selectedAiModel = "GPT-6.3 Astra",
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
        composeTestRule.onNodeWithText("GPT-6.3 Astra").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("GPT-Live-1.2").performScrollTo().assertIsDisplayed()
    }
}
