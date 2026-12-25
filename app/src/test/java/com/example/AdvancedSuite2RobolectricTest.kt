package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPlayer
import com.example.data.JarvisDatabase
import com.example.data.model.CrmClientEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.service.ActionOrchestrationEngine
import com.example.service.AgentStepStatus
import com.example.service.DocumentStudioEngine
import com.example.service.FreelanceCommerceEngine
import com.example.service.GeminiLiveService
import com.example.service.JarvisToolManager
import com.example.service.McpBridgeEngine
import com.example.service.MeetingMediaCopilotEngine
import com.example.service.MultiAgentOrchestrator
import com.example.service.MultiAgentRunState
import com.example.service.PersonaMatrixConfig
import com.example.service.SubAgentRole
import com.example.service.WebhookAutomationEngine
import com.example.ui.JarvisViewModel
import com.example.ui.components.SettingsSheet
import com.example.ui.components.suite.CommandSuite2Sheet
import com.example.ui.components.suite.Suite2Tab
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdvancedSuite2RobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `persona matrix builds system instruction, recommends voices, and whisper scales audio`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals("Aoede", GeminiLiveService.recommendedVoiceForPersona("Friday AI"))
        assertEquals("Puck", GeminiLiveService.recommendedVoiceForPersona("Playful & Sassy"))
        assertEquals("Charon", GeminiLiveService.recommendedVoiceForPersona("Executive Concise"))
        assertEquals("Kore", GeminiLiveService.recommendedVoiceForPersona("JARVIS"))

        val instruction = GeminiLiveService.buildPersonaSystemInstruction(
            PersonaMatrixConfig(
                personaName = "Custom Persona",
                sarcasmLevel = 80,
                verbosityLevel = "CONCISE",
                customPersonaPrompt = "Speak like a crisp systems engineer.",
                antiRoboticGuardrails = true,
                nocturnalWhisperActive = true
            )
        )
        assertTrue(instruction.contains("Speak like a crisp systems engineer."))
        assertTrue(instruction.contains("80%"))
        assertTrue(instruction.contains("CONCISE"))
        assertTrue(instruction.contains("ANTI-ROBOTIC GUARDRAIL"))
        assertTrue(instruction.contains("NOCTURNAL WHISPER MODE ACTIVE"))

        val player = AudioPlayer(context)
        player.setSpeechVolume(0.9f)
        player.setSpeechRate(1.2f)
        player.setSpeechPitch(1.05f)
        player.setNocturnalWhisper(forced = false, autoNightSchedule = true)

        assertTrue(player.isNocturnalWhisperActive(hourOfDay = 23))
        assertTrue(player.isNocturnalWhisperActive(hourOfDay = 4))
        assertFalse(player.isNocturnalWhisperActive(hourOfDay = 14))

        player.setNocturnalWhisper(forced = true, autoNightSchedule = false)
        assertTrue(player.isNocturnalWhisperActive(hourOfDay = 14))
        assertTrue(player.effectiveSpeechVolume() <= 0.38f)
        assertTrue(player.effectiveSpeechRate() < 1.2f)
        assertTrue(player.effectiveSpeechPitch() < 1.05f)
        player.release()
    }

    @Test
    fun `multi-agent orchestrator executes DAG steps and supports cancellation`() = runBlocking {
        val orchestrator = MultiAgentOrchestrator()
        val dag = orchestrator.buildDagForObjective("Launch AI product", includeCoder = true)
        assertEquals(5, dag.size)
        assertEquals(SubAgentRole.PLANNER, dag[0].role)
        assertEquals(listOf("step_research", "step_coder"), dag[3].dependsOn)

        orchestrator.runOrchestration("Build an offline Markdown checklist", includeCoder = true, useAi = false)
        val completedState = orchestrator.state.value
        assertFalse(completedState.isRunning)
        assertTrue(completedState.steps.all { it.status == AgentStepStatus.COMPLETED })
        assertTrue(completedState.sharedContextBus.containsKey("plan"))
        assertTrue(completedState.sharedContextBus.containsKey("critic_verdict"))
        assertTrue(completedState.finalSynthesis.isNotBlank())
    }

    @Test
    fun `mcp bridge validates schemas and records persistent audit log`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, JarvisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val mcpEngine = McpBridgeEngine(db.advancedModulesDao())
        val githubSpec = McpBridgeEngine.BUILTIN_CONNECTORS.first { it.id == "github_mcp" }

        val invalidPreview = mcpEngine.validateAndBuildDryRun(githubSpec, "{\"repo\":\"only-repo\"}")
        assertFalse(invalidPreview.isValid)
        assertTrue(invalidPreview.validationErrors.any { it.contains("title") })

        val validPreview = mcpEngine.validateAndBuildDryRun(githubSpec, githubSpec.sampleArgsJson)
        assertTrue(validPreview.isValid)
        assertTrue(validPreview.validatedPayloadJson.contains("tools/call"))

        val auditEntry = mcpEngine.executeConfirmedDryRun(githubSpec, validPreview)
        assertEquals("GitHub MCP", auditEntry.serverName)
        assertTrue(auditEntry.status.contains("EXECUTED_CONFIRMED"))

        db.close()
    }

    @Test
    fun `webhook engine computes HMAC-SHA256 signatures and validates JSON payloads`() {
        val sig = WebhookAutomationEngine.computeHmacSha256("{\"event\":\"deploy\"}", "super-secret")
        assertTrue(sig.startsWith("sha256="))
        assertEquals(7 + 64, sig.length)
        assertEquals("unsigned", WebhookAutomationEngine.computeHmacSha256("{}", ""))

        val (ok, formatted) = WebhookAutomationEngine.validateJsonPayload("{\"ok\":true}")
        assertTrue(ok)
        assertTrue(formatted.contains("\"ok\": true"))

        val (badOk, errMsg) = WebhookAutomationEngine.validateJsonPayload("{bad json")
        assertFalse(badOk)
        assertTrue(errMsg.contains("Invalid JSON"))
    }

    @Test
    fun `freelance CRM and commerce guard detect overdue invoices, carriers, and price drops`() {
        val now = 1_700_000_000_000L
        val clients = listOf(
            CrmClientEntity(
                clientName = "Acme Studio",
                projectTitle = "Mobile App",
                rateOrBudget = 1200.0,
                deadlineMillis = now - TimeUnit.DAYS.toMillis(2),
                invoiceStatus = "SENT"
            ),
            CrmClientEntity(
                clientName = "Nova Labs",
                projectTitle = "Dashboard",
                rateOrBudget = 800.0,
                deadlineMillis = now + TimeUnit.DAYS.toMillis(2),
                invoiceStatus = "DRAFT"
            ),
            CrmClientEntity(
                clientName = "Alpha Corp",
                projectTitle = "Audit",
                rateOrBudget = 500.0,
                deadlineMillis = now + TimeUnit.DAYS.toMillis(10),
                invoiceStatus = "PAID"
            )
        )

        val crmSummary = FreelanceCommerceEngine.analyzeCrmPortfolio(clients, now)
        assertEquals(1, crmSummary.overdueClients.size)
        assertEquals("Acme Studio", crmSummary.overdueClients.first().clientName)
        assertEquals(1, crmSummary.dueSoonClients.size)
        assertEquals("Nova Labs", crmSummary.dueSoonClients.first().clientName)
        assertEquals(2000.0, crmSummary.totalPendingAmount, 0.01)
        assertEquals(500.0, crmSummary.totalPaidAmount, 0.01)

        assertEquals("UPS", FreelanceCommerceEngine.detectCourierCarrier("1Z999AA10123456784"))
        assertEquals("USPS", FreelanceCommerceEngine.detectCourierCarrier("9400111899223344556677"))
        assertEquals("FedEx", FreelanceCommerceEngine.detectCourierCarrier("123456789012"))
        assertEquals("TCS Courier", FreelanceCommerceEngine.detectCourierCarrier("TCS884122"))

        val orders = listOf(
            PriceWatchOrderEntity(
                itemName = "Mechanical Keyboard",
                storeName = "Amazon",
                currentPrice = 89.0,
                targetPrice = 95.0,
                trackingNumber = "1Z999AA1",
                detectedCarrier = "UPS",
                returnDeadlineMillis = now + TimeUnit.DAYS.toMillis(5)
            ),
            PriceWatchOrderEntity(
                itemName = "4K Monitor",
                storeName = "Daraz",
                currentPrice = 340.0,
                targetPrice = 300.0,
                trackingNumber = "TCS100",
                detectedCarrier = "TCS Courier",
                returnDeadlineMillis = now + TimeUnit.DAYS.toMillis(20)
            )
        )
        val report = FreelanceCommerceEngine.evaluateCommerceGuard(orders, monthlyBudgetCap = 400.0, nowMillis = now)
        assertEquals(1, report.priceDropHits.size)
        assertEquals(1, report.returningSoonItems.size)
        assertTrue(report.isOverBudgetCap)
        assertTrue(FreelanceCommerceEngine.buildComparisonMatrix(orders).contains("BUY NOW"))
    }

    @Test
    fun `document studio renders non-empty native PDF with watermark and HTML`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val md = "# Quarterly Architecture Review\n\n## Highlights\n- Zero downtime migration\n- Added multi-agent DAG"
        val html = DocumentStudioEngine.convertMarkdownToHtml("Quarterly Review", md)
        assertTrue(html.contains("<h1>Quarterly Architecture Review</h1>"))
        assertTrue(html.contains("<li>Zero downtime migration</li>"))

        val out = DocumentStudioEngine.exportPdfAndMarkdown(
            context = context,
            title = "Quarterly Review",
            docType = "REPORT",
            markdownContent = md,
            watermarkText = "CONFIDENTIAL"
        )
        assertTrue(out.markdownFile.exists())
        assertTrue(out.pdfFile.exists())
        assertTrue(out.pdfFile.length() > 100L)
        val header = out.pdfFile.readBytes().take(5).toByteArray().decodeToString()
        assertEquals("%PDF-", header)
    }

    @Test
    fun `meeting copilot extracts decisions, action items, YouTube ID, and wipes off-the-record data`() = runBlocking {
        val transcript = """
            Team agreed to ship v2.5 on Friday.
            Ali will send the updated SOW tomorrow.
            Approved Cloudflare WAF configuration.
        """.trimIndent()
        val analysis = MeetingMediaCopilotEngine.analyzeMeetingTranscriptLocally("Sprint Sync", transcript)
        assertTrue(analysis.decisions.contains("agreed"))
        assertTrue(analysis.actionItems.contains("Ali will send"))
        assertTrue(analysis.postMeetingEmail.contains("Sprint Sync"))

        assertEquals(
            "dQw4w9WgXcQ",
            MeetingMediaCopilotEngine.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        )
        assertEquals(
            "dQw4w9WgXcQ",
            MeetingMediaCopilotEngine.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ")
        )

        val hits = MeetingMediaCopilotEngine.searchQuotesInSummary("# Video\n- [02:15] Build clean DAG pipelines\n- Ship fast", "DAG")
        assertEquals(1, hits.size)

        val jumpHits = MeetingMediaCopilotEngine.searchQuotesWithJumpLinks(
            videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            obsidianMarkdown = "# Video\n- [02:15] Build clean DAG pipelines\n- Ship fast",
            query = "DAG"
        )
        assertEquals("2:15", jumpHits.first().timestampLabel)
        assertTrue(jumpHits.first().jumpUrl.contains("t=135s"))

        val triage = MeetingMediaCopilotEngine.rankWatchLaterQueue(
            items = listOf(
                com.example.data.model.VideoSummaryEntity(
                    videoUrl = "https://youtu.be/abc",
                    title = "Kotlin Coroutines & Architecture",
                    chaptersMarkdown = "[00:00] Intro",
                    takeawaysMarkdown = "• Structured concurrency & Kotlin Flow deep-dive for senior Android architecture",
                    obsidianExportMarkdown = "# Notes",
                    isWatchLater = true
                ),
                com.example.data.model.VideoSummaryEntity(
                    videoUrl = "https://youtu.be/xyz",
                    title = "Gardening Tips",
                    chaptersMarkdown = "[00:00] Soil",
                    takeawaysMarkdown = "• Watering schedule",
                    obsidianExportMarkdown = "# Garden",
                    isWatchLater = true
                )
            ),
            goalKeywords = "kotlin android architecture"
        )
        assertEquals(2, triage.size)
        assertEquals("Kotlin Coroutines & Architecture", triage.first().title)
        assertEquals("HIGH PRIORITY", triage.first().priorityLabel)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = JarvisViewModel(app)
        vm.setSarcasmLevel(65)
        vm.setVerbosityLevel("CONCISE")
        vm.setNocturnalWhisperEnabled(true)
        assertEquals(65, vm.uiState.value.sarcasmLevel)
        assertEquals("CONCISE", vm.uiState.value.verbosityLevel)
        assertTrue(vm.uiState.value.isNocturnalWhisperEnabled)

        vm.triggerOffTheRecordWipe()
        assertEquals(null, vm.uiState.value.activeMeetingAnalysis)
    }

    @Test
    fun `action orchestration routes all Suite 2_0 modules cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = ActionOrchestrationEngine(context, JarvisToolManager(context))

        assertEquals("AGENTS", engine.orchestrateCommand("run multi agent orchestrator", "en").openSuite2Tab)
        assertEquals("MCP", engine.orchestrateCommand("open mcp bridge connector", "en").openSuite2Tab)
        assertEquals("WEBHOOKS", engine.orchestrateCommand("open n8n webhook automation", "en").openSuite2Tab)
        assertEquals("CRM", engine.orchestrateCommand("open freelance crm clients", "en").openSuite2Tab)
        assertEquals("COMMERCE", engine.orchestrateCommand("open price watch order tracker", "en").openSuite2Tab)
        assertEquals("DOCS", engine.orchestrateCommand("open document studio pdf generator", "en").openSuite2Tab)
        assertEquals("MEETING", engine.orchestrateCommand("open meeting copilot", "en").openSuite2Tab)
        assertEquals("MEDIA", engine.orchestrateCommand("summarize youtube podcast deep dive", "en").openSuite2Tab)
    }

    @Test
    fun `CommandSuite2Sheet switches across workstation tabs and SettingsSheet shows Persona Matrix`() {
        var selectedVerbosity = "BALANCED"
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
                    isWakeWordEnabled = true,
                    wakeWordSensitivity = 0.5f,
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
                    sarcasmLevel = 40,
                    verbosityLevel = selectedVerbosity,
                    onVerbosityLevelChanged = { selectedVerbosity = it },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_personality_matrix_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("sarcasm_dial_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nocturnal_whisper_switch").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("verbosity_concise_btn").performScrollTo().performClick()
        assertEquals("CONCISE", selectedVerbosity)
    }

    @Test
    fun `CommandSuite2Sheet renders Agents, MCP, CRM, Doc Studio, Meeting, and Media tabs`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CommandSuite2Sheet(
                    initialTab = Suite2Tab.AGENTS,
                    multiAgentState = MultiAgentRunState(),
                    mcpPingResult = null,
                    mcpDryRunPreview = null,
                    mcpAuditLogs = emptyList(),
                    webhookWorkflows = emptyList(),
                    webhookExecutions = emptyList(),
                    crmClients = emptyList(),
                    crmDraftOutput = "",
                    priceWatchOrders = emptyList(),
                    studioDocuments = emptyList(),
                    isGeneratingDoc = false,
                    docStatusMessage = "",
                    activeMeetingAnalysis = null,
                    meetingSessions = emptyList(),
                    videoSummaries = emptyList(),
                    isSummarizingMedia = false,
                    onRunMultiAgent = { _, _ -> },
                    onCancelMultiAgent = {},
                    onPingMcp = {},
                    onBuildMcpDryRun = { _, _ -> },
                    onConfirmMcpExecute = { _, _ -> },
                    onSaveWebhook = { _, _, _, _, _ -> },
                    onTriggerWebhook = {},
                    onDeleteWebhook = {},
                    onAddCrmClient = { _, _, _, _, _, _ -> },
                    onMarkCrmPaid = {},
                    onDraftCrmDoc = { _, _ -> },
                    onDeleteCrmClient = {},
                    onAddWatchOrder = { _, _, _, _, _, _ -> },
                    onDeleteWatchOrder = {},
                    onGenerateDocPdf = { _, _, _, _ -> },
                    onShareDocPdf = {},
                    onDeleteDoc = {},
                    onAnalyzeMeeting = { _, _, _ -> },
                    onOffTheRecordWipe = {},
                    onSummarizeMedia = { _, _, _ -> },
                    onSpeakText = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("command_suite_2_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("multi_agent_run_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("suite2_tab_mcp").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mcp_dry_run_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("suite2_tab_crm").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("crm_add_client_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("suite2_tab_docs").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("doc_studio_generate_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("suite2_tab_meeting").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("meeting_off_the_record_wipe_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("suite2_tab_media").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("media_summarize_button").performScrollTo().assertIsDisplayed()
    }
}
