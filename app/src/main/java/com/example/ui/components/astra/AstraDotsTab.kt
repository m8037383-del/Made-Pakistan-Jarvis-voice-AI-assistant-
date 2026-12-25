package com.example.ui.components.astra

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.service.AstraEngine
import com.example.service.DotPreset
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun AstraDotsTab(
    dots: List<AstraDotEntity>,
    activities: List<AstraDotActivityEntity>,
    isBusy: Boolean,
    onCreateFromPreset: (DotPreset) -> Unit,
    onCreateCustomDot: (String, String, String, String, String) -> Unit,
    onToggleEnabled: (AstraDotEntity, Boolean) -> Unit,
    onRunCheckIn: (AstraDotEntity) -> Unit,
    onVoiceCallDot: (AstraDotEntity) -> Unit,
    onDeleteDot: (AstraDotEntity) -> Unit,
    onResolveActivity: (AstraDotActivityEntity, String) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var showCreator by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customRole by remember { mutableStateOf("PERSONAL DOT") }
    var customGoal by remember { mutableStateOf("") }
    var customMode by remember { mutableStateOf("CHECK_IN") }

    // Overview Banner
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Personal AI Dots (Proactive Mobile Agents)",
            color = JarvisCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Inspired by ChatGPT Dots: create goal-driven agents that inspect your local Notes, Reminders, Price Watch, and CRM, then ask for approval before acting.",
            color = JarvisTextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "1-Tap Dot Templates",
            color = JarvisTextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AstraEngine.dotPresets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onCreateFromPreset(preset) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("dot_preset_${preset.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${preset.emoji} + ${preset.name}",
                        color = JarvisTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = { showCreator = !showCreator },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("toggle_dot_creator_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (showCreator) "Hide Custom Dot Builder" else "Create Custom Dot",
                color = JarvisCyan,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }

    if (showCreator) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Custom Dot", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Dot Name (e.g. Budget Guardian)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_dot_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            OutlinedTextField(
                value = customRole,
                onValueChange = { customRole = it },
                label = { Text("Role Badge") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            OutlinedTextField(
                value = customGoal,
                onValueChange = { customGoal = it },
                label = { Text("What should this Dot watch or manage?") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("custom_dot_goal_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("CHECK_IN" to "Ask Approval", "AUTO_LOCAL" to "Auto Alert").forEach { (mode, lbl) ->
                    val selected = customMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) JarvisCyan.copy(alpha = 0.2f) else JarvisDarkNavy)
                            .border(1.dp, if (selected) JarvisCyan else JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable { customMode = mode },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = if (selected) JarvisCyan else JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Button(
                onClick = {
                    if (customName.isNotBlank() && customGoal.isNotBlank()) {
                        onCreateCustomDot(customName.trim(), customRole.trim(), customGoal.trim(), customMode, "NOTES,REMINDERS,PRICE_WATCH,CRM")
                        customName = ""
                        customGoal = ""
                        showCreator = false
                    }
                },
                enabled = customName.isNotBlank() && customGoal.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_custom_dot_button")
            ) {
                Text("Save Dot", fontWeight = FontWeight.Bold)
            }
        }
    }

    // Active Dots List
    if (dots.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No Dots yet. Tap any template above or create your own personal AI assistant.",
                color = JarvisTextSecondary,
                fontSize = 12.sp
            )
        }
    } else {
        dots.forEach { dot ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, if (dot.isEnabled) JarvisCyan.copy(alpha = 0.4f) else JarvisCardBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .testTag("dot_card_${dot.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(dot.emoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dot.name, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "${dot.roleBadge} • ${dot.autonomyMode.replace("_", " ")} • ${dot.scheduleLabel}",
                            color = JarvisCyan,
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = dot.isEnabled,
                        onCheckedChange = { onToggleEnabled(dot, it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = JarvisCyan.copy(alpha = 0.5f), checkedThumbColor = JarvisCyan)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(dot.goal, color = JarvisTextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
                if (dot.lastSummary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Last Check-In: ${dot.lastSummary}",
                        color = JarvisEmerald,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onRunCheckIn(dot) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dot_checkin_btn_${dot.id}")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Check-In", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onVoiceCallDot(dot) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dot_voice_btn_${dot.id}")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = JarvisEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Voice Call", color = JarvisEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onDeleteDot(dot) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Dot", tint = JarvisTextDim)
                    }
                }
            }
        }
    }

    // Approval & Activity Inbox
    val openItems = remember(activities) { activities.filter { it.status == "OPEN" } }
    if (openItems.isNotEmpty()) {
        Text(
            text = "APPROVAL & CHECK-IN INBOX (${openItems.size})",
            color = JarvisGold,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        openItems.take(8).forEach { act ->
            val accent = when (act.kind) {
                "APPROVAL_NEEDED" -> JarvisGold
                "ALERT" -> JarvisCrimson
                "COMPLETED" -> JarvisEmerald
                else -> JarvisCyan
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(act.kind.replace("_", " "), color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("• ${act.dotName}", color = JarvisTextDim, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onSpeakText("${act.title}. ${act.detail}") }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read aloud", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                    }
                }
                Text(act.title, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(act.detail, color = JarvisTextSecondary, fontSize = 11.sp)
                if (act.suggestedAction.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Next: ${act.suggestedAction}", color = JarvisCyan, fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onResolveActivity(act, "APPROVED") },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisEmerald, contentColor = JarvisDarkNavy),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onResolveActivity(act, "DISMISSED") },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = JarvisTextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dismiss", color = JarvisTextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
