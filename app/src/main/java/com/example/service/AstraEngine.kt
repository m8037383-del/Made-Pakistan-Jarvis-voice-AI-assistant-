package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.data.model.AstraProjectEntity
import com.example.data.model.CrmClientEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.ReminderEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class AstraTab(val label: String) {
    DOTS("Dots"),
    LAB("Lab & UI"),
    LONG_RUN("Long-Run"),
    CODER("Coder"),
    PROJECTS("Projects")
}

enum class CodeTarget(val label: String, val extension: String) {
    HTML_APP("HTML App", "html"),
    SVG_ART("SVG Art", "svg"),
    KOTLIN_COMPOSE("Compose", "kt"),
    PYTHON_SCRIPT("Python", "py")
}

data class DotPreset(
    val id: String,
    val name: String,
    val roleBadge: String,
    val emoji: String,
    val goal: String,
    val connectedToolsCsv: String,
    val scheduleLabel: String
)

data class ProjectPreset(
    val id: String,
    val title: String,
    val description: String,
    val customInstructions: String,
    val referenceNotes: String
)

data class DotCheckInResult(
    val summary: String,
    val activities: List<AstraDotActivityEntity>
)

data class AttachmentAnalysisResult(
    val fileName: String,
    val mimeType: String,
    val modalityLabel: String,
    val summary: String,
    val isAiGenerated: Boolean = false
)

sealed class IntelligentUiWidget {
    abstract val title: String
    abstract val subtitle: String

    data class SliderCalc(
        override val title: String,
        override val subtitle: String,
        val primaryLabel: String,
        val primaryMin: Float,
        val primaryMax: Float,
        val primaryDefault: Float,
        val primaryUnit: String,
        val secondaryLabel: String,
        val secondaryMin: Float,
        val secondaryMax: Float,
        val secondaryDefault: Float,
        val secondaryUnit: String,
        val formula: String, // "MULTIPLY" | "LOAN_MONTHLY" | "SAVINGS" | "PERCENT"
        val resultLabel: String,
        val resultUnit: String
    ) : IntelligentUiWidget()

    data class Checklist(
        override val title: String,
        override val subtitle: String,
        val items: List<String>
    ) : IntelligentUiWidget()

    data class ComparisonTable(
        override val title: String,
        override val subtitle: String,
        val headers: List<String>,
        val rows: List<List<String>>
    ) : IntelligentUiWidget()

    data class BarChart(
        override val title: String,
        override val subtitle: String,
        val bars: List<Pair<String, Float>>,
        val unit: String = ""
    ) : IntelligentUiWidget()

    data class QuickActions(
        override val title: String,
        override val subtitle: String,
        val actions: List<Pair<String, String>> // label to prompt
    ) : IntelligentUiWidget()
}

object AstraEngine {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val defaultLongRunSteps = listOf(
        "Plan & decompose milestones",
        "Gather & structure context",
        "Draft core deliverable",
        "Verify edge cases & quality",
        "Synthesize final brief"
    )

    val dotPresets = listOf(
        DotPreset(
            id = "price_scout",
            name = "Price & Deal Scout",
            roleBadge = "COMMERCE DOT",
            emoji = "🏷",
            goal = "Monitor Price Watch orders, catch target-price hits, and flag upcoming return windows.",
            connectedToolsCsv = "PRICE_WATCH,REMINDERS,NOTES",
            scheduleLabel = "Daily check-in"
        ),
        DotPreset(
            id = "freelance_manager",
            name = "Freelance Pipeline Dot",
            roleBadge = "CRM DOT",
            emoji = "💼",
            goal = "Track overdue client invoices, upcoming deadlines, and draft calm follow-up nudges.",
            connectedToolsCsv = "CRM,REMINDERS,NOTES",
            scheduleLabel = "Morning check-in"
        ),
        DotPreset(
            id = "study_coach",
            name = "Study & Skill Coach",
            roleBadge = "LEARNING DOT",
            emoji = "📚",
            goal = "Review saved study notes, turn them into active recall tasks, and keep streaks moving.",
            connectedToolsCsv = "NOTES,REMINDERS",
            scheduleLabel = "Evening review"
        ),
        DotPreset(
            id = "focus_briefing",
            name = "Daily Focus Briefing",
            roleBadge = "EXECUTIVE DOT",
            emoji = "⚡",
            goal = "Unify overdue reminders, urgent CRM items, and top notes into a single action inbox.",
            connectedToolsCsv = "NOTES,REMINDERS,PRICE_WATCH,CRM",
            scheduleLabel = "On check-in"
        )
    )

    val projectPresets = listOf(
        ProjectPreset(
            id = "mobile_app_build",
            title = "Android App Launch",
            description = "Feature specs, Compose UI polish, Play release checklist, and QA notes.",
            customInstructions = "Think like a senior Android Kotlin & Jetpack Compose engineer. Keep responses concise, non-root, Material 3 compliant, and actionable.",
            referenceNotes = "Target min/compile SDK kept untouched. Prioritize 48dp touch targets and fast startup."
        ),
        ProjectPreset(
            id = "freelance_studio",
            title = "Client Proposals & Pricing",
            description = "Reusable scope rules, rates, milestones, and client communication style.",
            customInstructions = "Write crisp, confident client replies in clear milestones. Always highlight deliverables, timeline, and revision limits.",
            referenceNotes = "Standard payment split: 50% upfront, 50% on final delivery."
        ),
        ProjectPreset(
            id = "exam_prep",
            title = "Exam & Language Prep",
            description = "Daily revision context, weak topics, and bilingual Urdu/English practice rules.",
            customInstructions = "Explain concepts step by step with simple analogies, then ask 2 quick recall questions in the user's preferred language.",
            referenceNotes = "Focus on clarity, retention, and short daily practice blocks."
        )
    )

    /**
     * Injects GPT-6.3 Astra / GPT-Live-1.2 capabilities and the active Project workspace context
     * into the JARVIS system prompt without changing core security rules.
     */
    fun buildAstraModelDirective(
        selectedAiModel: String,
        activeProject: AstraProjectEntity?
    ): String {
        val lower = selectedAiModel.lowercase(Locale.ROOT)
        val modelBlock = when {
            lower.contains("gpt-live") -> {
                "ACTIVE PROFILE = GPT-Live-1.2 Mobile Voice & Vision Engine: " +
                    "Optimize for natural spoken rhythm, sub-second clarity, instant interruptions, " +
                    "short punchy sentences (1-3 lines), and live camera/screen guidance cues."
            }
            lower.contains("astra") -> {
                "ACTIVE PROFILE = GPT-6.3 Astra Mobile Mode: " +
                    "Apply deep multi-step reasoning, native multimodal awareness (image/video/audio/docs), " +
                    "agentic code synthesis, proactive Dots-style next-step recommendations, " +
                    "and structured interactive answers (tables, checklists, calculators, visual breakdowns) when helpful. " +
                    "Avoid walls of text on mobile."
            }
            else -> ""
        }

        val projectBlock = if (activeProject != null && activeProject.title.isNotBlank()) {
            val parts = mutableListOf<String>()
            parts.add("ACTIVE PROJECT WORKSPACE: '${activeProject.title.trim()}'")
            if (activeProject.description.isNotBlank()) {
                parts.add("Scope: ${activeProject.description.trim().take(240)}")
            }
            if (activeProject.customInstructions.isNotBlank()) {
                parts.add("Project Instructions: ${activeProject.customInstructions.trim().take(500)}")
            }
            if (activeProject.referenceNotes.isNotBlank()) {
                parts.add("Reference Notes: ${activeProject.referenceNotes.trim().take(500)}")
            }
            parts.joinToString(" | ") + "."
        } else {
            ""
        }

        return listOf(modelBlock, projectBlock).filter { it.isNotBlank() }.joinToString(" ")
    }

    /**
     * Evaluates a Dot against REAL on-device Room data (notes, reminders, price watch, CRM)
     * and optionally synthesizes an executive summary via Firebase.ai.
     */
    suspend fun runDotCheckIn(
        dot: AstraDotEntity,
        notes: List<NoteEntity>,
        reminders: List<ReminderEntity>,
        priceOrders: List<PriceWatchOrderEntity>,
        crmClients: List<CrmClientEntity>,
        useAi: Boolean = true
    ): DotCheckInResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val enabledTools = dot.connectedToolsCsv
            .split(",")
            .map { it.trim().uppercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
            .toSet()
        val keywords = (dot.name + " " + dot.goal + " " + dot.notesContext)
            .lowercase(Locale.ROOT)
            .split(Regex("[^a-zA-Z0-9\\u0600-\\u06FF\\u0900-\\u097F]+"))
            .filter { it.length >= 4 }
            .toSet()

        val activities = mutableListOf<AstraDotActivityEntity>()
        val isCheckInApproval = dot.autonomyMode.equals("CHECK_IN", ignoreCase = true)

        if ("CRM" in enabledTools) {
            crmClients.filter { it.invoiceStatus.equals("OVERDUE", ignoreCase = true) }.take(3).forEach { client ->
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = if (isCheckInApproval) "APPROVAL_NEEDED" else "ALERT",
                        title = "Overdue invoice: ${client.clientName}",
                        detail = "${client.projectTitle} (${client.currency} ${"%.0f".format(client.rateOrBudget)}) is marked OVERDUE.",
                        suggestedAction = "Draft polite payment follow-up for ${client.clientName}",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
            val dueSoonMs = now + 3L * 24 * 60 * 60 * 1000L
            crmClients.filter {
                !it.invoiceStatus.equals("PAID", ignoreCase = true) &&
                    !it.invoiceStatus.equals("OVERDUE", ignoreCase = true) &&
                    it.deadlineMillis in now..dueSoonMs
            }.take(2).forEach { client ->
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = "ALERT",
                        title = "Client deadline soon: ${client.clientName}",
                        detail = "${client.projectTitle} is due within 72 hours.",
                        suggestedAction = "Review deliverables for ${client.clientName}",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
        }

        if ("PRICE_WATCH" in enabledTools) {
            priceOrders.filter { it.targetPrice > 0.0 && it.currentPrice <= it.targetPrice }.take(3).forEach { item ->
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = if (isCheckInApproval) "APPROVAL_NEEDED" else "ALERT",
                        title = "Target price reached: ${item.itemName}",
                        detail = "${item.storeName} is ${item.currency} ${"%.2f".format(item.currentPrice)} (target ${"%.2f".format(item.targetPrice)}).",
                        suggestedAction = "Confirm purchase plan for ${item.itemName}",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
            val returnWindowMs = now + 5L * 24 * 60 * 60 * 1000L
            priceOrders.filter { it.returnDeadlineMillis in now..returnWindowMs }.take(2).forEach { item ->
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = "ALERT",
                        title = "Return window closing: ${item.itemName}",
                        detail = "Return deadline for ${item.storeName} order is within 5 days.",
                        suggestedAction = "Check item condition & receipt before window closes",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
        }

        if ("REMINDERS" in enabledTools) {
            val upcomingMs = now + 24L * 60 * 60 * 1000L
            reminders.filter { !it.isCompleted && it.triggerTime <= upcomingMs }.take(3).forEach { rem ->
                val overdue = rem.triggerTime < now
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = if (overdue) "ALERT" else "INFO",
                        title = if (overdue) "Overdue reminder: ${rem.title}" else "Upcoming reminder: ${rem.title}",
                        detail = if (overdue) "Scheduled reminder is past due and still open." else "Scheduled within the next 24 hours.",
                        suggestedAction = "Complete or reschedule '${rem.title}'",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
        }

        if ("NOTES" in enabledTools && notes.isNotEmpty()) {
            val matched = notes.filter { note ->
                val textLower = note.content.lowercase(Locale.ROOT)
                keywords.any { kw -> kw in textLower }
            }.take(2)
            matched.forEach { note ->
                activities.add(
                    AstraDotActivityEntity(
                        dotId = dot.id,
                        dotName = dot.name,
                        kind = "INFO",
                        title = "Matching note found",
                        detail = note.content.take(140),
                        suggestedAction = "Turn this note into a reminder or project reference",
                        status = "OPEN",
                        timestamp = now
                    )
                )
            }
        }

        if (activities.isEmpty()) {
            activities.add(
                AstraDotActivityEntity(
                    dotId = dot.id,
                    dotName = dot.name,
                    kind = "COMPLETED",
                    title = "${dot.name} check-in complete",
                    detail = "No urgent local alerts across connected tools (${dot.connectedToolsCsv}). Everything looks clear.",
                    suggestedAction = "Add notes, reminders, price alerts, or CRM items for richer monitoring.",
                    status = "OPEN",
                    timestamp = now
                )
            )
        }

        val fallbackSummary = if (activities.any { it.kind == "APPROVAL_NEEDED" || it.kind == "ALERT" }) {
            "Found ${activities.size} update(s): ${activities.take(2).joinToString(" • ") { it.title }}."
        } else {
            activities.first().detail
        }

        val aiSummary = if (useAi) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = GeminiRestService.LITE_MODEL_NAME,
                    generationConfig = generationConfig {
                        temperature = 0.4f
                        maxOutputTokens = 160
                    }
                )
                val findingsText = activities.joinToString("\n") { "- [${it.kind}] ${it.title}: ${it.detail}" }
                val prompt = "You are ${dot.name} (${dot.roleBadge}), a proactive mobile AI Dot inspired by ChatGPT Dots. " +
                    "Goal: ${dot.goal}. Summarize these real on-device findings in 1-2 crisp sentences with 1 calm next step:\n$findingsText"
                model.generateContent(prompt).text?.trim().takeUnless { it.isNullOrBlank() }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        DotCheckInResult(
            summary = aiSummary ?: fallbackSummary,
            activities = activities
        )
    }

    /**
     * Generates an interactive native UI widget (Calculator, Checklist, Comparison Table, Bar Chart)
     * inspired by ChatGPT Intelligent UI on mobile.
     */
    suspend fun generateIntelligentUiWidget(
        userPrompt: String,
        useAi: Boolean = true
    ): IntelligentUiWidget = withContext(Dispatchers.IO) {
        if (useAi) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                    generationConfig = generationConfig {
                        temperature = 0.35f
                        maxOutputTokens = 700
                    }
                )
                val schemaPrompt = """
                    Return ONLY raw JSON (no markdown fences) for a mobile interactive UI widget matching this user request: "$userPrompt".
                    Pick the BEST "type" from:
                    1) "SLIDER_CALC": {"type":"SLIDER_CALC","title":"...","subtitle":"...","primaryLabel":"...","primaryMin":100,"primaryMax":10000,"primaryDefault":1000,"primaryUnit":"USD","secondaryLabel":"...","secondaryMin":1,"secondaryMax":36,"secondaryDefault":12,"secondaryUnit":"mo","formula":"MULTIPLY|LOAN_MONTHLY|SAVINGS|PERCENT","resultLabel":"...","resultUnit":"USD"}
                    2) "CHECKLIST": {"type":"CHECKLIST","title":"...","subtitle":"...","items":["step 1","step 2","step 3"]}
                    3) "TABLE": {"type":"TABLE","title":"...","subtitle":"...","headers":["Option","Cost","Speed"],"rows":[["A","$10","Fast"],["B","$25","Best"]]}
                    4) "BAR_CHART": {"type":"BAR_CHART","title":"...","subtitle":"...","unit":"%","bars":[{"label":"A","value":80},{"label":"B","value":45}]}
                """.trimIndent()
                val raw = model.generateContent(schemaPrompt).text.orEmpty()
                val parsed = parseIntelligentUiWidget(raw)
                if (parsed != null) return@withContext parsed
            } catch (_: Exception) {
                // Fall back to deterministic on-device widget builder
            }
        }
        buildOfflineWidget(userPrompt)
    }

    fun parseIntelligentUiWidget(rawText: String): IntelligentUiWidget? {
        val cleaned = rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val jsonSlice = cleaned.substring(start, end + 1)

        return try {
            val obj = jsonParser.parseToJsonElement(jsonSlice).jsonObject
            val type = obj.stringOrEmpty("type").uppercase(Locale.ROOT)
            val title = obj.stringOrEmpty("title").ifBlank { "Intelligent Widget" }
            val subtitle = obj.stringOrEmpty("subtitle")

            when (type) {
                "SLIDER_CALC" -> IntelligentUiWidget.SliderCalc(
                    title = title,
                    subtitle = subtitle,
                    primaryLabel = obj.stringOrEmpty("primaryLabel").ifBlank { "Amount" },
                    primaryMin = obj.floatOrDefault("primaryMin", 1f),
                    primaryMax = max(obj.floatOrDefault("primaryMax", 1000f), obj.floatOrDefault("primaryMin", 1f) + 1f),
                    primaryDefault = obj.floatOrDefault("primaryDefault", 250f),
                    primaryUnit = obj.stringOrEmpty("primaryUnit"),
                    secondaryLabel = obj.stringOrEmpty("secondaryLabel").ifBlank { "Factor" },
                    secondaryMin = obj.floatOrDefault("secondaryMin", 1f),
                    secondaryMax = max(obj.floatOrDefault("secondaryMax", 24f), obj.floatOrDefault("secondaryMin", 1f) + 1f),
                    secondaryDefault = obj.floatOrDefault("secondaryDefault", 12f),
                    secondaryUnit = obj.stringOrEmpty("secondaryUnit"),
                    formula = obj.stringOrEmpty("formula").ifBlank { "MULTIPLY" }.uppercase(Locale.ROOT),
                    resultLabel = obj.stringOrEmpty("resultLabel").ifBlank { "Result" },
                    resultUnit = obj.stringOrEmpty("resultUnit")
                )
                "CHECKLIST" -> {
                    val items = obj["items"]?.jsonArray
                        ?.mapNotNull { it.jsonPrimitive.content.takeIf(String::isNotBlank) }
                        ?.take(10)
                        .orEmpty()
                    if (items.isEmpty()) null else IntelligentUiWidget.Checklist(title, subtitle, items)
                }
                "TABLE", "COMPARISON_TABLE" -> {
                    val headers = obj["headers"]?.jsonArray
                        ?.map { it.jsonPrimitive.content }
                        ?.take(5)
                        .orEmpty()
                    val rows = obj["rows"]?.jsonArray
                        ?.map { rowEl -> rowEl.jsonArray.map { it.jsonPrimitive.content }.take(5) }
                        ?.take(8)
                        .orEmpty()
                    if (headers.isEmpty() || rows.isEmpty()) null
                    else IntelligentUiWidget.ComparisonTable(title, subtitle, headers, rows)
                }
                "BAR_CHART", "CHART" -> {
                    val unit = obj.stringOrEmpty("unit")
                    val bars = obj["bars"]?.jsonArray
                        ?.mapNotNull { el ->
                            val bObj = el as? JsonObject ?: return@mapNotNull null
                            val lbl = bObj.stringOrEmpty("label")
                            val v = bObj.floatOrDefault("value", 0f)
                            if (lbl.isBlank()) null else lbl to max(0f, v)
                        }
                        ?.take(8)
                        .orEmpty()
                    if (bars.isEmpty()) null else IntelligentUiWidget.BarChart(title, subtitle, bars, unit)
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun buildOfflineWidget(prompt: String): IntelligentUiWidget {
        val lower = prompt.lowercase(Locale.ROOT)
        return when {
            lower.contains("loan") || lower.contains("emi") || lower.contains("mortgage") || lower.contains("قرض") -> {
                IntelligentUiWidget.SliderCalc(
                    title = "Loan / EMI Estimator",
                    subtitle = "Interactive Astra calculator (adjust sliders live)",
                    primaryLabel = "Principal",
                    primaryMin = 500f,
                    primaryMax = 50000f,
                    primaryDefault = 10000f,
                    primaryUnit = "$",
                    secondaryLabel = "Months",
                    secondaryMin = 6f,
                    secondaryMax = 60f,
                    secondaryDefault = 24f,
                    secondaryUnit = "mo",
                    formula = "LOAN_MONTHLY",
                    resultLabel = "Estimated Monthly Payment (10% APR)",
                    resultUnit = "$"
                )
            }
            lower.contains("budget") || lower.contains("saving") || lower.contains("calc") || lower.contains("price") || lower.contains("حساب") -> {
                IntelligentUiWidget.SliderCalc(
                    title = "Savings Goal Calculator",
                    subtitle = "Move sliders to forecast total saved",
                    primaryLabel = "Monthly Save",
                    primaryMin = 10f,
                    primaryMax = 2000f,
                    primaryDefault = 200f,
                    primaryUnit = "$",
                    secondaryLabel = "Months",
                    secondaryMin = 1f,
                    secondaryMax = 36f,
                    secondaryDefault = 12f,
                    secondaryUnit = "mo",
                    formula = "SAVINGS",
                    resultLabel = "Projected Total",
                    resultUnit = "$"
                )
            }
            lower.contains("compare") || lower.contains("vs") || lower.contains("table") || lower.contains("موازنہ") -> {
                IntelligentUiWidget.ComparisonTable(
                    title = "Astra Quick Comparison",
                    subtitle = "Structured mobile view for: ${prompt.take(40)}",
                    headers = listOf("Dimension", "Fast Track", "Deep Mode"),
                    rows = listOf(
                        listOf("Latency", "Under 1s", "Multi-step"),
                        listOf("Best For", "Voice & Quick Q&A", "Long-Run & Code"),
                        listOf("Output", "Compact Card", "Full Deliverable")
                    )
                )
            }
            lower.contains("chart") || lower.contains("score") || lower.contains("graph") || lower.contains("گراف") -> {
                IntelligentUiWidget.BarChart(
                    title = "Priority Impact Chart",
                    subtitle = "Visual breakdown for: ${prompt.take(40)}",
                    bars = listOf(
                        "Speed" to 92f,
                        "Accuracy" to 88f,
                        "Clarity" to 95f,
                        "Effort" to 38f
                    ),
                    unit = "%"
                )
            }
            else -> IntelligentUiWidget.Checklist(
                title = "Action Plan Checklist",
                subtitle = "Tap items to track progress: ${prompt.take(48)}",
                items = listOf(
                    "Define the exact outcome and deadline",
                    "Gather reference notes, screenshots, or links",
                    "Execute core step in focused 25-min block",
                    "Verify quality & review edge cases",
                    "Save final takeaway into an Astra Project"
                )
            )
        }
    }

    /**
     * Executes one stage of a persistent GPT-6.3 Astra Long-Run reasoning loop.
     */
    suspend fun executeLongRunStep(
        goal: String,
        stepIndex: Int,
        priorLog: String,
        useAi: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val safeIndex = stepIndex.coerceIn(0, defaultLongRunSteps.lastIndex)
        val stageTitle = defaultLongRunSteps[safeIndex]

        if (useAi) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = GeminiRestService.PRO_MODEL_NAME,
                    generationConfig = generationConfig {
                        temperature = 0.45f
                        maxOutputTokens = 320
                    }
                )
                val prompt = "You are GPT-6.3 Astra executing Long-Run Mode.\n" +
                    "Goal: $goal\n" +
                    "Current stage (${safeIndex + 1}/${defaultLongRunSteps.size}): $stageTitle\n" +
                    "Previous log:\n${priorLog.takeLast(1200)}\n" +
                    "Produce a crisp, high-signal progress entry (2-4 bullet lines, actionable, zero filler)."
                val text = model.generateContent(prompt).text?.trim()
                if (!text.isNullOrBlank()) return@withContext text
            } catch (_: Exception) {
                // Use deterministic fallback below
            }
        }

        when (safeIndex) {
            0 -> "• Scoped goal: '$goal'\n• Identified milestones, constraints, and mobile deliverable format."
            1 -> "• Structured key inputs, priorities, and dependencies needed before drafting."
            2 -> "• Drafted core solution blueprint covering primary workflow and user actions."
            3 -> "• Audited edge cases, battery/offline resilience, and clarity on small screens."
            else -> "• Final deliverable ready for '$goal'. Review steps above or export into an Astra Project."
        }
    }

    /**
     * Agentic Coder supporting HTML/SVG live mobile preview, Kotlin Compose, and Python scripts.
     */
    suspend fun generateCodeArtifact(
        prompt: String,
        target: CodeTarget,
        useAi: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        if (useAi) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = GeminiRestService.PRO_MODEL_NAME,
                    generationConfig = generationConfig {
                        temperature = 0.35f
                        maxOutputTokens = 1600
                    }
                )
                val instruction = when (target) {
                    CodeTarget.HTML_APP -> "Generate a single self-contained mobile-friendly dark HTML5 file (inline CSS + minimal JS, no external CDN URLs, no network fetch). Output raw HTML only."
                    CodeTarget.SVG_ART -> "Generate a clean standalone <svg viewBox=\"0 0 360 220\"> graphic matching the prompt. Output raw SVG only."
                    CodeTarget.KOTLIN_COMPOSE -> "Generate clean Jetpack Compose Material 3 Kotlin code with 48dp touch targets and comments. Output Kotlin only."
                    CodeTarget.PYTHON_SCRIPT -> "Generate a clean, well-structured Python 3 script compatible with Termux / standard library. Output Python only."
                }
                val raw = model.generateContent("$instruction\nUser request: $prompt").text.orEmpty()
                val stripped = stripCodeFences(raw)
                if (stripped.isNotBlank()) return@withContext stripped
            } catch (_: Exception) {
                // Offline fallback template
            }
        }
        offlineCodeTemplate(prompt, target)
    }

    fun stripCodeFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewLine = trimmed.indexOf('\n')
        if (firstNewLine < 0) return trimmed.replace("```", "").trim()
        val body = trimmed.substring(firstNewLine + 1)
        val closingFence = body.lastIndexOf("```")
        return if (closingFence >= 0) body.substring(0, closingFence).trim() else body.trim()
    }

    /**
     * Wraps raw HTML or SVG cleanly for sandboxed WebView preview (local file access disabled).
     */
    fun preparePreviewHtml(code: String, target: CodeTarget): String {
        return when (target) {
            CodeTarget.SVG_ART -> {
                val cleanSvg = code.replace(Regex("<script[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
                """
                <!DOCTYPE html>
                <html><head><meta name="viewport" content="width=device-width,initial-scale=1">
                <style>body{margin:0;background:#070E1A;color:#E2E8F0;display:flex;align-items:center;justify-content:center;min-height:100vh;padding:12px;box-sizing:border-box;}svg{max-width:100%;height:auto;border-radius:12px;}</style>
                </head><body>$cleanSvg</body></html>
                """.trimIndent()
            }
            CodeTarget.HTML_APP -> {
                if (code.contains("<html", ignoreCase = true)) code
                else "<!DOCTYPE html><html><head><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head><body style=\"margin:0;background:#070E1A;color:#E2E8F0;font-family:sans-serif;padding:16px;\">$code</body></html>"
            }
            else -> ""
        }
    }

    private fun offlineCodeTemplate(prompt: String, target: CodeTarget): String {
        val safeTitle = prompt.take(40).ifBlank { "Astra Preview" }
            .replace("<", "&lt;").replace(">", "&gt;")
        return when (target) {
            CodeTarget.HTML_APP -> """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta name="viewport" content="width=device-width,initial-scale=1">
                  <style>
                    body { margin:0; font-family:system-ui,sans-serif; background:#070E1A; color:#E8F4FF; padding:20px; }
                    .card { background:#101D33; border:1px solid #1E3A5F; border-radius:16px; padding:18px; }
                    h2 { margin:0 0 8px; color:#38BDF8; font-size:18px; }
                    p { margin:0 0 14px; color:#94A3B8; font-size:13px; line-height:1.5; }
                    button { background:#0EA5E9; color:#041220; border:none; padding:12px 16px; border-radius:10px; font-weight:700; width:100%; }
                    #out { margin-top:12px; color:#34D399; font-weight:600; font-size:13px; }
                  </style>
                </head>
                <body>
                  <div class="card">
                    <h2>✦ $safeTitle</h2>
                    <p>Generated in offline fallback mode. Connect Firebase AI Logic for custom live app synthesis.</p>
                    <button onclick="document.getElementById('out').innerText='Interactive action confirmed at ' + new Date().toLocaleTimeString();">Run Action</button>
                    <div id="out"></div>
                  </div>
                </body>
                </html>
            """.trimIndent()

            CodeTarget.SVG_ART -> """
                <svg viewBox="0 0 360 220" xmlns="http://www.w3.org/2000/svg">
                  <rect width="360" height="220" rx="18" fill="#0B1527"/>
                  <circle cx="180" cy="96" r="54" fill="none" stroke="#38BDF8" stroke-width="3" opacity="0.85"/>
                  <circle cx="180" cy="96" r="32" fill="#0EA5E9" opacity="0.25"/>
                  <circle cx="180" cy="96" r="10" fill="#34D399"/>
                  <text x="180" y="182" text-anchor="middle" fill="#E2E8F0" font-family="sans-serif" font-size="14" font-weight="bold">$safeTitle</text>
                </svg>
            """.trimIndent()

            CodeTarget.KOTLIN_COMPOSE -> """
                @Composable
                fun AstraGeneratedCard(onAction: () -> Unit) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("$safeTitle", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = onAction, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Continue")
                            }
                        }
                    }
                }
            """.trimIndent()

            CodeTarget.PYTHON_SCRIPT -> """
                # $safeTitle
                from datetime import datetime

                def main():
                    print("Astra Python script ready:", datetime.now().isoformat(timespec="seconds"))

                if __name__ == "__main__":
                    main()
            """.trimIndent()
        }
    }

    /**
     * Native multimodal file/media analyzer using zero-permission ContentResolver URIs.
     * Supports Images (real Bitmap sent to Firebase.ai), Text/CSV/JSON/Markdown docs,
     * and Video/Audio metadata summaries.
     */
    suspend fun analyzeAttachment(
        context: Context,
        uri: Uri,
        explicitMimeType: String?,
        question: String,
        useAi: Boolean = true
    ): AttachmentAnalysisResult = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mime = explicitMimeType ?: resolver.getType(uri) ?: "application/octet-stream"
        val (fileName, fileSizeBytes) = queryDisplayNameAndSize(context, uri)
        val effectiveQuestion = question.ifBlank { "Summarize key details, insights, and next actions." }

        val modality = when {
            mime.startsWith("image/") -> "Image Vision"
            mime.startsWith("video/") -> "Video Clip"
            mime.startsWith("audio/") -> "Audio Clip"
            mime.contains("text") || mime.contains("json") || mime.contains("csv") || mime.contains("xml") -> "Document Text"
            mime.contains("pdf") -> "PDF Document"
            else -> "Attachment"
        }

        if (mime.startsWith("image/") && useAi) {
            val bitmap = decodeScaledBitmap(context, uri, maxDimension = 1024)
            if (bitmap != null) {
                try {
                    val model = Firebase.ai.generativeModel(
                        modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                        generationConfig = generationConfig {
                            temperature = 0.4f
                            maxOutputTokens = 700
                        }
                    )
                    val promptContent = content {
                        image(bitmap)
                        text("You are GPT-6.3 Astra multimodal analyst on mobile. File: $fileName. User question: $effectiveQuestion")
                    }
                    val reply = model.generateContent(promptContent).text?.trim()
                    if (!reply.isNullOrBlank()) {
                        return@withContext AttachmentAnalysisResult(fileName, mime, modality, reply, isAiGenerated = true)
                    }
                } catch (_: Exception) {
                    // Fall through to metadata fallback
                }
            }
        }

        if (modality == "Document Text") {
            val excerpt = readTextExcerpt(context, uri, maxChars = 6000)
            if (excerpt.isNotBlank() && useAi) {
                try {
                    val model = Firebase.ai.generativeModel(
                        modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                        generationConfig = generationConfig {
                            temperature = 0.35f
                            maxOutputTokens = 650
                        }
                    )
                    val reply = model.generateContent(
                        "You are GPT-6.3 Astra document analyst. File: $fileName.\nQuestion: $effectiveQuestion\n\nContent:\n$excerpt"
                    ).text?.trim()
                    if (!reply.isNullOrBlank()) {
                        return@withContext AttachmentAnalysisResult(fileName, mime, modality, reply, isAiGenerated = true)
                    }
                } catch (_: Exception) {
                    // Fall through to local preview
                }
            }
            if (excerpt.isNotBlank()) {
                val lines = excerpt.lines().size
                val words = excerpt.split(Regex("\\s+")).filter { it.isNotBlank() }.size
                return@withContext AttachmentAnalysisResult(
                    fileName = fileName,
                    mimeType = mime,
                    modalityLabel = modality,
                    summary = "Read $lines line(s) (~$words words) from $fileName.\nPreview:\n${excerpt.take(360)}",
                    isAiGenerated = false
                )
            }
        }

        val sizeLabel = if (fileSizeBytes > 0L) formatFileSize(fileSizeBytes) else "Unknown size"
        val guidance = when (modality) {
            "Video Clip" -> "Captured video metadata ($sizeLabel). For frame-by-frame live inspection, tap Open Live Lens / Camera or extract key frames."
            "Audio Clip" -> "Captured audio metadata ($sizeLabel). Use voice dictation or upload transcript text for instant Q&A."
            "PDF Document" -> "Attached PDF ($sizeLabel). Share plain text or screenshots of key pages for instant mobile analysis."
            else -> "Attached $modality ($sizeLabel)."
        }

        AttachmentAnalysisResult(
            fileName = fileName,
            mimeType = mime,
            modalityLabel = modality,
            summary = guidance,
            isAiGenerated = false
        )
    }

    private fun queryDisplayNameAndSize(context: Context, uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment ?: "attachment"
        var size = -1L
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        } catch (_: Exception) {
            // Safe fallback
        }
        return name to size
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        return try {
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val largest = max(w, h)
                    if (largest > maxDimension) {
                        val scale = maxDimension.toFloat() / largest.toFloat()
                        decoder.setTargetSize(max(1, (w * scale).roundToInt()), max(1, (h * scale).roundToInt()))
                    }
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }
            if (raw != null && max(raw.width, raw.height) > maxDimension) {
                val scale = maxDimension.toFloat() / max(raw.width, raw.height).toFloat()
                Bitmap.createScaledBitmap(
                    raw,
                    max(1, (raw.width * scale).roundToInt()),
                    max(1, (raw.height * scale).roundToInt()),
                    true
                )
            } else {
                raw
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readTextExcerpt(context: Context, uri: Uri, maxChars: Int): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    val sb = StringBuilder()
                    val buf = CharArray(512)
                    while (sb.length < maxChars) {
                        val read = reader.read(buf)
                        if (read <= 0) break
                        sb.append(buf, 0, min(read, maxChars - sb.length))
                    }
                    sb.toString()
                }
            }.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1_048_576 -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
            bytes >= 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }

    private fun JsonObject.stringOrEmpty(key: String): String {
        return try {
            this[key]?.jsonPrimitive?.content.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun JsonObject.floatOrDefault(key: String, default: Float): Float {
        return try {
            this[key]?.jsonPrimitive?.doubleOrNull?.toFloat() ?: default
        } catch (_: Exception) {
            default
        }
    }
}
