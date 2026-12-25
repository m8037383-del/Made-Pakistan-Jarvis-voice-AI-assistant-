package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsDrawerSheet(
    userDisplayName: String?,
    messageCount: Int,
    isTorchOn: Boolean,
    isTermuxRunning: Boolean,
    isEthicalSecurityOn: Boolean,
    isDefenseLockedByMisuse: Boolean,
    selectedLanguage: String = "auto",
    onDismiss: () -> Unit,
    onOpenAstra: () -> Unit,
    onOpenDeepResearch: () -> Unit,
    onOpenSuperpowers: () -> Unit,
    onOpenSuite2: () -> Unit,
    onOpenProductHunter: () -> Unit,
    onOpenAiCam: () -> Unit,
    onOpenCapCutEditing: () -> Unit,
    onOpenVideoHub: () -> Unit,
    onOpenNetflixHub: () -> Unit,
    onOpenAmoledMap: () -> Unit,
    onOpenAuraControl: () -> Unit,
    onActivateEthicalSecurity: () -> Unit,
    onOpenTermux: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenCommands: () -> Unit,
    onOpenDefaultAssistant: () -> Unit,
    onOpenChatHistory: () -> Unit,
    onOpenPersonalMemory: () -> Unit,
    onOpenAccountLogin: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cs = MaterialTheme.colorScheme
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    val wrapAction: (() -> Unit) -> (() -> Unit) = { action ->
        {
            onDismiss()
            action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface,
        contentColor = cs.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(cs.outlineVariant)
            )
        },
        modifier = Modifier.testTag("tools_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isUrdu -> "ٹولز اور صلاحیتیں"
                            isHindi -> "टूल्स और क्षमताएँ"
                            else -> "Tools & Capabilities"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface
                    )
                    Text(
                        text = when {
                            isUrdu -> "تمام ماڈلز، کیمرہ اور سسٹم ٹولز"
                            isHindi -> "सभी मॉडल, कैमरा और सिस्टम टूल्स"
                            else -> "Models, vision, utilities, and workspace"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("tools_drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close tools menu",
                        tint = cs.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Core AI Group
            DrawerSectionLabel(title = if (isUrdu) "بنیادی AI" else if (isHindi) "कोर AI" else "Core AI")
            DrawerGroupedCard {
                DrawerToolRow(
                    icon = Icons.Default.AutoAwesome,
                    title = "GPT-6.3 Astra & Dots",
                    subtitle = "Personal agents, Intelligent UI, Long-Run & Coder",
                    badge = "New",
                    accentActive = true,
                    testTag = "drawer_tool_astra",
                    onClick = wrapAction(onOpenAstra)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Search,
                    title = "Deep Research",
                    subtitle = "Multi-step synthesis and structured briefs",
                    testTag = "drawer_tool_deep_research",
                    onClick = wrapAction(onOpenDeepResearch)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Bolt,
                    title = "95 AI Superpowers",
                    subtitle = "Full library of specialized workflows",
                    testTag = "drawer_tool_superpowers",
                    onClick = wrapAction(onOpenSuperpowers)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.AutoAwesome,
                    title = "AI Suite 2.0",
                    subtitle = "Productivity, coding, and automation suite",
                    testTag = "drawer_tool_suite2",
                    onClick = wrapAction(onOpenSuite2)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.ShoppingBag,
                    title = "Product Hunter",
                    subtitle = "Compare products, specs, and pricing",
                    testTag = "drawer_tool_product_hunter",
                    onClick = wrapAction(onOpenProductHunter)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Vision & Media Group
            DrawerSectionLabel(title = if (isUrdu) "ویژن اور میڈیا" else if (isHindi) "विज़न और मीडिया" else "Vision & Media")
            DrawerGroupedCard {
                DrawerToolRow(
                    icon = Icons.Default.CameraAlt,
                    title = "Neural Lens",
                    subtitle = "Analyze objects, documents, and scenes",
                    testTag = "drawer_tool_ai_cam",
                    onClick = wrapAction(onOpenAiCam)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.MovieCreation,
                    title = "CapCut AI Studio",
                    subtitle = "AI video, reels, and photo editing guidance",
                    testTag = "drawer_tool_capcut",
                    onClick = wrapAction(onOpenCapCutEditing)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.SmartDisplay,
                    title = "Video Hub",
                    subtitle = "Hands-free video browsing controls",
                    testTag = "drawer_tool_video_hub",
                    onClick = wrapAction(onOpenVideoHub)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Tv,
                    title = "Netflix Hub",
                    subtitle = "Voice-guided entertainment shortcuts",
                    testTag = "drawer_tool_netflix",
                    onClick = wrapAction(onOpenNetflixHub)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // System & Utilities Group
            DrawerSectionLabel(title = if (isUrdu) "سسٹم اور یوٹیلیٹیز" else if (isHindi) "सिस्टम और यूटिलिटीज़" else "System & Utilities")
            DrawerGroupedCard {
                val securitySubtitle = when {
                    isDefenseLockedByMisuse -> "Locked due to misuse protection"
                    isEthicalSecurityOn -> "Authorized defense mode is active"
                    else -> "Ethical defense and website audit tools"
                }
                DrawerToolRow(
                    icon = if (isDefenseLockedByMisuse) Icons.Default.Security else Icons.Default.Shield,
                    title = "Ethical Security",
                    subtitle = securitySubtitle,
                    badge = when {
                        isDefenseLockedByMisuse -> "Locked"
                        isEthicalSecurityOn -> "On"
                        else -> null
                    },
                    isErrorBadge = isDefenseLockedByMisuse,
                    testTag = "drawer_tool_security",
                    onClick = wrapAction(onActivateEthicalSecurity)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Explore,
                    title = "AMOLED Map",
                    subtitle = "Minimal radar and location overview",
                    testTag = "drawer_tool_map",
                    onClick = wrapAction(onOpenAmoledMap)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Tune,
                    title = "Aura & Orb",
                    subtitle = "Subtle orb styling and border preferences",
                    testTag = "drawer_tool_aura",
                    onClick = wrapAction(onOpenAuraControl)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Terminal,
                    title = "Termux Bridge",
                    subtitle = if (isTermuxRunning) "Background session running" else "Local script execution helper",
                    badge = if (isTermuxRunning) "Active" else null,
                    testTag = "drawer_tool_termux",
                    onClick = wrapAction(onOpenTermux)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                    title = "Flashlight",
                    subtitle = if (isTorchOn) "Tap to turn off device torch" else "Tap to turn on device torch",
                    badge = if (isTorchOn) "On" else null,
                    accentActive = isTorchOn,
                    testTag = "drawer_tool_torch",
                    onClick = {
                        onToggleTorch()
                    }
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Bookmark,
                    title = "Notes & Reminders",
                    subtitle = "Saved notes, tasks, and scheduled items",
                    testTag = "drawer_tool_notes",
                    onClick = wrapAction(onOpenNotes)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Code,
                    title = "Custom Commands",
                    subtitle = "Personalized voice triggers and shortcuts",
                    testTag = "drawer_tool_commands",
                    onClick = wrapAction(onOpenCommands)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.PowerSettingsNew,
                    title = "Default Assistant Setup",
                    subtitle = "Configure quick-launch assistant access",
                    testTag = "drawer_tool_power_agent",
                    onClick = wrapAction(onOpenDefaultAssistant)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Account & History Group
            DrawerSectionLabel(title = if (isUrdu) "اکاؤنٹ اور ہسٹری" else if (isHindi) "अकाउंट और हिस्ट्री" else "Account & History")
            DrawerGroupedCard {
                DrawerToolRow(
                    icon = Icons.Default.History,
                    title = "Chat History",
                    subtitle = if (messageCount > 0) "$messageCount saved messages" else "Browse past conversations",
                    testTag = "drawer_tool_history",
                    onClick = wrapAction(onOpenChatHistory)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Psychology,
                    title = "Memory & Core",
                    subtitle = "Manage personal preferences and context",
                    testTag = "drawer_tool_memory",
                    onClick = wrapAction(onOpenPersonalMemory)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.AccountCircle,
                    title = userDisplayName?.trim()?.takeIf { it.isNotBlank() } ?: "Preview Mode",
                    subtitle = "Account profile and session options",
                    testTag = "drawer_tool_account",
                    onClick = wrapAction(onOpenAccountLogin)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Feedback,
                    title = "Feedback",
                    subtitle = "Share notes or report an issue",
                    testTag = "drawer_tool_feedback",
                    onClick = wrapAction(onOpenFeedback)
                )
                DrawerHairlineDivider()
                DrawerToolRow(
                    icon = Icons.Default.Settings,
                    title = "Settings",
                    subtitle = "Voice, noise isolation, theme, and models",
                    testTag = "drawer_tool_settings",
                    onClick = wrapAction(onOpenSettings)
                )
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
}

@Composable
private fun DrawerGroupedCard(content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceVariant.copy(alpha = 0.62f),
        border = BorderStroke(0.85.dp, cs.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun DrawerHairlineDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp, end = 14.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )
}

@Composable
private fun DrawerToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    badge: String? = null,
    accentActive: Boolean = false,
    isErrorBadge: Boolean = false,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val iconTint = when {
        isErrorBadge -> cs.error
        accentActive -> cs.primary
        else -> cs.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                Spacer(modifier = Modifier.width(8.dp))
                val badgeBg = if (isErrorBadge) cs.errorContainer else cs.primaryContainer
                val badgeFg = if (isErrorBadge) cs.onErrorContainer else cs.onPrimaryContainer
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = badgeFg
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = cs.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
