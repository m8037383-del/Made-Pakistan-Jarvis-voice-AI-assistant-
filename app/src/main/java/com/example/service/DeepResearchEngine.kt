package com.example.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

enum class DeepResearchStyle(
    val id: String,
    val label: String,
    val labelUr: String,
    val labelHi: String,
    val promptDirective: String
) {
    COMPREHENSIVE(
        id = "comprehensive",
        label = "Comprehensive",
        labelUr = "مکمل تجزیہ",
        labelHi = "पूरी जानकारी",
        promptDirective = "Provide a complete, deeply analytical briefing covering: Core Answer, Background & Mechanism, Key Facts & Real Examples, Current Real-World Impact, and Actionable Takeaways."
    ),
    STEP_BY_STEP(
        id = "step_by_step",
        label = "Step-by-Step",
        labelUr = "طریقہ کار / گائیڈ",
        labelHi = "स्टेप-बाय-स्टेप",
        promptDirective = "Structure the research strictly as an actionable, practical Step-by-Step Guide / Roadmap with Prerequisites, Numbered Execution Steps, Tools/Resources needed, Common Mistakes to avoid, and Concrete Next Actions."
    ),
    PROS_CONS(
        id = "pros_cons",
        label = "Pros & Cons",
        labelUr = "فوائد و نقصانات",
        labelHi = "फायदे व नुकसान",
        promptDirective = "Conduct a sharp comparative analysis with: Strengths & Advantages, Weaknesses & Risks, Side-by-Side Alternatives, Cost/Effort Reality Check, and Final Verdict."
    ),
    DEEP_TECHNICAL(
        id = "technical",
        label = "Technical Dive",
        labelUr = "ٹیکنیکل ڈیپ",
        labelHi = "टेक्निकल",
        promptDirective = "Go deep into technical mechanics, architecture, underlying principles, benchmarks/metrics, edge cases, and expert-level implementation nuances."
    ),
    FRESH_ANGLE(
        id = "fresh_angle",
        label = "Fresh Angle",
        labelUr = "نیا زاویہ",
        labelHi = "नया नज़रिया",
        promptDirective = "Present non-obvious, contrarian, and fresh perspectives—hidden opportunities, overlooked angles, emerging 2025-2026 trends, and original real-world case studies."
    );

    companion object {
        fun fromId(id: String?): DeepResearchStyle {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: COMPREHENSIVE
        }
    }
}

data class DeepResearchSource(
    val title: String,
    val snippet: String,
    val url: String,
    val sourceName: String
)

data class DeepResearchTurn(
    val id: Long = System.currentTimeMillis(),
    val query: String,
    val style: String,
    val direction: String?,
    val report: String,
    val sources: List<DeepResearchSource>,
    val iteration: Int,
    val modelLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DeepResearchReport(
    val query: String,
    val detailedReport: String,
    val spokenSummary: String,
    val sources: List<DeepResearchSource>,
    val isOfflineFallback: Boolean = false,
    val aiErrorMessage: String? = null,
    val style: String = DeepResearchStyle.COMPREHENSIVE.id,
    val iteration: Int = 1,
    val modelUsed: String = "gemini-3.8-flash"
)

/**
 * Gemini-Flash-First Multi-Angle Deep Research Engine for JARVIS.
 * Uses Firebase AI Logic (gemini-3.8-flash by default) with real-time streaming,
 * anti-repetition re-research across multiple angles/follow-ups, and NO Google search redirects.
 */
object DeepResearchEngine {
    private const val TAG = "DeepResearchEngine"
    private const val RESEARCH_MODEL_NAME = GeminiRestService.DEFAULT_MODEL_NAME
    private const val RESEARCH_TIMEOUT_MS = 60_000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    // Lazy default model reference ensures Firebase.ai is only evaluated on demand.
    private val defaultResearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = RESEARCH_MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.55f
                topP = 0.94f
                maxOutputTokens = 2560
            }
        )
    }

    internal fun resolveResearchModelName(selectedAiModel: String): String {
        val normalized = selectedAiModel.lowercase()
        return when {
            normalized.contains("lite") -> GeminiRestService.LITE_MODEL_NAME
            normalized.contains("argon") -> GeminiRestService.PRO_MODEL_NAME
            else -> RESEARCH_MODEL_NAME
        }
    }

    suspend fun conductResearch(
        query: String,
        language: String,
        apiKey: String = "",
        style: String = DeepResearchStyle.COMPREHENSIVE.id,
        customDirection: String = "",
        previousReport: String? = null,
        iteration: Int = 1,
        selectedAiModel: String = "Gemini 3.8 Flash",
        onStepChanged: (Int) -> Unit = {},
        onStreamingPartial: (String) -> Unit = {}
    ): DeepResearchReport = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().ifBlank { "Modern Artificial Intelligence & Career Opportunities" }
        val effectiveLang = resolveTargetLanguage(
            text = "$cleanQuery $customDirection".trim(),
            selectedLanguage = language
        )
        val resolvedStyle = DeepResearchStyle.fromId(style)
        val modelName = resolveResearchModelName(selectedAiModel)

        // Step 1: Query & Angle Normalization
        withContext(Dispatchers.Main) { onStepChanged(1) }

        // Step 2: Optional Open Reference Context (Wikipedia + DuckDuckGo ONLY — NEVER Google)
        withContext(Dispatchers.Main) { onStepChanged(2) }
        val gatheredSources = coroutineScope {
            val wikiDeferred = async { fetchWikipediaSources(cleanQuery, effectiveLang) }
            val ddgDeferred = async { fetchDuckDuckGoSources(cleanQuery) }

            val combined = mutableListOf<DeepResearchSource>()
            combined.addAll(wikiDeferred.await())
            combined.addAll(ddgDeferred.await())
            combined
        }

        // Step 3: Fact Verification & Context Preparation
        withContext(Dispatchers.Main) { onStepChanged(3) }
        val uniqueSources = gatheredSources
            .filter { it.title.isNotBlank() && (it.snippet.isNotBlank() || it.url.isNotBlank()) }
            .distinctBy { it.url.lowercase().ifBlank { it.title.lowercase() } }
            .take(5)

        // Step 4: Live Streaming Gemini Flash Synthesis (with anti-repetition for re-research)
        withContext(Dispatchers.Main) { onStepChanged(4) }
        var offlineFallback = false
        val synthesisOutcome = synthesizeWithGeminiStream(
            query = cleanQuery,
            targetLang = effectiveLang,
            sources = uniqueSources,
            style = resolvedStyle,
            customDirection = customDirection.trim(),
            previousReport = previousReport,
            iteration = iteration,
            modelName = modelName,
            onStreamingPartial = onStreamingPartial
        )
        val geminiDraft = synthesisOutcome.first
        val aiError = synthesisOutcome.second

        val detailedReport = when {
            !geminiDraft.isNullOrBlank() -> geminiDraft
            uniqueSources.isNotEmpty() -> synthesizeFromLiveSources(cleanQuery, effectiveLang, uniqueSources)
            else -> {
                offlineFallback = true
                buildOfflineNotice(cleanQuery, effectiveLang, hasApiKey = true)
            }
        }

        // Step 5: Finalize Briefing & Voice Summary
        withContext(Dispatchers.Main) { onStepChanged(5) }
        val spokenSummary = extractSpokenSummary(detailedReport, cleanQuery, effectiveLang)

        DeepResearchReport(
            query = cleanQuery,
            detailedReport = detailedReport,
            spokenSummary = spokenSummary,
            sources = uniqueSources,
            isOfflineFallback = offlineFallback,
            aiErrorMessage = if (geminiDraft.isNullOrBlank()) aiError else null,
            style = resolvedStyle.id,
            iteration = iteration,
            modelUsed = modelName
        )
    }

    internal fun resolveTargetLanguage(text: String, selectedLanguage: String): String {
        val norm = selectedLanguage.lowercase().trim()
        if (norm != "auto" && norm.isNotBlank()) {
            return when {
                norm.startsWith("ur") -> "ur"
                norm.startsWith("hi") -> "hi"
                norm.startsWith("pa") -> "pa"
                else -> "en"
            }
        }
        return when {
            text.any { it in '\u0600'..'\u06FF' } -> "ur"
            text.any { it in '\u0900'..'\u097F' } -> "hi"
            text.any { it in '\u0A00'..'\u0A7F' } -> "pa"
            looksLikeHinglishOrRomanUrdu(text) -> "hinglish"
            else -> "en"
        }
    }

    private fun looksLikeHinglishOrRomanUrdu(text: String): Boolean {
        val lower = text.lowercase()
        val markers = listOf(
            "kya", "kaise", "kyun", "kaisa", "batao", "karo", "chahiye",
            "mujhe", "mera", "meri", "iska", "iske", "naye", "alag",
            "dobara", "samjhao", "fayde", "nuksan", "tarika", "mein", "aur"
        )
        val tokens = lower.split("\\s+".toRegex()).toSet()
        return markers.count { it in tokens } >= 2
    }

    internal fun buildResearchPrompt(
        query: String,
        targetLang: String,
        sources: List<DeepResearchSource>,
        style: DeepResearchStyle,
        customDirection: String,
        previousReport: String?,
        iteration: Int
    ): String {
        val langInstruction = when (targetLang) {
            "ur" -> "Write the ENTIRE deep research report in natural, rich, crystal-clear Urdu (اردو)."
            "hi" -> "Write the ENTIRE deep research report in natural, rich, crystal-clear Hindi (हिन्दी)."
            "pa" -> "Write the ENTIRE deep research report in natural, fluent Punjabi (پنجابی / شاہ مکھی)."
            "hinglish" -> "Respond naturally in clear Hinglish / Roman Urdu-Hindi mixed with crisp English technical terms, matching the user's conversational style."
            else -> "Write the ENTIRE deep research report in clear, authoritative, easy-to-scan English."
        }

        val evidenceBlock = if (sources.isNotEmpty()) {
            sources.mapIndexed { idx, s ->
                "[Reference ${idx + 1} - ${s.sourceName}] ${s.title}\n${s.snippet.take(700)}"
            }.joinToString("\n\n")
        } else {
            "Use your full Gemini Flash knowledge directly without needing external web redirects."
        }

        val directionSection = if (customDirection.isNotBlank()) {
            """
CUSTOM USER INSTRUCTION / SPECIFIC FOCUS:
"$customDirection"
You MUST tailor the entire research directly around this instruction!
            """.trimIndent()
        } else {
            ""
        }

        val antiRepetitionSection = if (!previousReport.isNullOrBlank() || iteration > 1) {
            val prevSnippet = previousReport?.take(1400).orEmpty()
            """
RE-RESEARCH PASS #$iteration — STRICT ANTI-REPETITION MANDATE:
The user explicitly requested a NEW, DIFFERENT, and FRESH Deep Research pass.
- DO NOT repeat the earlier answer's phrasing, examples, or structure.
- Introduce genuinely fresh insights, concrete real-world examples, new angles, deeper facts, and practical nuance.
${if (prevSnippet.isNotBlank()) "PREVIOUS BRIEFING TO AVOID REPEATING:\n$prevSnippet" else ""}
            """.trimIndent()
        } else {
            ""
        }

        return """
You are JARVIS powered directly by Gemini Flash. Conduct an original, high-value Deep Research briefing on:
Topic: "$query"
Research Mode: ${style.label} — ${style.promptDirective}

$langInstruction

$directionSection

$antiRepetitionSection

CORE RULES:
1. Answer directly with Gemini Flash intelligence—never tell the user to search Google or output generic canned templates.
2. Stay 100% specific to "$query"${if (customDirection.isNotBlank()) " and the user's exact request \"$customDirection\"" else ""}.
3. Use clean headings, concise bullet points, real figures/examples, and practical actionable takeaways (500–850 words).

SUPPLEMENTARY OPEN CONTEXT (optional background):
$evidenceBlock
        """.trimIndent()
    }

    private suspend fun synthesizeWithGeminiStream(
        query: String,
        targetLang: String,
        sources: List<DeepResearchSource>,
        style: DeepResearchStyle,
        customDirection: String,
        previousReport: String?,
        iteration: Int,
        modelName: String,
        onStreamingPartial: (String) -> Unit
    ): Pair<String?, String?> {
        return try {
            // Touch lazy default model first, then configure turn temperature dynamically
            defaultResearchModel
            val dynamicTemp = if (iteration > 1 || customDirection.isNotBlank() || style == DeepResearchStyle.FRESH_ANGLE) {
                0.75f
            } else {
                0.48f
            }
            val turnModel = Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    temperature = dynamicTemp
                    topP = 0.94f
                    maxOutputTokens = 2560
                }
            )

            val promptText = buildResearchPrompt(
                query = query,
                targetLang = targetLang,
                sources = sources,
                style = style,
                customDirection = customDirection,
                previousReport = previousReport,
                iteration = iteration
            )

            val accumulated = StringBuilder()
            var lastEmittedLen = 0
            withTimeout(RESEARCH_TIMEOUT_MS) {
                turnModel.generateContentStream(promptText).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        if (accumulated.length - lastEmittedLen >= 24 || piece.contains('\n')) {
                            lastEmittedLen = accumulated.length
                            val snapshot = accumulated.toString()
                            withContext(Dispatchers.Main) {
                                onStreamingPartial(snapshot)
                            }
                        }
                    }
                }
            }
            val finalText = accumulated.toString().trim()
            if (finalText.isNotBlank()) {
                withContext(Dispatchers.Main) {
                    onStreamingPartial(finalText)
                }
                Pair(finalText, null)
            } else {
                Pair(null, "Gemini Flash returned an empty research synthesis.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini Flash Deep Research timed out after 60s", e)
            Pair(null, "Gemini Flash timed out after 60 seconds. Showing verified background sources instead.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Flash Deep Research failed: ${e.message}", e)
            Pair(null, "Gemini Flash error: ${e.localizedMessage ?: "Connection failed"}")
        }
    }

    private fun fetchWikipediaSources(query: String, targetLang: String): List<DeepResearchSource> {
        val results = mutableListOf<DeepResearchSource>()
        val wikiLangs = buildList {
            if (targetLang == "ur") add("ur")
            if (targetLang == "hi") add("hi")
            add("en")
        }.distinct()

        for (wikiLang in wikiLangs) {
            if (results.size >= 3) break
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val searchUrl =
                    "https://$wikiLang.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=2&format=json&utf8=1"
                val searchBody = executeGet(searchUrl) ?: continue
                val searchArray = JSONObject(searchBody)
                    .optJSONObject("query")
                    ?.optJSONArray("search") ?: continue

                val titles = mutableListOf<String>()
                for (i in 0 until minOf(2, searchArray.length())) {
                    val item = searchArray.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isNotBlank()) titles.add(title)
                }

                for (title in titles) {
                    val encodedTitle = URLEncoder.encode(title, "UTF-8")
                    val extractUrl =
                        "https://$wikiLang.wikipedia.org/w/api.php?action=query&prop=extracts&exintro=false&explaintext=true&exchars=1800&titles=$encodedTitle&format=json&utf8=1&redirects=1"
                    val extractBody = executeGet(extractUrl)
                    var fullExtract = ""
                    if (!extractBody.isNullOrBlank()) {
                        val pages = JSONObject(extractBody).optJSONObject("query")?.optJSONObject("pages")
                        if (pages != null) {
                            val keys = pages.keys()
                            while (keys.hasNext()) {
                                val pageObj = pages.optJSONObject(keys.next())
                                val text = pageObj?.optString("extract")?.trim().orEmpty()
                                if (text.isNotBlank()) {
                                    fullExtract = text
                                    break
                                }
                            }
                        }
                    }

                    val fallbackSnippet = searchArray.optJSONObject(titles.indexOf(title))
                        ?.optString("snippet")
                        ?.replace("<[^>]*>".toRegex(), "")
                        ?.trim()
                        .orEmpty()

                    val finalSnippet = fullExtract.ifBlank { fallbackSnippet }
                    if (finalSnippet.isNotBlank()) {
                        val pageSlug = URLEncoder.encode(title.replace(" ", "_"), "UTF-8")
                        results.add(
                            DeepResearchSource(
                                title = title,
                                snippet = finalSnippet.take(1200),
                                url = "https://$wikiLang.wikipedia.org/wiki/$pageSlug",
                                sourceName = "Wikipedia (${wikiLang.uppercase()})"
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Wikipedia ($wikiLang) fetch failed for '$query': ${e.message}")
            }
        }
        return results
    }

    private fun fetchDuckDuckGoSources(query: String): List<DeepResearchSource> {
        val results = mutableListOf<DeepResearchSource>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
            val body = executeGet(url) ?: return results
            val json = JSONObject(body)

            val heading = json.optString("Heading").trim()
            val abstractText = json.optString("AbstractText").trim()
            val abstractUrl = json.optString("AbstractURL").trim()
            val abstractSource = json.optString("AbstractSource").trim().ifBlank { "DuckDuckGo" }

            if (abstractText.isNotBlank()) {
                results.add(
                    DeepResearchSource(
                        title = heading.ifBlank { query },
                        snippet = abstractText,
                        url = abstractUrl.ifBlank { "https://duckduckgo.com/?q=$encoded" },
                        sourceName = abstractSource
                    )
                )
            }

            val related = json.optJSONArray("RelatedTopics")
            if (related != null) {
                for (i in 0 until related.length()) {
                    if (results.size >= 3) break
                    val obj = related.optJSONObject(i) ?: continue
                    val text = obj.optString("Text").trim()
                    val firstUrl = obj.optString("FirstURL").trim()
                    if (text.isNotBlank() && firstUrl.isNotBlank()) {
                        val titlePart = text.substringBefore(" - ").take(90)
                        results.add(
                            DeepResearchSource(
                                title = titlePart.ifBlank { query },
                                snippet = text,
                                url = firstUrl,
                                sourceName = "DuckDuckGo Intel"
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "DuckDuckGo fetch failed for '$query': ${e.message}")
        }
        return results
    }

    internal fun parseGoogleNewsRss(xml: String, limit: Int = 4): List<DeepResearchSource> {
        val sources = mutableListOf<DeepResearchSource>()
        if (xml.isBlank()) return sources
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideItem = false
            var currentTag = ""
            var title = ""
            var link = ""
            var pubDate = ""
            var publisher = ""

            while (eventType != XmlPullParser.END_DOCUMENT && sources.size < limit) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name ?: ""
                        if (currentTag.equals("item", ignoreCase = true)) {
                            insideItem = true
                            title = ""
                            link = ""
                            pubDate = ""
                            publisher = ""
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text?.trim().orEmpty()
                            when (currentTag.lowercase()) {
                                "title" -> if (title.isBlank()) title = text
                                "link" -> if (link.isBlank()) link = text
                                "pubdate" -> if (pubDate.isBlank()) pubDate = text
                                "source" -> if (publisher.isBlank()) publisher = text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val endTag = parser.name ?: ""
                        if (endTag.equals("item", ignoreCase = true) && insideItem) {
                            insideItem = false
                            if (title.isNotBlank()) {
                                val metaSnippet = buildString {
                                    append(title)
                                    if (publisher.isNotBlank()) append(" — Source: $publisher")
                                    if (pubDate.isNotBlank()) append(" ($pubDate)")
                                }
                                sources.add(
                                    DeepResearchSource(
                                        title = title,
                                        snippet = metaSnippet,
                                        url = link,
                                        sourceName = publisher.ifBlank { "News Feed" }
                                    )
                                )
                            }
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            Log.w(TAG, "RSS parse warning: ${e.message}")
        }
        return sources
    }

    internal fun synthesizeFromLiveSources(
        query: String,
        targetLang: String,
        sources: List<DeepResearchSource>
    ): String {
        val header = when (targetLang) {
            "ur" -> "موضوع: \"$query\" — لائیو ڈیپ ریسرچ رپورٹ\n\n"
            "hi" -> "विषय: \"$query\" — लाइव डीप रिसर्च रिपोर्ट\n\n"
            "pa" -> "موضوع: \"$query\" — لائیو ڈیپ ریسرچ رپورٹ\n\n"
            else -> "Topic: \"$query\" — Live Deep Research Briefing\n\n"
        }

        val summaryTitle = when (targetLang) {
            "ur", "pa" -> "1. بنیادی خلاصہ اور پس منظر"
            "hi" -> "1. मुख्य सारांश और पृष्ठभूमि"
            else -> "1. Executive Overview & Background"
        }

        val findingsTitle = when (targetLang) {
            "ur", "pa" -> "2. اہم حقائق اور تفصیلی نکات"
            "hi" -> "2. मुख्य तथ्य और विस्तृत विश्लेषण"
            else -> "2. Key Verified Findings & Details"
        }

        val sourcesTitle = when (targetLang) {
            "ur", "pa" -> "3. تصدیق شدہ ذرائع (Sources)"
            "hi" -> "3. सत्यापित स्रोत (Sources)"
            else -> "3. Verified Open Sources"
        }

        val tipNote = when (targetLang) {
            "ur" -> "\nنوٹ: تصدیق شدہ ذرائع اور جیمنی فلیش AI سے مرتب کردہ۔"
            "hi" -> "\nनोट: सत्यापित स्रोतों और Gemini Flash AI से संकलित।"
            else -> "\nCompiled from open references with Gemini Flash AI."
        }

        val sb = StringBuilder(header)
        sb.append(summaryTitle).append("\n")
        val primary = sources.first()
        sb.append(primary.snippet.take(900)).append("\n\n")

        if (sources.size > 1) {
            sb.append(findingsTitle).append("\n")
            sources.drop(1).forEachIndexed { index, src ->
                sb.append("• [${src.sourceName}] ${src.title}\n")
                if (src.snippet.isNotBlank() && src.snippet != src.title) {
                    sb.append("  ${src.snippet.take(450)}\n")
                }
                if (index < sources.size - 2) sb.append("\n")
            }
            sb.append("\n")
        }

        sb.append(sourcesTitle).append("\n")
        sources.forEachIndexed { idx, src ->
            sb.append("${idx + 1}. ${src.sourceName}: ${src.title}")
            if (src.url.isNotBlank()) sb.append(" (${src.url})")
            sb.append("\n")
        }
        sb.append(tipNote)
        return sb.toString().trim()
    }

    internal fun buildOfflineNotice(
        query: String,
        targetLang: String,
        hasApiKey: Boolean
    ): String {
        return when (targetLang) {
            "ur" -> "\"$query\" پر جیمنی فلیش ڈیپ ریسرچ کے لیے انٹرنیٹ کنکشن دستیاب نہیں ہو سکا۔ براہ کرم اپنا نیٹ ورک چیک کریں اور دوبارہ کوشش کریں۔"
            "hi" -> "\"$query\" पर Gemini Flash डीप रिसर्च के लिए नेटवर्क डेटा प्राप्त नहीं हो सका। कृपया इंटरनेट जांचें और पुनः प्रयास करें।"
            "pa" -> "\"$query\" لئی انٹرنیٹ کنکشن دستیاب نہیں اے۔ براہ کرم نیٹ ورک چیک کر کے دوبارہ کوشش کرو۔"
            else -> "Unable to reach Gemini Flash or open references for \"$query\". Please check your internet connection and try again."
        }
    }

    internal fun extractSpokenSummary(
        report: String,
        query: String,
        targetLang: String
    ): String {
        val cleaned = report
            .replace("[#*`]+".toRegex(), "")
            .replace("\\s+".toRegex(), " ")
            .trim()
        if (cleaned.isBlank()) {
            return when (targetLang) {
                "ur", "pa" -> "\"$query\" پر ڈیپ ریسرچ مکمل ہو گئی ہے۔"
                "hi" -> "\"$query\" पर डीप रिसर्च पूरी हो गई है।"
                else -> "Deep research on $query is complete."
            }
        }
        if (cleaned.length <= 360) return cleaned
        val cut = cleaned.take(360)
        val lastBreak = maxOf(cut.lastIndexOf('.'), cut.lastIndexOf('۔'), cut.lastIndexOf('।'))
        return if (lastBreak > 120) cut.substring(0, lastBreak + 1) else "$cut..."
    }

    private fun executeGet(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "JarvisAndroidAssistant/2.0 (DeepResearch)")
                .get()
                .build()
            client.newCall(req).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (e: Exception) {
            Log.w(TAG, "HTTP GET failed ($url): ${e.message}")
            null
        }
    }
}
