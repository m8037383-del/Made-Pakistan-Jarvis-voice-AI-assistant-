package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CrmClientEntity
import com.example.data.model.McpAuditLogEntity
import com.example.data.model.MeetingSessionEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.StudioDocumentEntity
import com.example.data.model.VideoSummaryEntity
import com.example.data.model.WebhookExecutionEntity
import com.example.data.model.WebhookWorkflowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvancedModulesDao {
    // Page 42: MCP Audit Logs
    @Query("SELECT * FROM mcp_audit_logs ORDER BY timestamp DESC LIMIT 50")
    fun getMcpAuditLogs(): Flow<List<McpAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMcpAuditLog(log: McpAuditLogEntity): Long

    // Page 43: Webhooks & Automation
    @Query("SELECT * FROM webhook_workflows ORDER BY createdAt DESC")
    fun getWebhookWorkflows(): Flow<List<WebhookWorkflowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebhookWorkflow(workflow: WebhookWorkflowEntity): Long

    @Delete
    suspend fun deleteWebhookWorkflow(workflow: WebhookWorkflowEntity)

    @Query("SELECT * FROM webhook_executions ORDER BY timestamp DESC LIMIT 50")
    fun getWebhookExecutions(): Flow<List<WebhookExecutionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebhookExecution(execution: WebhookExecutionEntity): Long

    // Page 44: Freelance CRM
    @Query("SELECT * FROM crm_clients ORDER BY deadlineMillis ASC")
    fun getCrmClients(): Flow<List<CrmClientEntity>>

    @Query("SELECT * FROM crm_clients ORDER BY deadlineMillis ASC")
    suspend fun getCrmClientsOnce(): List<CrmClientEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrmClient(client: CrmClientEntity): Long

    @Update
    suspend fun updateCrmClient(client: CrmClientEntity)

    @Delete
    suspend fun deleteCrmClient(client: CrmClientEntity)

    // Page 45: E-Commerce Price Watch & Orders
    @Query("SELECT * FROM price_watch_orders ORDER BY createdAt DESC")
    fun getPriceWatchOrders(): Flow<List<PriceWatchOrderEntity>>

    @Query("SELECT * FROM price_watch_orders ORDER BY createdAt DESC")
    suspend fun getPriceWatchOrdersOnce(): List<PriceWatchOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceWatchOrder(item: PriceWatchOrderEntity): Long

    @Delete
    suspend fun deletePriceWatchOrder(item: PriceWatchOrderEntity)

    // Page 46: Document Studio
    @Query("SELECT * FROM studio_documents ORDER BY createdAt DESC")
    fun getStudioDocuments(): Flow<List<StudioDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudioDocument(doc: StudioDocumentEntity): Long

    @Delete
    suspend fun deleteStudioDocument(doc: StudioDocumentEntity)

    // Page 47: Meeting Copilot
    @Query("SELECT * FROM meeting_sessions ORDER BY timestamp DESC")
    fun getMeetingSessions(): Flow<List<MeetingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeetingSession(session: MeetingSessionEntity): Long

    @Query("DELETE FROM meeting_sessions WHERE id = :sessionId")
    suspend fun deleteMeetingSessionById(sessionId: Long)

    @Query("DELETE FROM meeting_sessions")
    suspend fun wipeAllMeetingSessions()

    // Page 48: Video & Podcast Deep-Dive
    @Query("SELECT * FROM video_summaries ORDER BY timestamp DESC")
    fun getVideoSummaries(): Flow<List<VideoSummaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoSummary(summary: VideoSummaryEntity): Long

    @Delete
    suspend fun deleteVideoSummary(summary: VideoSummaryEntity)
}
