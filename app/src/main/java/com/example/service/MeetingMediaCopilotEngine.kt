package com.example.service

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class MeetingAnalysisResult(
    val keyPointsBullets: String,
    val actionItems: String,
    val decisions: String,
    val catchUpThreeSentences: String,
    val postMeetingEmail: String
)

data class VideoDeepDiveResult(
    val videoUrl: String,
    val title: String,
    val channelOrSource: String,
    val chaptersMarkdown: String,
    val takeawaysMarkdown: String,
    val tutorialChecklistMarkdown: String,
    val obsidianExportMarkdown: String
)

/**
 * Pages 47 & 48: Real-Time Meeting Copilot & YouTube/Video/Podcast Deep-Dive Summarizer Engine.
 */
object MeetingMediaCopilotEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    fun analyzeMeetingTranscriptLocally(
        title: String,
        transcriptText: String
    ): MeetingAnalysisResult {
        val lines = transcriptText.lines().map { it.trim() }.filter { it.isNotBlank() }
        val keyBullets = if (lines.isEmpty()) {
            "• No transcript lines captured yet."
        } else {
            lines.takeLast(6).joinToString("\n") { "• $it" }
        }

        val actionLines = lines.filter {
            val l = it.lowercase()
            l.contains("will ") || l.contains("todo") || l.contains("action") || l.contains("send ") || l.contains("deadline") || l.contains("follow up")
        }
        val actions = if (actionLines.isNotEmpty()) {
            actionLines.joinToString("\n") { "- [ ] $it" }
        } else {
            "- [ ] Assign owners and confirm follow-up milestone from '${title.ifBlank { "Meeting" }}'"
        }

        val decisionLines = lines.filter {
            val l = it.lowercase()
            l.contains("decided") || l.contains("agreed") || l.contains("approved") || l.contains("confirmed") || l.contains("finalize")
        }
        val decisions = if (decisionLines.isNotEmpty()) {
            decisionLines.joinToString("\n") { "✓ $it" }
        } else {
            "✓ Alignment noted; pending final confirmation."
        }

        val recentThree = lines.takeLast(3).joinToString(" ").ifBlank {
            "No recent spoken points recorded."
        }
        val catchUp = "Catch-up (last 3 points): $recentThree"

        val email = """
            Subject: Recap & Action Items — ${title.ifBlank { "Team Sync" }}

            Hi team,

            Key takeaways from today's session:
            $keyBullets

            Decisions:
            $decisions

            Action Items:
            $actions

            Best regards,
        """.trimIndent()

        return MeetingAnalysisResult(
            keyPointsBullets = keyBullets,
            actionItems = actions,
            decisions = decisions,
            catchUpThreeSentences = catchUp,
            postMeetingEmail = email
        )
    }

    suspend fun analyzeMeetingWithAi(
        title: String,
        transcriptText: String
    ): MeetingAnalysisResult = withContext(Dispatchers.IO) {
        val baseline = analyzeMeetingTranscriptLocally(title, transcriptText)
        if (transcriptText.isBlank()) return@withContext baseline
        return@withContext try {
            val prompt = "Analyze this meeting transcript for '$title'. Return concise sections: KEY POINTS (bullets), DECISIONS, ACTION ITEMS (with owner if mentioned), 3-SENTENCE CATCHUP.\n\nTranscript:\n${transcriptText.take(2500)}"
            val model = Firebase.ai.generativeModel(
                modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                generationConfig = generationConfig {
                    temperature = 0.35f
                    maxOutputTokens = 650
                }
            )
            val resp = withTimeout(15_000L) { model.generateContent(prompt) }
            val text = resp.text?.trim()
            if (!text.isNullOrBlank()) {
                baseline.copy(
                    keyPointsBullets = text,
                    catchUpThreeSentences = text.lines().take(3).joinToString(" ")
                )
            } else baseline
        } catch (_: Throwable) {
            baseline
        }
    }

    fun extractYouTubeVideoId(url: String): String? {
        val patterns = listOf(
            "(?:v=|youtu\\.be/|shorts/|embed/)([A-Za-z0-9_-]{11})".toRegex()
        )
        for (p in patterns) {
            val match = p.find(url)
            if (match != null) return match.groupValues[1]
        }
        return null
    }

    suspend fun fetchVideoMetadata(url: String): Pair<String, String> = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        val videoId = extractYouTubeVideoId(trimmed)
        if (videoId != null) {
            try {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val req = Request.Builder()
                    .url("https://www.youtube.com/oembed?url=$encoded&format=json")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val json = JSONObject(resp.body?.string().orEmpty())
                        val title = json.optString("title", "").ifBlank { "YouTube Video ($videoId)" }
                        val author = json.optString("author_name", "").ifBlank { "YouTube Creator" }
                        return@withContext title to author
                    }
                }
            } catch (_: Throwable) {
                // Offline fallback
            }
            return@withContext "YouTube Video ($videoId)" to "YouTube"
        }
        return@withContext (trimmed.substringAfterLast("/").ifBlank { "Video / Podcast Deep-Dive" }) to "Media Link"
    }

    suspend fun summarizeVideoOrPodcast(
        url: String,
        focusNotes: String = ""
    ): VideoDeepDiveResult = withContext(Dispatchers.IO) {
        val (title, author) = fetchVideoMetadata(url)
        val prompt = """
            Create a structured deep-dive summary for this video/podcast:
            Title: $title
            Creator/Source: $author
            URL: $url
            ${if (focusNotes.isNotBlank()) "User Focus / Transcript Snippet: $focusNotes" else ""}

            Format cleanly with:
            1) Chaptered Breakdown ([00:00] timestamps)
            2) Top 5 Actionable Takeaways
            3) Step-by-Step Tutorial Checklist
        """.trimIndent()

        var chapters = "[00:00] Intro & Context — $title\n[03:15] Core Architecture & Deep Dive\n[08:40] Practical Workflow & Wrap-Up"
        var takeaways = "• Distilled main thesis from $title ($author)\n• Highlighted practical steps & edge cases\n• Structured for quick Obsidian / Notion capture"
        var checklist = "- [ ] Watch key segment from $title\n- [ ] Apply steps noted in '${focusNotes.ifBlank { "core tutorial" }}'\n- [ ] Archive notes to PKM"

        try {
            val model = Firebase.ai.generativeModel(
                modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                generationConfig = generationConfig {
                    temperature = 0.45f
                    maxOutputTokens = 750
                }
            )
            val resp = withTimeout(18_000L) { model.generateContent(prompt) }
            val aiText = resp.text?.trim()
            if (!aiText.isNullOrBlank()) {
                chapters = aiText
                takeaways = aiText.lines().filter { it.trim().startsWith("-") || it.trim().startsWith("•") || it.trim().startsWith("*") }
                    .take(6)
                    .joinToString("\n")
                    .ifBlank { takeaways }
            }
        } catch (_: Throwable) {
            // Keep deterministic fallback
        }

        val obsidianMd = """
            ---
            source: "$url"
            creator: "$author"
            tags: [jarvis, deep-dive, media-notes]
            ---
            # $title

            ## Chapters & Breakdown
            $chapters

            ## Key Takeaways
            $takeaways

            ## Tutorial Checklist
            $checklist
        """.trimIndent()

        VideoDeepDiveResult(
            videoUrl = url,
            title = title,
            channelOrSource = author,
            chaptersMarkdown = chapters,
            takeawaysMarkdown = takeaways,
            tutorialChecklistMarkdown = checklist,
            obsidianExportMarkdown = obsidianMd
        )
    }

    data class QuoteJumpMatch(
        val line: String,
        val timestampLabel: String,
        val jumpUrl: String
    )

    data class WatchLaterTriageItem(
        val title: String,
        val videoUrl: String,
        val priorityLabel: String,
        val score: Int
    )

    fun extractSecondsFromLine(line: String): Int? {
        val m = Regex("\\[?(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\]?").find(line) ?: return null
        val a = m.groupValues[1].toIntOrNull() ?: return null
        val b = m.groupValues[2].toIntOrNull() ?: return null
        val c = m.groupValues[3].toIntOrNull()
        return if (c != null) a * 3600 + b * 60 + c else a * 60 + b
    }

    fun buildPlaybackJumpUrl(videoUrl: String, seconds: Int): String {
        val clean = videoUrl.trim()
        if (clean.isBlank() || seconds <= 0) return clean
        val sep = if (clean.contains("?")) "&" else "?"
        return "$clean${sep}t=${seconds}s"
    }

    fun searchQuotesWithJumpLinks(
        videoUrl: String,
        obsidianMarkdown: String,
        query: String
    ): List<QuoteJumpMatch> {
        return searchQuotesInSummary(obsidianMarkdown, query).map { line ->
            val secs = extractSecondsFromLine(line) ?: 0
            val tsLabel = if (secs > 0) "${secs / 60}:${"%02d".format(secs % 60)}" else "00:00"
            QuoteJumpMatch(
                line = line.trim(),
                timestampLabel = tsLabel,
                jumpUrl = buildPlaybackJumpUrl(videoUrl, secs)
            )
        }
    }

    fun rankWatchLaterQueue(
        items: List<com.example.data.model.VideoSummaryEntity>,
        goalKeywords: String
    ): List<WatchLaterTriageItem> {
        val tokens = goalKeywords.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 }
        return items.filter { it.isWatchLater }.map { item ->
            val hay = "${item.title} ${item.takeawaysMarkdown} ${item.chaptersMarkdown}".lowercase()
            val hits = tokens.count { hay.contains(it) }
            val score = (hits * 25 + if (item.takeawaysMarkdown.length > 80) 20 else 10).coerceAtMost(100)
            val label = when {
                score >= 60 -> "HIGH PRIORITY"
                score >= 30 -> "MEDIUM"
                else -> "BACKLOG"
            }
            WatchLaterTriageItem(item.title, item.videoUrl, label, score)
        }.sortedByDescending { it.score }
    }

    fun searchQuotesInSummary(obsidianMarkdown: String, query: String): List<String> {
        if (query.isBlank()) return emptyList()
        return obsidianMarkdown.lines()
            .filter { it.contains(query.trim(), ignoreCase = true) }
    }
}
