package com.example.service

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GeneratedDocumentOutput(
    val title: String,
    val docType: String,
    val markdownContent: String,
    val htmlContent: String,
    val pdfFile: File,
    val markdownFile: File
)

/**
 * Page 46: Document Studio Engine.
 * Generates structured Reports, Slide Decks + Speaker Notes, Resumes, Meeting Minutes, and Watermarked One-Pagers,
 * renders real multi-page Android PdfDocument PDFs, exports Markdown/HTML, and shares via FileProvider.
 */
object DocumentStudioEngine {

    val DOCUMENT_TYPES = listOf("REPORT", "SLIDES", "RESUME", "MINUTES", "ONE_PAGER")

    suspend fun draftDocumentMarkdown(
        title: String,
        docType: String,
        notesOrBrief: String
    ): String = withContext(Dispatchers.IO) {
        val cleanTitle = title.ifBlank { "JARVIS Executive Document" }
        val cleanBrief = notesOrBrief.ifBlank { "Strategic overview and key recommendations" }

        val prompt = when (docType.uppercase()) {
            "SLIDES" -> "Create a 5-slide presentation outline titled '$cleanTitle' based on: $cleanBrief. Include Slide Titles, 3 bullets per slide, and explicit Speaker Notes."
            "RESUME" -> "Create a clean, ATS-friendly tailored Resume / Cover Letter draft for '$cleanTitle' highlighting: $cleanBrief."
            "MINUTES" -> "Create formatted Executive Meeting Minutes for '$cleanTitle' covering Agenda, Key Decisions, and Action Items from: $cleanBrief."
            "ONE_PAGER" -> "Create a crisp single-page Executive Brief titled '$cleanTitle' covering Problem, Solution, Metrics, and Next Steps from: $cleanBrief."
            else -> "Create a structured multi-section Professional Report titled '$cleanTitle' with Executive Summary, Analysis, and Action Plan from: $cleanBrief."
        }

        try {
            val model = Firebase.ai.generativeModel(
                modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                generationConfig = generationConfig {
                    temperature = 0.45f
                    maxOutputTokens = 900
                }
            )
            val resp = withTimeout(18_000L) { model.generateContent(prompt) }
            val text = resp.text?.trim()
            if (!text.isNullOrBlank()) return@withContext text
        } catch (_: Throwable) {
            // Offline deterministic fallback below
        }

        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        when (docType.uppercase()) {
            "SLIDES" -> """
                # $cleanTitle (Slide Deck)
                Generated: $dateStr

                ## Slide 1: Vision & Objective
                - Core focus: $cleanBrief
                - Speaker Notes: Introduce the primary goal and expected impact in 30 seconds.

                ## Slide 2: Current Context & Insights
                - Key operational constraints and opportunities
                - Speaker Notes: Walk stakeholders through validated benchmarks.

                ## Slide 3: Execution Roadmap
                - Phase 1: Prototype & Baseline
                - Phase 2: Automation & Telemetry
                - Speaker Notes: Highlight resource milestones and delivery dates.
            """.trimIndent()
            "RESUME" -> """
                # $cleanTitle — Tailored Resume Draft
                Generated: $dateStr

                ## Professional Summary
                Results-driven specialist focused on $cleanBrief.

                ## Core Competencies
                - Architecture & Execution
                - Cross-functional Leadership
                - Rapid Delivery & Automation

                ## Key Achievements
                - Delivered measurable outcomes aligned with: $cleanBrief
            """.trimIndent()
            "MINUTES" -> """
                # Meeting Minutes: $cleanTitle
                Date: $dateStr

                ## Summary Notes
                $cleanBrief

                ## Decisions Recorded
                - Approved next delivery milestone

                ## Action Items
                - [ ] Finalize follow-up review and circulate PDF summary
            """.trimIndent()
            else -> """
                # $cleanTitle
                Document Type: ${docType.uppercase()} | Date: $dateStr

                ## Executive Summary
                $cleanBrief

                ## Key Findings & Recommendations
                1. Align milestones with measurable KPIs.
                2. Automate repetitive reporting pipelines.
                3. Review execution checkpoints weekly.
            """.trimIndent()
        }
    }

    fun convertMarkdownToHtml(title: String, markdown: String): String {
        val escapedBody = markdown
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .lines()
            .joinToString("\n") { line ->
                when {
                    line.startsWith("# ") -> "<h1>${line.drop(2)}</h1>"
                    line.startsWith("## ") -> "<h2>${line.drop(3)}</h2>"
                    line.startsWith("### ") -> "<h3>${line.drop(4)}</h3>"
                    line.startsWith("- ") -> "<li>${line.drop(2)}</li>"
                    line.isBlank() -> "<br/>"
                    else -> "<p>$line</p>"
                }
            }
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="utf-8"><title>$title</title>
            <style>body{font-family:sans-serif;max-width:760px;margin:32px auto;line-height:1.55;color:#111827;}h1,h2{color:#0f172a;}</style>
            </head>
            <body>$escapedBody</body>
            </html>
        """.trimIndent()
    }

    fun exportPdfAndMarkdown(
        context: Context,
        title: String,
        docType: String,
        markdownContent: String,
        watermarkText: String = ""
    ): GeneratedDocumentOutput {
        val outDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir,
            "jarvis_docs"
        ).apply { mkdirs() }

        val slug = title.lowercase(Locale.US)
            .replace("[^a-z0-9]+".toRegex(), "_")
            .trim('_')
            .ifBlank { "jarvis_doc" }
            .take(36)
        val stamp = System.currentTimeMillis()

        val mdFile = File(outDir, "${slug}_$stamp.md")
        mdFile.writeText(markdownContent)

        val pdfFile = File(outDir, "${slug}_$stamp.pdf")
        renderNativePdf(
            targetFile = pdfFile,
            title = title.ifBlank { "JARVIS Document" },
            subtitle = "$docType • ${SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())}",
            bodyText = markdownContent,
            watermarkText = watermarkText.trim()
        )

        val html = convertMarkdownToHtml(title, markdownContent)
        return GeneratedDocumentOutput(
            title = title,
            docType = docType,
            markdownContent = markdownContent,
            htmlContent = html,
            pdfFile = pdfFile,
            markdownFile = mdFile
        )
    }

    fun renderNativePdf(
        targetFile: File,
        title: String,
        subtitle: String,
        bodyText: String,
        watermarkText: String = ""
    ) {
        val pageWidth = 595 // A4 pt width
        val pageHeight = 842 // A4 pt height
        val marginX = 48f
        val maxTextWidth = pageWidth - marginX * 2

        val titlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(0, 140, 175)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.rgb(17, 24, 39)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(31, 41, 55)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val watermarkPaint = Paint().apply {
            color = Color.argb(32, 100, 116, 139)
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }

        var pdf: PdfDocument? = null
        try {
            pdf = PdfDocument()
            val wrappedLines = wrapLinesForPdf(bodyText, bodyPaint, maxTextWidth)
            var pageNum = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            var page = pdf.startPage(pageInfo)
            var canvas = page.canvas

            fun drawWatermark(c: android.graphics.Canvas) {
                if (watermarkText.isNotBlank()) {
                    c.save()
                    c.rotate(-35f, pageWidth / 2f, pageHeight / 2f)
                    c.drawText(watermarkText.uppercase(), 90f, pageHeight / 2f, watermarkPaint)
                    c.restore()
                }
            }

            drawWatermark(canvas)
            var y = 60f
            canvas.drawText(title.take(64), marginX, y, titlePaint)
            y += 18f
            canvas.drawText(subtitle, marginX, y, subtitlePaint)
            y += 24f

            for (rawLine in wrappedLines) {
                if (y > pageHeight - 56f) {
                    pdf.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                    page = pdf.startPage(pageInfo)
                    canvas = page.canvas
                    drawWatermark(canvas)
                    y = 56f
                }
                val isHeading = rawLine.startsWith("#")
                val display = rawLine.trimStart('#', ' ')
                canvas.drawText(display, marginX, y, if (isHeading) headingPaint else bodyPaint)
                y += if (isHeading) 20f else 15.5f
            }

            pdf.finishPage(page)
            FileOutputStream(targetFile).use { fos ->
                pdf.writeTo(fos)
            }
        } catch (_: Throwable) {
            writePureKotlinFallbackPdf(targetFile, title, subtitle, bodyText, watermarkText)
        } finally {
            try {
                pdf?.close()
            } catch (_: Throwable) {
            }
        }
    }

    private fun writePureKotlinFallbackPdf(
        targetFile: File,
        title: String,
        subtitle: String,
        bodyText: String,
        watermarkText: String
    ) {
        fun esc(s: String): String = s
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")
            .filter { it.code in 32..126 }

        val contentLines = mutableListOf<String>()
        if (watermarkText.isNotBlank()) {
            contentLines.add("BT /F1 10 Tf 50 790 Td (${esc("WATERMARK: " + watermarkText.uppercase())}) Tj ET")
        }
        contentLines.add("BT /F1 16 Tf 50 760 Td (${esc(title.take(70))}) Tj ET")
        contentLines.add("BT /F1 10 Tf 50 740 Td (${esc(subtitle.take(80))}) Tj ET")
        var y = 710
        for (line in bodyText.lines().take(36)) {
            if (y < 60) break
            contentLines.add("BT /F1 10 Tf 50 $y Td (${esc(line.take(85))}) Tj ET")
            y -= 16
        }
        val streamStr = contentLines.joinToString("\n")
        val objects = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n",
            "4 0 obj\n<< /Length ${streamStr.toByteArray(Charsets.US_ASCII).size} >>\nstream\n$streamStr\nendstream\nendobj\n",
            "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n"
        )
        val sb = StringBuilder("%PDF-1.4\n")
        val offsets = mutableListOf<Int>()
        for (obj in objects) {
            offsets.add(sb.length)
            sb.append(obj)
        }
        val xrefOffset = sb.length
        sb.append("xref\n0 ${objects.size + 1}\n0000000000 65535 f \n")
        for (off in offsets) {
            sb.append(String.format(Locale.US, "%010d 00000 n \n", off))
        }
        sb.append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
        targetFile.writeBytes(sb.toString().toByteArray(Charsets.US_ASCII))
    }

    private fun wrapLinesForPdf(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        for (paragraph in text.lines()) {
            if (paragraph.isBlank()) {
                result.add("")
                continue
            }
            val words = paragraph.split(" ")
            val line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    line.clear()
                    line.append(candidate)
                } else {
                    if (line.isNotEmpty()) result.add(line.toString())
                    line.clear()
                    line.append(word)
                }
            }
            if (line.isNotEmpty()) result.add(line.toString())
        }
        return result
    }

    fun buildSharePdfIntent(context: Context, pdfFile: File, title: String): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
