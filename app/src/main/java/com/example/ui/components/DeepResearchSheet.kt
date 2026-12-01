package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.DeepResearchSource
import com.example.service.DeepResearchStyle
import com.example.service.DeepResearchTurn
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepResearchSheet(
    initialQuery: String,
    isResearching: Boolean,
    researchStep: Int,
    researchResult: String?,
    sources: List<DeepResearchSource>,
    errorMessage: String?,
    selectedLanguage: String,
    selectedStyle: String = DeepResearchStyle.COMPREHENSIVE.id,
    researchIteration: Int = 0,
    researchHistory: List<DeepResearchTurn> = emptyList(),
    selectedAiModel: String = "Gemini 3.8 Flash",
    onStyleSelected: (String) -> Unit = {},
    onStartResearch: (String) -> Unit,
    onReResearchWithDirection: (String, String) -> Unit = { _, _ -> },
    onSelectHistoryTurn: (DeepResearchTurn) -> Unit = {},
    onClearSession: () -> Unit = {},
    onSpeakSummary: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val isUrdu = selectedLanguage.startsWith("ur") || selectedLanguage.startsWith("pa")
    val isHindi = selectedLanguage.startsWith("hi")

    var query by remember { mutableStateOf(initialQuery) }
    var followUpDirection by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(initialQuery) {
        if (initialQuery != query) {
            query = initialQuery
        }
    }

    val presetTopics = remember(selectedLanguage) {
        when {
            isUrdu -> listOf(
                "AI Jobs & Freelancing Skills 2026",
                "Quantum Computing explained simply",
                "YouTube & TikTok AI Automation Business",
                "SpaceX Starship & Mars Missions",
                "Renewable Energy & Solar Tech"
            )
            isHindi -> listOf(
                "AI Jobs और नए करियर अवसर 2026",
                "ISRO और स्पेस मिशन की नई उपलब्धियां",
                "Quantum Computing और Semiconductor Tech",
                "Online AI Business और Automation आइडियाज़",
                "Clean Energy और Solid-State Batteries"
            )
            else -> listOf(
                "AI Careers & High-Income Skills 2026",
                "Quantum Computing Real-World Uses",
                "AI Automation & SaaS Startup Ideas",
                "Space Exploration & Mars Missions",
                "Solid-State Batteries & Clean Energy"
            )
        }
    }

    val quickFollowUpAngles = remember(selectedLanguage) {
        when {
            isUrdu -> listOf(
                "بالکل نئے زاویے سے الگ تحقیق کرو",
                "عملی مثالیں اور روڈ میپ بتاؤ",
                "آسان الفاظ میں نئے سرے سے سمجھاؤ",
                "بزنس اور کمائی کے نئے طریقے بتاؤ"
            )
            isHindi -> listOf(
                "बिल्कुल नए नज़रिए से अलग रिसर्च करो",
                "रियल उदाहरण और स्टेप-बाय-स्टेप प्लान दो",
                "आसान भाषा में नए तरीके से समझाओ",
                "जॉब, बिज़नेस और कमाई का एंगल बताओ"
            )
            else -> listOf(
                "Give a completely fresh angle (no repeats)",
                "Real-world examples & step-by-step plan",
                "Explain simpler with practical analogies",
                "Job, career & business opportunities"
            )
        }
    }

    fun triggerSearch(targetQuery: String) {
        val clean = targetQuery.trim()
        if (clean.isBlank() || isResearching) return
        query = clean
        copiedNotice = false
        keyboardController?.hide()
        onStartResearch(clean)
    }

    fun triggerFollowUp(direction: String, styleId: String = selectedStyle) {
        val cleanDirection = direction.trim()
        if (isResearching) return
        copiedNotice = false
        keyboardController?.hide()
        if (query.isBlank() && cleanDirection.isNotBlank()) {
            query = cleanDirection
            onStartResearch(cleanDirection)
        } else {
            onReResearchWithDirection(
                cleanDirection.ifBlank {
                    "Provide a completely fresh, deeper perspective with different examples and zero repetition."
                },
                styleId
            )
            followUpDirection = ""
        }
    }

    BackHandler { onDismiss() }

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
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState())
                .testTag("deep_research_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(JarvisCyan.copy(alpha = 0.2f))
                            .border(1.dp, JarvisCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Research",
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "JARVIS DEEP RESEARCH",
                            color = JarvisTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = when {
                                isUrdu -> "$selectedAiModel • ہر سوال پر الگ اور نئی تحقیق (بغیر گوگل)"
                                isHindi -> "$selectedAiModel • हर बार नई और अलग रिसर्च (बिना Google)"
                                else -> "$selectedAiModel • Direct Multi-Angle AI Research (No Google)"
                            },
                            color = JarvisCyan,
                            fontSize = 10.5.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (researchResult != null || researchHistory.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                query = ""
                                followUpDirection = ""
                                copiedNotice = false
                                onClearSession()
                            },
                            enabled = !isResearching,
                            modifier = Modifier.testTag("deep_research_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "New Research Session",
                                tint = JarvisGold
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("deep_research_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = JarvisTextDim
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Query Input
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = {
                    Text(
                        text = when {
                            isUrdu -> "کس موضوع یا سوال پر جیمنی فلیش سے تحقیق کرنی ہے؟"
                            isHindi -> "किस विषय या सवाल पर Gemini Flash से रिसर्च करनी है?"
                            else -> "Enter any topic or question for Gemini Flash Research"
                        },
                        color = JarvisTextSecondary,
                        fontSize = 12.sp
                    )
                },
                placeholder = {
                    Text(
                        text = when {
                            isUrdu -> "مثال: AI Jobs, Quantum Tech, New Business Ideas..."
                            isHindi -> "उदाहरण: नए AI जॉब्स, ISRO, Quantum Computing..."
                            else -> "e.g. AI Jobs 2026, Quantum Tech, Business Plan..."
                        },
                        color = JarvisTextDim,
                        fontSize = 12.sp
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { triggerSearch(query) },
                        enabled = !isResearching && query.isNotBlank(),
                        modifier = Modifier.testTag("deep_research_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Search",
                            tint = if (isResearching || query.isBlank()) JarvisTextDim else JarvisCyan
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deep_research_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisCardBorder,
                    focusedTextColor = JarvisTextPrimary,
                    unfocusedTextColor = JarvisTextPrimary,
                    cursorColor = JarvisCyan
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerSearch(query) })
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Research Mode / Angle Selector
            Text(
                text = when {
                    isUrdu -> "ریسرچ کا انداز (ہر موڈ الگ تجزیہ دے گا):"
                    isHindi -> "रिसर्च स्टाइल चुनें (हर मोड अलग जवाब देगा):"
                    else -> "RESEARCH FOCUS & ANGLE"
                },
                color = JarvisTextDim,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("deep_research_style_selector"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeepResearchStyle.entries.forEach { style ->
                    val isSelected = selectedStyle.equals(style.id, ignoreCase = true)
                    val chipLabel = when {
                        isUrdu -> style.labelUr
                        isHindi -> style.labelHi
                        else -> style.label
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg)
                            .border(
                                1.dp,
                                if (isSelected) JarvisCyan else JarvisCardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable(enabled = !isResearching) {
                                onStyleSelected(style.id)
                                if (researchResult != null && query.isNotBlank()) {
                                    onReResearchWithDirection(
                                        "Re-research \"$query\" specifically in ${style.label} format with completely fresh details.",
                                        style.id
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("research_style_${style.id}")
                    ) {
                        Text(
                            text = chipLabel,
                            color = if (isSelected) JarvisCyan else JarvisTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preset Topic Pills
            Text(
                text = "POPULAR TOPICS",
                color = JarvisTextDim,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetTopics.forEach { topic ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisCardBg)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable(enabled = !isResearching) { triggerSearch(topic) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = topic,
                            color = JarvisTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (researchHistory.size > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("deep_research_history_tabs"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    researchHistory.forEachIndexed { idx, turn ->
                        val active = turn.report == researchResult
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) JarvisPurple.copy(alpha = 0.22f) else JarvisObsidian)
                                .border(
                                    1.dp,
                                    if (active) JarvisPurple else JarvisCardBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(enabled = !isResearching) { onSelectHistoryTurn(turn) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "#${idx + 1} • ${DeepResearchStyle.fromId(turn.style).label}",
                                color = if (active) JarvisPurple else JarvisTextDim,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(JarvisGold.copy(alpha = 0.14f))
                        .border(1.dp, JarvisGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = JarvisGold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Research HUD Checklist
            if (isResearching || researchResult != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisObsidian)
                        .border(1.dp, JarvisCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GEMINI FLASH RESEARCH PIPELINE",
                                color = JarvisCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            if (isResearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = JarvisCyan,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val steps = listOf(
                            "Normalizing Topic & Custom Angle",
                            "Gathering Open Background Context (No Google)",
                            "Deduplicating & Preparing Evidence",
                            "Streaming Fresh Briefing via Gemini Flash",
                            "Preparing Voice & Follow-Up Controls"
                        )

                        steps.forEachIndexed { index, stepName ->
                            val stepNumber = index + 1
                            val isCompleted = researchStep > stepNumber || (!isResearching && researchResult != null)
                            val isInProgress = researchStep == stepNumber && isResearching

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Done",
                                        tint = JarvisStatusReady,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else if (isInProgress) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(JarvisGold.copy(alpha = 0.2f))
                                            .border(1.dp, JarvisGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(JarvisGold)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, JarvisTextDim, CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stepName,
                                    color = when {
                                        isCompleted -> JarvisTextPrimary
                                        isInProgress -> JarvisGold
                                        else -> JarvisTextDim
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isInProgress) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Research Findings Output (updates live during streaming)
            researchResult?.let { resultText ->
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisCardBg)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                        .testTag("deep_research_result_card")
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PASS #${researchIteration.coerceAtLeast(1)} • GEMINI FLASH BRIEFING",
                                color = JarvisStatusReady,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(resultText))
                                        copiedNotice = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Briefing",
                                        tint = if (copiedNotice) JarvisStatusReady else JarvisTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakSummary(resultText) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Read Aloud",
                                        tint = JarvisCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resultText,
                            color = JarvisTextPrimary,
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp
                        )
                    }
                }

                // Follow-Up / Re-Research Differently Card
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisPurple.copy(alpha = 0.08f))
                        .border(1.dp, JarvisPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                        .testTag("deep_research_followup_box")
                ) {
                    Column {
                        Text(
                            text = when {
                                isUrdu -> "الگ انداز یا نئے سوال پر دوبارہ ڈیپ ریسرچ کریں (جواب دہرایا نہیں جائے گا)"
                                isHindi -> "नए तरीके या अलग सवाल पर दोबारा डीप रिसर्च करें (एक जैसा जवाब नहीं मिलेगा)"
                                else -> "RE-RESEARCH DIFFERENTLY (ANTI-REPEAT MODE)"
                            },
                            color = JarvisPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickFollowUpAngles.forEach { anglePrompt ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(JarvisObsidian)
                                        .border(1.dp, JarvisPurple.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isResearching) {
                                            triggerFollowUp(anglePrompt, DeepResearchStyle.FRESH_ANGLE.id)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = anglePrompt,
                                        color = JarvisTextPrimary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = followUpDirection,
                            onValueChange = { followUpDirection = it },
                            placeholder = {
                                Text(
                                    text = when {
                                        isUrdu -> "بتائیں کس طرح کی الگ ریسرچ چاہیے (مثلاً: نئے جابز، فوائد، مثالیں)..."
                                        isHindi -> "बताएं किस नए एंगल से रिसर्च करनी है (जैसे: नए जॉब्स, उदाहरण, प्लान)..."
                                        else -> "Tell JARVIS what new angle or follow-up to research..."
                                    },
                                    color = JarvisTextDim,
                                    fontSize = 11.5.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deep_research_followup_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = JarvisPurple,
                                unfocusedBorderColor = JarvisCardBorder,
                                focusedTextColor = JarvisTextPrimary,
                                unfocusedTextColor = JarvisTextPrimary,
                                cursorColor = JarvisPurple
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                triggerFollowUp(followUpDirection)
                            })
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { triggerFollowUp(followUpDirection) },
                            enabled = !isResearching,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("deep_research_reresearch_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Re-Research Fresh",
                                tint = JarvisPurple,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isUrdu -> "نئے انداز سے دوبارہ ڈیپ ریسرچ کریں"
                                    isHindi -> "नए तरीके से दोबारा डीप रिसर्च करें"
                                    else -> "RE-RESEARCH FRESH (NEW ANGLE)"
                                },
                                color = JarvisPurple,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Optional Open Reference Sources (never Google)
            if (sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "OPEN REFERENCES (${sources.size})",
                    color = JarvisCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                sources.forEach { src ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisObsidian)
                            .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable(enabled = src.url.isNotBlank()) {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(src.url)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = src.sourceName,
                                    tint = JarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = src.title,
                                        color = JarvisTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = src.sourceName,
                                        color = JarvisTextDim,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            if (src.url.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open Source",
                                    tint = JarvisTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Trigger Button
            Button(
                onClick = { triggerSearch(query) },
                enabled = !isResearching && query.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("execute_deep_research_button"),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Start",
                    tint = JarvisObsidian,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isResearching) {
                        "GEMINI FLASH RESEARCHING..."
                    } else if (researchResult != null) {
                        "RUN FRESH RESEARCH ON TOPIC"
                    } else {
                        "LAUNCH GEMINI DEEP RESEARCH"
                    },
                    color = JarvisObsidian,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
