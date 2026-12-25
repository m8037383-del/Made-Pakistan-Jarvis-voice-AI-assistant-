package com.example.ui.components.astra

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import android.net.Uri
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.data.model.AstraLongRunEntity
import com.example.data.model.AstraProjectEntity
import com.example.service.AstraTab
import com.example.service.AttachmentAnalysisResult
import com.example.service.CodeTarget
import com.example.service.DotPreset
import com.example.service.IntelligentUiWidget
import com.example.service.ProjectPreset
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraHubSheet(
    initialTab: AstraTab = AstraTab.DOTS,
    selectedAiModel: String,
    dots: List<AstraDotEntity>,
    dotActivities: List<AstraDotActivityEntity>,
    projects: List<AstraProjectEntity>,
    longRuns: List<AstraLongRunEntity>,
    activeWidget: IntelligentUiWidget?,
    attachmentResult: AttachmentAnalysisResult?,
    coderOutput: String,
    coderTarget: CodeTarget,
    isBusy: Boolean,
    statusMessage: String,
    onSelectModel: (String) -> Unit,
    onCreateDotFromPreset: (DotPreset) -> Unit,
    onCreateCustomDot: (String, String, String, String, String) -> Unit,
    onToggleDotEnabled: (AstraDotEntity, Boolean) -> Unit,
    onRunDotCheckIn: (AstraDotEntity) -> Unit,
    onDeleteDot: (AstraDotEntity) -> Unit,
    onResolveDotActivity: (AstraDotActivityEntity, String) -> Unit,
    onVoiceCallDot: (AstraDotEntity) -> Unit,
    onGenerateWidget: (String) -> Unit,
    onAnalyzeAttachment: (Uri, String?, String) -> Unit,
    onOpenLiveLens: () -> Unit,
    onStartLongRun: (String) -> Unit,
    onPauseLongRun: (AstraLongRunEntity) -> Unit,
    onResumeLongRun: (AstraLongRunEntity) -> Unit,
    onDeleteLongRun: (AstraLongRunEntity) -> Unit,
    onGenerateCode: (String, CodeTarget) -> Unit,
    onCreateProjectFromPreset: (ProjectPreset) -> Unit,
    onCreateCustomProject: (String, String, String, String) -> Unit,
    onActivateProject: (AstraProjectEntity) -> Unit,
    onClearActiveProject: () -> Unit,
    onTogglePinProject: (AstraProjectEntity) -> Unit,
    onDeleteProject: (AstraProjectEntity) -> Unit,
    onSendPromptToChat: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    BackHandler(onBack = onDismiss)

    val activeProject = remember(projects) { projects.firstOrNull { it.isActive } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisDarkNavy,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("astra_hub_sheet")
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("astra_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = JarvisTextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(JarvisPurple.copy(alpha = 0.2f))
                        .border(1.dp, JarvisCyan.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Astra AI",
                        tint = JarvisCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GPT-6.3 ASTRA & DOTS",
                        color = JarvisCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = activeProject?.let { "Project: ${it.title}" }
                            ?: "Model: $selectedAiModel • Powered by Gemini AI",
                        color = JarvisTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Mode Toggle Pills (GPT-6.3 Astra vs GPT-Live-1.2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "GPT-6.3 Astra" to "Reasoning + UI + Code",
                    "GPT-Live-1.2" to "Fast Voice + Lens"
                ).forEach { (modelId, hint) ->
                    val selected = selectedAiModel == modelId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) JarvisCyan.copy(alpha = 0.16f) else JarvisCardBg)
                            .border(
                                width = 1.dp,
                                color = if (selected) JarvisCyan else JarvisCardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectModel(modelId) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag(if (modelId.contains("Live")) "astra_mode_live" else "astra_mode_astra"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column {
                            Text(
                                text = modelId,
                                color = if (selected) JarvisCyan else JarvisTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (selected) "Active • $hint" else hint,
                                color = if (selected) JarvisEmerald else JarvisTextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable 5-Tab Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AstraTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    val tag = when (tab) {
                        AstraTab.DOTS -> "astra_tab_dots"
                        AstraTab.LAB -> "astra_tab_lab"
                        AstraTab.LONG_RUN -> "astra_tab_long_run"
                        AstraTab.CODER -> "astra_tab_coder"
                        AstraTab.PROJECTS -> "astra_tab_projects"
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) JarvisCyan else JarvisCardBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) JarvisCyan else JarvisCardBorder,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) JarvisDarkNavy else JarvisTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (isBusy) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = JarvisCyan,
                    trackColor = JarvisCardBg
                )
            }
            if (statusMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusMessage,
                    color = JarvisEmerald,
                    fontSize = 11.sp,
                    modifier = Modifier.testTag("astra_status_message")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Tab Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    AstraTab.DOTS -> AstraDotsTab(
                        dots = dots,
                        activities = dotActivities,
                        isBusy = isBusy,
                        onCreateFromPreset = onCreateDotFromPreset,
                        onCreateCustomDot = onCreateCustomDot,
                        onToggleEnabled = onToggleDotEnabled,
                        onRunCheckIn = onRunDotCheckIn,
                        onVoiceCallDot = onVoiceCallDot,
                        onDeleteDot = onDeleteDot,
                        onResolveActivity = onResolveDotActivity,
                        onSpeakText = onSpeakText
                    )
                    AstraTab.LAB -> AstraLabAndUiTab(
                        activeWidget = activeWidget,
                        attachmentResult = attachmentResult,
                        isBusy = isBusy,
                        onGenerateWidget = onGenerateWidget,
                        onAnalyzeAttachment = onAnalyzeAttachment,
                        onOpenLiveLens = onOpenLiveLens,
                        onSendPromptToChat = onSendPromptToChat
                    )
                    AstraTab.LONG_RUN -> AstraLongRunTab(
                        longRuns = longRuns,
                        isBusy = isBusy,
                        onStartLongRun = onStartLongRun,
                        onPauseLongRun = onPauseLongRun,
                        onResumeLongRun = onResumeLongRun,
                        onDeleteLongRun = onDeleteLongRun,
                        onSpeakText = onSpeakText
                    )
                    AstraTab.CODER -> AstraCoderTab(
                        coderOutput = coderOutput,
                        coderTarget = coderTarget,
                        isBusy = isBusy,
                        onGenerateCode = onGenerateCode
                    )
                    AstraTab.PROJECTS -> AstraProjectsTab(
                        projects = projects,
                        onCreateFromPreset = onCreateProjectFromPreset,
                        onCreateCustomProject = onCreateCustomProject,
                        onActivateProject = onActivateProject,
                        onClearActiveProject = onClearActiveProject,
                        onTogglePin = onTogglePinProject,
                        onDeleteProject = onDeleteProject
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
