package com.example.ui.components.astra

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AstraLongRunEntity
import com.example.service.AstraEngine
import com.example.service.CodeTarget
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
fun AstraLongRunTab(
    longRuns: List<AstraLongRunEntity>,
    isBusy: Boolean,
    onStartLongRun: (String) -> Unit,
    onPauseLongRun: (AstraLongRunEntity) -> Unit,
    onResumeLongRun: (AstraLongRunEntity) -> Unit,
    onDeleteLongRun: (AstraLongRunEntity) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var goalInput by remember { mutableStateOf("") }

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
            text = "GPT-6.3 Astra Long-Run Mode",
            color = JarvisCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = "Autonomous 5-stage reasoning loop persisted locally. Pause, resume, or inspect every milestone across sessions.",
            color = JarvisTextSecondary,
            fontSize = 11.sp
        )
        OutlinedTextField(
            value = goalInput,
            onValueChange = { goalInput = it },
            label = { Text("Enter a multi-step goal") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("long_run_goal_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            )
        )
        Button(
            onClick = {
                if (goalInput.isNotBlank()) {
                    onStartLongRun(goalInput.trim())
                    goalInput = ""
                }
            },
            enabled = goalInput.isNotBlank() && !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("start_long_run_btn")
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Start Long-Run", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }

    if (longRuns.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCardBorder, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No Long-Run tasks yet. Launch one above.", color = JarvisTextSecondary, fontSize = 12.sp)
        }
    } else {
        longRuns.forEach { run ->
            val statusColor = when (run.status) {
                "COMPLETED" -> JarvisEmerald
                "RUNNING" -> JarvisCyan
                "PAUSED" -> JarvisGold
                else -> JarvisTextSecondary
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(run.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "${run.currentStep}/${run.totalSteps} • ${run.progressPercent}%",
                        color = JarvisTextDim,
                        fontSize = 10.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSpeakText(run.finalOutput.ifBlank { run.stepsLog.ifBlank { run.goal } }) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak progress", tint = JarvisCyan, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDeleteLongRun(run) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Long-Run", tint = JarvisTextDim, modifier = Modifier.size(18.dp))
                    }
                }
                Text(run.goal, color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                LinearProgressIndicator(
                    progress = { (run.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = statusColor,
                    trackColor = JarvisDarkNavy
                )
                if (run.stepsLog.isNotBlank()) {
                    Text(
                        text = run.stepsLog,
                        color = JarvisTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (run.status == "RUNNING") {
                        OutlinedButton(
                            onClick = { onPauseLongRun(run) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = null, tint = JarvisGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pause", color = JarvisGold, fontSize = 11.sp)
                        }
                    } else if (run.status == "PAUSED" || run.status == "IDLE") {
                        Button(
                            onClick = { onResumeLongRun(run) },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisEmerald, contentColor = JarvisDarkNavy),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resume", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AstraCoderTab(
    coderOutput: String,
    coderTarget: CodeTarget,
    isBusy: Boolean,
    onGenerateCode: (String, CodeTarget) -> Unit
) {
    var selectedTarget by remember(coderTarget) { mutableStateOf(coderTarget) }
    var promptInput by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(true) }
    val clipboard = LocalClipboardManager.current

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
            text = "Astra Agentic Coder & Live Mobile Preview",
            color = JarvisCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CodeTarget.entries.forEach { target ->
                val active = selectedTarget == target
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) JarvisCyan.copy(alpha = 0.2f) else JarvisDarkNavy)
                        .border(1.dp, if (active) JarvisCyan else JarvisCardBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedTarget = target }
                        .padding(4.dp)
                        .testTag("coder_target_${target.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(target.label, color = if (active) JarvisCyan else JarvisTextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        OutlinedTextField(
            value = promptInput,
            onValueChange = { promptInput = it },
            label = { Text("Describe app, SVG graphic, Compose UI, or Python script") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("coder_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            )
        )
        Button(
            onClick = { onGenerateCode(promptInput.ifBlank { "Minimal dark countdown timer" }, selectedTarget) },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coder_generate_btn")
        ) {
            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Generate ${selectedTarget.label}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }

    if (coderOutput.isNotBlank()) {
        val canPreview = coderTarget == CodeTarget.HTML_APP || coderTarget == CodeTarget.SVG_ART
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("OUTPUT (.${coderTarget.extension})", color = JarvisEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (canPreview) {
                    IconButton(onClick = { showPreview = !showPreview }) {
                        Icon(Icons.Default.Visibility, contentDescription = "Toggle preview", tint = JarvisCyan)
                    }
                }
                IconButton(onClick = { clipboard.setText(AnnotatedString(coderOutput)) }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = JarvisCyan)
                }
            }

            if (canPreview && showPreview) {
                val htmlPayload = remember(coderOutput, coderTarget) {
                    AstraEngine.preparePreviewHtml(coderOutput, coderTarget)
                }
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = coderTarget == CodeTarget.HTML_APP
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.domStorageEnabled = false
                            setBackgroundColor(android.graphics.Color.parseColor("#070E1A"))
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(null, htmlPayload, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisDarkNavy)
                    .padding(10.dp)
            ) {
                Text(
                    text = coderOutput.take(2000),
                    color = JarvisTextPrimary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
