package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mcp_audit_logs")
data class McpAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serverName: String,
    val toolName: String,
    val dryRunPayload: String,
    val status: String,
    val latencyMs: Long = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "webhook_workflows")
data class WebhookWorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val provider: String, // n8n, Make, Custom
    val endpointUrl: String,
    val hmacSecret: String = "",
    val payloadTemplate: String = "{\"event\":\"jarvis_trigger\"}",
    val scheduleHint: String = "Manual",
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "webhook_executions")
data class WebhookExecutionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workflowName: String,
    val endpointUrl: String,
    val httpStatus: Int,
    val signatureHeader: String,
    val attemptCount: Int,
    val responseSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "crm_clients")
data class CrmClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val projectTitle: String,
    val rateOrBudget: Double,
    val currency: String = "USD",
    val deadlineMillis: Long,
    val invoiceStatus: String = "PENDING", // PENDING, OVERDUE, PAID
    val callNotes: String = "",
    val renewalHint: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "price_watch_orders")
data class PriceWatchOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val storeName: String,
    val currentPrice: Double,
    val targetPrice: Double,
    val currency: String = "USD",
    val trackingNumber: String = "",
    val detectedCarrier: String = "",
    val returnDeadlineMillis: Long = 0L,
    val warrantyExpiryMillis: Long = 0L,
    val receiptNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "studio_documents")
data class StudioDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val docType: String, // REPORT, SLIDES, RESUME, MINUTES, ONE_PAGER
    val markdownContent: String,
    val pdfFilePath: String = "",
    val watermarkText: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meeting_sessions")
data class MeetingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val transcriptBullets: String,
    val actionItems: String,
    val decisions: String,
    val followUpEmail: String = "",
    val isOffTheRecord: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_summaries")
data class VideoSummaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoUrl: String,
    val title: String,
    val chaptersMarkdown: String,
    val takeawaysMarkdown: String,
    val obsidianExportMarkdown: String,
    val isWatchLater: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
