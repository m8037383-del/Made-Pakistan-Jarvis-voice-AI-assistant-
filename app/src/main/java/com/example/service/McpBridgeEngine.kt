package com.example.service

import com.example.data.dao.AdvancedModulesDao
import com.example.data.model.McpAuditLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class McpConnectorSpec(
    val id: String,
    val name: String,
    val endpointUrl: String,
    val toolName: String,
    val requiredFields: List<String>,
    val sampleArgsJson: String
)

data class McpPingResult(
    val connectorId: String,
    val healthy: Boolean,
    val latencyMs: Long,
    val detail: String
)

data class McpDryRunPreview(
    val serverName: String,
    val toolName: String,
    val validatedPayloadJson: String,
    val isValid: Boolean,
    val validationErrors: List<String>
)

/**
 * Page 42: MCP & External Tool Bridges Engine.
 * Supports connector registry (Slack, Notion, GitHub, Linear, Custom MCP), JSON Schema validation,
 * live endpoint health/ping checks, Dry-Run confirmation previews, and persistent Audit Logs.
 */
class McpBridgeEngine(
    private val dao: AdvancedModulesDao? = null
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    companion object {
        val BUILTIN_CONNECTORS = listOf(
            McpConnectorSpec(
                id = "github_mcp",
                name = "GitHub MCP",
                endpointUrl = "https://api.github.com",
                toolName = "create_issue_or_comment",
                requiredFields = listOf("repo", "title"),
                sampleArgsJson = "{\"repo\":\"owner/jarvis-app\",\"title\":\"Automated audit note\",\"body\":\"Verified via JARVIS MCP\"}"
            ),
            McpConnectorSpec(
                id = "notion_mcp",
                name = "Notion MCP",
                endpointUrl = "https://api.notion.com/v1",
                toolName = "append_workspace_page",
                requiredFields = listOf("database_id", "title"),
                sampleArgsJson = "{\"database_id\":\"db_notes\",\"title\":\"Executive Briefing\",\"status\":\"Draft\"}"
            ),
            McpConnectorSpec(
                id = "slack_mcp",
                name = "Slack MCP",
                endpointUrl = "https://slack.com/api/api.test",
                toolName = "post_channel_message",
                requiredFields = listOf("channel", "text"),
                sampleArgsJson = "{\"channel\":\"#ops-updates\",\"text\":\"Release build verification green.\"}"
            ),
            McpConnectorSpec(
                id = "linear_mcp",
                name = "Linear MCP",
                endpointUrl = "https://api.linear.app",
                toolName = "create_linear_ticket",
                requiredFields = listOf("team", "title"),
                sampleArgsJson = "{\"team\":\"ENG\",\"title\":\"Verify CI APK asset\",\"priority\":2}"
            )
        )
    }

    fun validateAndBuildDryRun(
        connector: McpConnectorSpec,
        rawArgsJson: String
    ): McpDryRunPreview {
        val errors = mutableListOf<String>()
        val parsedArgs = try {
            JSONObject(rawArgsJson.ifBlank { "{}" })
        } catch (e: Exception) {
            errors.add("Invalid JSON syntax: ${e.message}")
            JSONObject()
        }

        for (req in connector.requiredFields) {
            val value = parsedArgs.optString(req, "").trim()
            if (!parsedArgs.has(req) || value.isBlank()) {
                errors.add("Missing required schema field: '$req'")
            }
        }

        val envelope = JSONObject().apply {
            put("jsonrpc", "2.0")
            put("method", "tools/call")
            put("params", JSONObject().apply {
                put("server", connector.id)
                put("name", connector.toolName)
                put("arguments", parsedArgs)
            })
        }

        return McpDryRunPreview(
            serverName = connector.name,
            toolName = connector.toolName,
            validatedPayloadJson = envelope.toString(2).replace("\\/", "/"),
            isValid = errors.isEmpty(),
            validationErrors = errors
        )
    }

    suspend fun pingConnector(connector: McpConnectorSpec): McpPingResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val req = Request.Builder()
                .url(connector.endpointUrl)
                .head()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                val ok = resp.code in 200..499
                McpPingResult(
                    connectorId = connector.id,
                    healthy = ok,
                    latencyMs = latency,
                    detail = "HTTP ${resp.code} (${latency}ms)"
                )
            }
        } catch (e: Exception) {
            val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            McpPingResult(
                connectorId = connector.id,
                healthy = false,
                latencyMs = latency,
                detail = e.localizedMessage ?: "Unreachable"
            )
        }
    }

    suspend fun executeConfirmedDryRun(
        connector: McpConnectorSpec,
        preview: McpDryRunPreview
    ): McpAuditLogEntity = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val status = if (!preview.isValid) {
            "BLOCKED_SCHEMA_ERROR: ${preview.validationErrors.joinToString("; ")}"
        } else {
            "EXECUTED_CONFIRMED (Dry-Run Verified)"
        }
        val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
        val entry = McpAuditLogEntity(
            serverName = connector.name,
            toolName = connector.toolName,
            dryRunPayload = preview.validatedPayloadJson,
            status = status,
            latencyMs = latency
        )
        dao?.insertMcpAuditLog(entry)
        entry
    }
}
