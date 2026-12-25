package com.example.ui.components.suite

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrmClientEntity
import com.example.data.model.McpAuditLogEntity
import com.example.data.model.MeetingSessionEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.StudioDocumentEntity
import com.example.data.model.VideoSummaryEntity
import com.example.data.model.WebhookExecutionEntity
import com.example.data.model.WebhookWorkflowEntity
import com.example.service.McpBridgeEngine
import com.example.service.McpConnectorSpec
import com.example.service.McpDryRunPreview
import com.example.service.McpPingResult
import com.example.service.MeetingAnalysisResult
import com.example.service.MultiAgentRunState
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

enum class Suite2Tab(val label: String) {
    AGENTS("Agents"),
    MCP("MCP"),
    WEBHOOKS("Webhooks"),
    CRM("CRM"),
    COMMERCE("Orders"),
    DOCS("Doc Studio"),
    MEETING("Meeting"),
    MEDIA("Video/Pod")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandSuite2Sheet(
    initialTab: Suite2Tab = Suite2Tab.AGENTS,
    multiAgentState: MultiAgentRunState,
    mcpPingResult: McpPingResult?,
    mcpDryRunPreview: McpDryRunPreview?,
    mcpAuditLogs: List<McpAuditLogEntity>,
    webhookWorkflows: List<WebhookWorkflowEntity>,
    webhookExecutions: List<WebhookExecutionEntity>,
    crmClients: List<CrmClientEntity>,
    crmDraftOutput: String,
    priceWatchOrders: List<PriceWatchOrderEntity>,
    studioDocuments: List<StudioDocumentEntity>,
    isGeneratingDoc: Boolean,
    docStatusMessage: String,
    activeMeetingAnalysis: MeetingAnalysisResult?,
    meetingSessions: List<MeetingSessionEntity>,
    videoSummaries: List<VideoSummaryEntity>,
    isSummarizingMedia: Boolean,
    onRunMultiAgent: (String, Boolean) -> Unit,
    onCancelMultiAgent: () -> Unit,
    onPingMcp: (McpConnectorSpec) -> Unit,
    onBuildMcpDryRun: (McpConnectorSpec, String) -> Unit,
    onConfirmMcpExecute: (McpConnectorSpec, McpDryRunPreview) -> Unit,
    onSaveWebhook: (String, String, String, String, String) -> Unit,
    onTriggerWebhook: (WebhookWorkflowEntity) -> Unit,
    onDeleteWebhook: (WebhookWorkflowEntity) -> Unit,
    onAddCrmClient: (String, String, Double, String, String, Int) -> Unit,
    onMarkCrmPaid: (CrmClientEntity) -> Unit,
    onDraftCrmDoc: (CrmClientEntity, String) -> Unit,
    onDeleteCrmClient: (CrmClientEntity) -> Unit,
    onAddWatchOrder: (String, String, Double, Double, String, Int) -> Unit,
    onDeleteWatchOrder: (PriceWatchOrderEntity) -> Unit,
    onGenerateDocPdf: (String, String, String, String) -> Unit,
    onShareDocPdf: (StudioDocumentEntity) -> Unit,
    onDeleteDoc: (StudioDocumentEntity) -> Unit,
    onAnalyzeMeeting: (String, String, Boolean) -> Unit,
    onOffTheRecordWipe: () -> Unit,
    onSummarizeMedia: (String, String, Boolean) -> Unit,
    onSpeakText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedMcpConnector by remember { mutableStateOf(McpBridgeEngine.BUILTIN_CONNECTORS.first()) }

    BackHandler { onDismiss() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("command_suite_2_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(JarvisCyan.copy(alpha = 0.15f))
                        .border(1.dp, JarvisCyan.copy(alpha = 0.45f), CircleShape)
                        .testTag("suite2_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI WORKSTATION SUITE 2.0",
                        color = JarvisCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Agents • MCP • Webhooks • CRM • Commerce • Docs • Meeting • Media",
                        color = JarvisTextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Suite2Tab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) JarvisCyan.copy(alpha = 0.22f) else JarvisCardBg)
                            .border(1.dp, if (selected) JarvisCyan else JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable { activeTab = tab }
                            .padding(horizontal = 11.dp, vertical = 8.dp)
                            .testTag("suite2_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            color = if (selected) JarvisCyan else JarvisTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                when (activeTab) {
                    Suite2Tab.AGENTS -> MultiAgentOrchestrationTab(
                        runState = multiAgentState,
                        onRunObjective = onRunMultiAgent,
                        onCancelRun = onCancelMultiAgent,
                        onSpeakSynthesis = onSpeakText
                    )
                    Suite2Tab.MCP -> McpBridgeTab(
                        selectedConnector = selectedMcpConnector,
                        lastPing = mcpPingResult,
                        dryRunPreview = mcpDryRunPreview,
                        auditLogs = mcpAuditLogs,
                        onSelectConnector = { selectedMcpConnector = it },
                        onPingConnector = onPingMcp,
                        onBuildDryRun = onBuildMcpDryRun,
                        onConfirmExecute = onConfirmMcpExecute
                    )
                    Suite2Tab.WEBHOOKS -> WebhooksAutomationTab(
                        workflows = webhookWorkflows,
                        executions = webhookExecutions,
                        onSaveWorkflow = onSaveWebhook,
                        onTriggerWorkflow = onTriggerWebhook,
                        onDeleteWorkflow = onDeleteWebhook
                    )
                    Suite2Tab.CRM -> FreelanceCrmTab(
                        clients = crmClients,
                        draftOutput = crmDraftOutput,
                        onAddClient = onAddCrmClient,
                        onMarkPaid = onMarkCrmPaid,
                        onDraftDocument = onDraftCrmDoc,
                        onDeleteClient = onDeleteCrmClient
                    )
                    Suite2Tab.COMMERCE -> CommercePriceWatchTab(
                        items = priceWatchOrders,
                        onAddWatchOrder = onAddWatchOrder,
                        onDeleteItem = onDeleteWatchOrder
                    )
                    Suite2Tab.DOCS -> DocumentStudioTab(
                        documents = studioDocuments,
                        isGenerating = isGeneratingDoc,
                        lastStatusMessage = docStatusMessage,
                        onGeneratePdfDocument = onGenerateDocPdf,
                        onShareDocumentPdf = onShareDocPdf,
                        onDeleteDocument = onDeleteDoc
                    )
                    Suite2Tab.MEETING -> MeetingCopilotTab(
                        activeAnalysis = activeMeetingAnalysis,
                        savedSessions = meetingSessions,
                        onAnalyzeTranscript = onAnalyzeMeeting,
                        onOffTheRecordWipe = onOffTheRecordWipe,
                        onSpeakRecap = onSpeakText
                    )
                    Suite2Tab.MEDIA -> VideoPodcastDeepDiveTab(
                        summaries = videoSummaries,
                        isSummarizing = isSummarizingMedia,
                        onSummarizeUrl = onSummarizeMedia
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
