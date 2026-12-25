package com.example.service

import com.example.data.model.CrmClientEntity
import com.example.data.model.PriceWatchOrderEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

data class CrmAlertSummary(
    val overdueClients: List<CrmClientEntity>,
    val dueSoonClients: List<CrmClientEntity>,
    val totalPendingAmount: Double,
    val totalPaidAmount: Double
)

data class CommerceGuardReport(
    val priceDropHits: List<PriceWatchOrderEntity>,
    val returningSoonItems: List<PriceWatchOrderEntity>,
    val totalTrackedSpend: Double,
    val monthlyBudgetCap: Double,
    val isOverBudgetCap: Boolean
)

/**
 * Pages 44 & 45: Freelance Mini-CRM Assistant & E-Commerce / Price Watch / Order Guard Engine.
 */
object FreelanceCommerceEngine {

    fun analyzeCrmPortfolio(
        clients: List<CrmClientEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): CrmAlertSummary {
        val threeDaysMillis = TimeUnit.DAYS.toMillis(3)
        val overdue = clients.filter {
            it.invoiceStatus.equals("OVERDUE", true) ||
                (!it.invoiceStatus.equals("PAID", true) && it.deadlineMillis in 1 until nowMillis)
        }
        val dueSoon = clients.filter {
            !it.invoiceStatus.equals("PAID", true) &&
                it.deadlineMillis in nowMillis..(nowMillis + threeDaysMillis)
        }
        val pendingSum = clients.filter { !it.invoiceStatus.equals("PAID", true) }.sumOf { it.rateOrBudget }
        val paidSum = clients.filter { it.invoiceStatus.equals("PAID", true) }.sumOf { it.rateOrBudget }
        return CrmAlertSummary(
            overdueClients = overdue,
            dueSoonClients = dueSoon,
            totalPendingAmount = pendingSum,
            totalPaidAmount = paidSum
        )
    }

    suspend fun draftClientFollowUpOrSow(
        client: CrmClientEntity,
        draftType: String // "SOW" or "STATUS_EMAIL"
    ): String = withContext(Dispatchers.IO) {
        val prompt = if (draftType.equals("SOW", true)) {
            "Write a clean freelance Statement of Work (SOW) for client '${client.clientName}', project '${client.projectTitle}', budget ${client.currency} ${client.rateOrBudget}, call notes: '${client.callNotes}'. Include Scope, Milestones, and Payment Terms."
        } else {
            "Write a concise, polite freelance status update & invoice reminder email to '${client.clientName}' for '${client.projectTitle}' (${client.currency} ${client.rateOrBudget}, status: ${client.invoiceStatus})."
        }
        try {
            val model = Firebase.ai.generativeModel(
                modelName = GeminiRestService.DEFAULT_MODEL_NAME,
                generationConfig = generationConfig {
                    temperature = 0.5f
                    maxOutputTokens = 480
                }
            )
            val resp = withTimeout(15_000L) { model.generateContent(prompt) }
            val text = resp.text?.trim()
            if (!text.isNullOrBlank()) return@withContext text
        } catch (_: Throwable) {
            // Fall through to deterministic template
        }

        if (draftType.equals("SOW", true)) {
            """
            # Statement of Work — ${client.projectTitle}
            **Client:** ${client.clientName}
            **Investment:** ${client.currency} ${"%.2f".format(client.rateOrBudget)}

            ## 1. Scope & Deliverables
            - Core execution for ${client.projectTitle}
            - Notes captured: ${client.callNotes.ifBlank { "Kickoff & milestone review" }}

            ## 2. Milestones & Payment Schedule
            - 50% Kickoff Deposit
            - 50% Upon Final Handoff & Sign-Off
            """.trimIndent()
        } else {
            """
            Subject: Project Status & Billing Update — ${client.projectTitle}

            Hi ${client.clientName},

            Here is a quick status update on ${client.projectTitle}. Current deliverables are progressing on schedule (${client.callNotes.ifBlank { "awaiting next milestone review" }}).

            Billing Status: ${client.invoiceStatus} (${client.currency} ${"%.2f".format(client.rateOrBudget)})
            ${if (client.renewalHint.isNotBlank()) "Upcoming Renewal: ${client.renewalHint}\n" else ""}
            Please let me know if you need any adjustments.

            Best regards,
            """.trimIndent()
        }
    }

    fun detectCourierCarrier(trackingNumber: String): String {
        val cleaned = trackingNumber.trim().uppercase()
        if (cleaned.isBlank()) return "Manual / Pending"
        return when {
            cleaned.startsWith("1Z") -> "UPS"
            cleaned.startsWith("9400") || cleaned.startsWith("9205") || cleaned.startsWith("9361") -> "USPS"
            cleaned.matches(Regex("^\\d{12,15}$")) -> "FedEx"
            cleaned.matches(Regex("^\\d{10}$")) || cleaned.startsWith("JD") -> "DHL Express"
            cleaned.startsWith("TCS") -> "TCS Courier"
            cleaned.startsWith("LE") || cleaned.startsWith("KI") -> "Leopards Courier"
            else -> "Global Parcel Carrier"
        }
    }

    fun daysRemaining(deadlineMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        if (deadlineMillis <= 0L) return -1
        val diff = deadlineMillis - nowMillis
        return ceil(diff.toDouble() / TimeUnit.DAYS.toMillis(1)).toInt()
    }

    fun evaluateCommerceGuard(
        items: List<PriceWatchOrderEntity>,
        monthlyBudgetCap: Double,
        nowMillis: Long = System.currentTimeMillis()
    ): CommerceGuardReport {
        val priceDrops = items.filter { it.targetPrice > 0.0 && it.currentPrice <= it.targetPrice }
        val returningSoon = items.filter {
            val days = daysRemaining(it.returnDeadlineMillis, nowMillis)
            days in 0..7
        }
        val totalSpend = items.sumOf { it.currentPrice }
        return CommerceGuardReport(
            priceDropHits = priceDrops,
            returningSoonItems = returningSoon,
            totalTrackedSpend = totalSpend,
            monthlyBudgetCap = monthlyBudgetCap,
            isOverBudgetCap = monthlyBudgetCap > 0.0 && totalSpend > monthlyBudgetCap
        )
    }

    fun buildComparisonMatrix(items: List<PriceWatchOrderEntity>): String {
        if (items.isEmpty()) return "Add at least 2 tracked products to generate a comparison matrix."
        return buildString {
            appendLine("| Product | Store | Price | Target | Status |")
            appendLine("|---|---|---|---|---|")
            items.take(5).forEach { item ->
                val hit = if (item.targetPrice > 0 && item.currentPrice <= item.targetPrice) "BUY NOW" else "WATCH"
                appendLine("| ${item.itemName} | ${item.storeName} | ${item.currency} ${item.currentPrice} | ${item.targetPrice} | $hit |")
            }
        }.trim()
    }
}
