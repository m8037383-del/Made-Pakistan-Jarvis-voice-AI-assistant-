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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.model.AstraProjectEntity
import com.example.service.AstraEngine
import com.example.service.ProjectPreset
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@Composable
fun AstraProjectsTab(
    projects: List<AstraProjectEntity>,
    onCreateFromPreset: (ProjectPreset) -> Unit,
    onCreateCustomProject: (String, String, String, String) -> Unit,
    onActivateProject: (AstraProjectEntity) -> Unit,
    onClearActiveProject: () -> Unit,
    onTogglePin: (AstraProjectEntity) -> Unit,
    onDeleteProject: (AstraProjectEntity) -> Unit
) {
    var showCreator by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var referenceNotes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Projects Workspace (Context Memory)",
            color = JarvisCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = "Bundle custom instructions and reference notes per workflow. The ACTIVE project is automatically injected into JARVIS voice & chat.",
            color = JarvisTextSecondary,
            fontSize = 11.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AstraEngine.projectPresets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onCreateFromPreset(preset) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("project_preset_${preset.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ ${preset.title}", color = JarvisTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        OutlinedButton(
            onClick = { showCreator = !showCreator },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("toggle_project_creator_btn")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (showCreator) "Hide Custom Project" else "New Custom Project", color = JarvisCyan, fontSize = 12.sp)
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Project Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("project_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Short Scope / Description") },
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
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Custom Instructions for AI") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            OutlinedTextField(
                value = referenceNotes,
                onValueChange = { referenceNotes = it },
                label = { Text("Reference Notes / Facts") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary
                )
            )
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreateCustomProject(title.trim(), desc.trim(), instructions.trim(), referenceNotes.trim())
                        title = ""
                        desc = ""
                        instructions = ""
                        referenceNotes = ""
                        showCreator = false
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_project_btn")
            ) {
                Text("Save & Activate Project", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (projects.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No Projects yet. Tap a template above to create your first workspace.", color = JarvisTextSecondary, fontSize = 12.sp)
        }
    } else {
        projects.forEach { project ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(JarvisCardBg)
                    .border(
                        width = if (project.isActive) 1.5.dp else 1.dp,
                        color = if (project.isActive) JarvisEmerald else JarvisCardBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(project.title, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (project.isActive) {
                            Text("ACTIVE IN CHAT & VOICE", color = JarvisEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(onClick = { onTogglePin(project) }) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin project",
                            tint = if (project.isPinned) JarvisGold else JarvisTextDim
                        )
                    }
                    IconButton(onClick = { onDeleteProject(project) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete project", tint = JarvisTextDim)
                    }
                }
                if (project.description.isNotBlank()) {
                    Text(project.description, color = JarvisTextSecondary, fontSize = 11.sp)
                }
                if (project.customInstructions.isNotBlank()) {
                    Text("Instructions: ${project.customInstructions}", color = JarvisCyan, fontSize = 10.sp, maxLines = 3)
                }
                if (project.referenceNotes.isNotBlank()) {
                    Text("Notes: ${project.referenceNotes}", color = JarvisTextDim, fontSize = 10.sp, maxLines = 2)
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (project.isActive) {
                    OutlinedButton(
                        onClick = onClearActiveProject,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = JarvisEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Active (Tap to Detach)", color = JarvisEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { onActivateProject(project) },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("activate_project_btn_${project.id}")
                    ) {
                        Text("Set Active Workspace", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
