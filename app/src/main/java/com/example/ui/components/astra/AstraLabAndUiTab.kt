package com.example.ui.components.astra

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.service.AttachmentAnalysisResult
import com.example.service.IntelligentUiWidget
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary
import java.util.Locale
import kotlin.math.max
import kotlin.math.pow

@Composable
fun AstraLabAndUiTab(
    activeWidget: IntelligentUiWidget?,
    attachmentResult: AttachmentAnalysisResult?,
    isBusy: Boolean,
    onGenerateWidget: (String) -> Unit,
    onAnalyzeAttachment: (Uri, String?, String) -> Unit,
    onOpenLiveLens: () -> Unit,
    onSendPromptToChat: (String) -> Unit
) {
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMime by remember { mutableStateOf<String?>(null) }
    var attachmentQuestion by remember { mutableStateOf("") }
    var widgetPrompt by remember { mutableStateOf("") }

    // Zero-permission Photo/Video picker (Play Policy compliant)
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedMime = null
            onAnalyzeAttachment(uri, null, attachmentQuestion)
        }
    }

    // Zero-permission Document / Audio picker
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedMime = null
            onAnalyzeAttachment(uri, null, attachmentQuestion)
        }
    }

    // Native Multimodal Lab Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Native Multimodal Lab (Photo • Video • Audio • Docs)",
            color = JarvisCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = "GPT-6.3 Astra style zero-permission picker: analyze images, video/audio clips, CSV, JSON, Markdown, or open Live Lens camera guidance.",
            color = JarvisTextSecondary,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
        OutlinedTextField(
            value = attachmentQuestion,
            onValueChange = { attachmentQuestion = it },
            label = { Text("Ask about this file (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("astra_lab_question_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            )
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisDarkNavy),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("astra_pick_media_btn")
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Photo/Video", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { docPicker.launch("*/*") },
                enabled = !isBusy,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("astra_pick_doc_btn")
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Audio/Doc", color = JarvisCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(
            onClick = onOpenLiveLens,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("astra_open_live_lens_btn")
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = JarvisEmerald, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open GPT-Live-1.2 Camera Lens", color = JarvisEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        if (selectedUri != null && attachmentResult != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, JarvisEmerald.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "${attachmentResult.modalityLabel} • ${attachmentResult.fileName}",
                    color = JarvisEmerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(attachmentResult.summary, color = JarvisTextPrimary, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { onAnalyzeAttachment(selectedUri!!, selectedMime, attachmentQuestion) },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Re-analyze with new question", color = JarvisCyan, fontSize = 11.sp)
                }
            }
        }
    }

    // Intelligent UI Generator Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Intelligent UI (Interactive Mobile Widgets)",
            color = JarvisPurple,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = "Turn any question into live sliders, checklists, comparison tables, or charts instead of plain text walls.",
            color = JarvisTextSecondary,
            fontSize = 11.sp
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Loan EMI calc", "Savings plan", "Compare plans", "Daily checklist").forEach { chip ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            widgetPrompt = chip
                            onGenerateWidget(chip)
                        }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(chip, color = JarvisTextPrimary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                }
            }
        }
        OutlinedTextField(
            value = widgetPrompt,
            onValueChange = { widgetPrompt = it },
            label = { Text("Describe calculator, table, chart, or checklist") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("intelligent_ui_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            )
        )
        Button(
            onClick = { onGenerateWidget(widgetPrompt.ifBlank { "Budget savings calculator" }) },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generate_intelligent_ui_btn")
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Generate Interactive Widget", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }

    if (activeWidget != null) {
        IntelligentUiWidgetView(widget = activeWidget, onSendPromptToChat = onSendPromptToChat)
    }
}

@Composable
fun IntelligentUiWidgetView(
    widget: IntelligentUiWidget,
    onSendPromptToChat: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(JarvisCardBg)
            .border(1.dp, JarvisCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("intelligent_ui_widget_view"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(widget.title, color = JarvisCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        if (widget.subtitle.isNotBlank()) {
            Text(widget.subtitle, color = JarvisTextSecondary, fontSize = 11.sp)
        }

        when (widget) {
            is IntelligentUiWidget.SliderCalc -> {
                var pVal by remember(widget) { mutableFloatStateOf(widget.primaryDefault.coerceIn(widget.primaryMin, widget.primaryMax)) }
                var sVal by remember(widget) { mutableFloatStateOf(widget.secondaryDefault.coerceIn(widget.secondaryMin, widget.secondaryMax)) }

                val computed = remember(pVal, sVal, widget.formula) {
                    when (widget.formula.uppercase(Locale.ROOT)) {
                        "LOAN_MONTHLY" -> {
                            val r = 0.10 / 12.0
                            val n = max(1.0, sVal.toDouble())
                            pVal.toDouble() * (r * (1 + r).pow(n)) / ((1 + r).pow(n) - 1)
                        }
                        "PERCENT" -> pVal.toDouble() * (sVal.toDouble() / 100.0)
                        else -> pVal.toDouble() * sVal.toDouble()
                    }
                }

                Text(
                    "${widget.primaryLabel}: ${widget.primaryUnit}${String.format(Locale.US, "%.0f", pVal)}",
                    color = JarvisTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = pVal,
                    onValueChange = { pVal = it },
                    valueRange = widget.primaryMin..widget.primaryMax,
                    colors = SliderDefaults.colors(thumbColor = JarvisCyan, activeTrackColor = JarvisCyan)
                )
                Text(
                    "${widget.secondaryLabel}: ${String.format(Locale.US, "%.0f", sVal)} ${widget.secondaryUnit}",
                    color = JarvisTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = sVal,
                    onValueChange = { sVal = it },
                    valueRange = widget.secondaryMin..widget.secondaryMax,
                    colors = SliderDefaults.colors(thumbColor = JarvisEmerald, activeTrackColor = JarvisEmerald)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(JarvisDarkNavy)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${widget.resultLabel}: ${widget.resultUnit}${String.format(Locale.US, "%.2f", computed)}",
                        color = JarvisEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            is IntelligentUiWidget.Checklist -> {
                val checkedState = remember(widget) { mutableStateMapOf<Int, Boolean>() }
                widget.items.forEachIndexed { idx, item ->
                    val checked = checkedState[idx] == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { checkedState[idx] = !checked }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { checkedState[idx] = it },
                            colors = CheckboxDefaults.colors(checkedColor = JarvisEmerald)
                        )
                        Text(item, color = if (checked) JarvisTextSecondary else JarvisTextPrimary, fontSize = 12.sp)
                    }
                }
            }

            is IntelligentUiWidget.ComparisonTable -> {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(JarvisCyan.copy(alpha = 0.16f))
                            .padding(8.dp)
                    ) {
                        widget.headers.forEach { hdr ->
                            Text(hdr, color = JarvisCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                    }
                    widget.rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(JarvisDarkNavy)
                                .padding(8.dp)
                        ) {
                            row.forEach { cell ->
                                Text(cell, color = JarvisTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            is IntelligentUiWidget.BarChart -> {
                val maxVal = remember(widget) { max(1f, widget.bars.maxOfOrNull { it.second } ?: 1f) }
                widget.bars.forEach { (label, value) ->
                    val frac = (value / maxVal).coerceIn(0.04f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, color = JarvisTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${value.toInt()}${widget.unit}", color = JarvisCyan, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(JarvisDarkNavy)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(JarvisCyan)
                            )
                        }
                    }
                }
            }

            is IntelligentUiWidget.QuickActions -> {
                widget.actions.forEach { (label, prompt) ->
                    OutlinedButton(
                        onClick = { onSendPromptToChat(prompt) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(label, color = JarvisCyan, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
