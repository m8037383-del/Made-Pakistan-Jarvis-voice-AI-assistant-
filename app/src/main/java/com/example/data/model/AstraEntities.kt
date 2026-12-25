package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Proactive always-on personal AI agent ("Dot") inspired by ChatGPT Dots for mobile.
 * Operates over local on-device records (Notes, Reminders, Price Watch, CRM) with
 * human-in-the-loop approval check-ins.
 */
@Entity(tableName = "astra_dots")
data class AstraDotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val roleBadge: String,
    val emoji: String = "✦",
    val goal: String,
    val autonomyMode: String = "CHECK_IN", // CHECK_IN | AUTO_LOCAL
    val connectedToolsCsv: String = "NOTES,REMINDERS,PRICE_WATCH,CRM",
    val scheduleLabel: String = "On check-in",
    val isEnabled: Boolean = true,
    val lastCheckInMillis: Long = 0L,
    val lastSummary: String = "",
    val notesContext: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Activity / approval check-in emitted by an [AstraDotEntity].
 */
@Entity(tableName = "astra_dot_activities")
data class AstraDotActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dotId: Long,
    val dotName: String,
    val kind: String = "INFO", // INFO | APPROVAL_NEEDED | COMPLETED | ALERT
    val title: String,
    val detail: String,
    val suggestedAction: String = "",
    val status: String = "OPEN", // OPEN | APPROVED | DISMISSED
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * ChatGPT Projects workspace bundling ongoing chats, custom instructions, and reference notes.
 */
@Entity(tableName = "astra_projects")
data class AstraProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val customInstructions: String = "",
    val referenceNotes: String = "",
    val isPinned: Boolean = false,
    val isActive: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Persistent Long-Run / Long-Horizon reasoning task for GPT-6.3 Astra mode.
 */
@Entity(tableName = "astra_long_runs")
data class AstraLongRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goal: String,
    val status: String = "IDLE", // IDLE | RUNNING | PAUSED | COMPLETED | FAILED
    val progressPercent: Int = 0,
    val currentStep: Int = 0,
    val totalSteps: Int = 5,
    val stepsLog: String = "",
    val finalOutput: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
