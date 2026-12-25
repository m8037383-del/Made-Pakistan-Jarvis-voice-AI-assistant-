package com.example.service

import com.example.data.dao.AdvancedModulesDao
import com.example.data.model.WebhookExecutionEntity
import com.example.data.model.WebhookWorkflowEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class WebhookDispatchResult(
    val success: Boolean,
    val httpStatus: Int,
    val signatureHeader: String,
    val attempts: Int,
    val summary: String
)

/**
 * Page 43: Workflow Automation Engine (n8n, Make, Zapier & Custom Webhooks).
 * Computes authentic HMAC-SHA256 request signatures (X-Jarvis-Signature), supports retry with backoff,
 * JSON payload inspection, and persists execution logs.
 */
class WebhookAutomationEngine(
    private val dao: AdvancedModulesDao? = null
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    companion object {
        fun computeHmacSha256(payload: String, secret: String): String {
            if (secret.isBlank()) return "unsigned"
            val mac = Mac.getInstance("HmacSHA256")
            val keySpec = SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
            mac.init(keySpec)
            val raw = mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
            return "sha256=" + raw.joinToString("") { "%02x".format(it) }
        }

        fun validateJsonPayload(payload: String): Pair<Boolean, String> {
            return try {
                val parsed = JSONObject(payload)
                true to parsed.toString(2)
            } catch (e: Exception) {
                false to "Invalid JSON payload: ${e.message}"
            }
        }
    }

    suspend fun dispatchWebhook(
        workflow: WebhookWorkflowEntity,
        overridePayload: String? = null,
        maxAttempts: Int = 3
    ): WebhookDispatchResult = withContext(Dispatchers.IO) {
        val rawPayload = (overridePayload ?: workflow.payloadTemplate).ifBlank { "{}" }
        val (validJson, formattedOrError) = validateJsonPayload(rawPayload)
        if (!validJson) {
            return@withContext WebhookDispatchResult(
                success = false,
                httpStatus = 400,
                signatureHeader = "invalid",
                attempts = 0,
                summary = formattedOrError
            )
        }

        val url = workflow.endpointUrl.trim()
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return@withContext WebhookDispatchResult(
                success = false,
                httpStatus = 400,
                signatureHeader = "invalid",
                attempts = 0,
                summary = "Webhook URL must start with https:// or http://"
            )
        }

        val signature = computeHmacSha256(rawPayload, workflow.hmacSecret)
        var lastStatus = 0
        var lastMessage = ""
        var attemptsDone = 0

        for (attempt in 1..maxAttempts.coerceIn(1, 3)) {
            attemptsDone = attempt
            try {
                val body = rawPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val reqBuilder = Request.Builder()
                    .url(url)
                    .post(body)
                    .header("X-Jarvis-Provider", workflow.provider)
                    .header("X-Jarvis-Event", workflow.name)
                if (workflow.hmacSecret.isNotBlank()) {
                    reqBuilder.header("X-Jarvis-Signature", signature)
                }
                client.newCall(reqBuilder.build()).execute().use { resp ->
                    lastStatus = resp.code
                    val respBody = resp.body?.string()?.take(200).orEmpty()
                    if (resp.isSuccessful) {
                        val summary = "HTTP $lastStatus OK${if (respBody.isNotBlank()) ": $respBody" else ""}"
                        dao?.insertWebhookExecution(
                            WebhookExecutionEntity(
                                workflowName = workflow.name,
                                endpointUrl = url,
                                httpStatus = lastStatus,
                                signatureHeader = signature,
                                attemptCount = attemptsDone,
                                responseSummary = summary
                            )
                        )
                        return@withContext WebhookDispatchResult(
                            success = true,
                            httpStatus = lastStatus,
                            signatureHeader = signature,
                            attempts = attemptsDone,
                            summary = summary
                        )
                    } else {
                        lastMessage = "HTTP $lastStatus ($respBody)"
                    }
                }
            } catch (e: Exception) {
                lastStatus = 0
                lastMessage = e.localizedMessage ?: "Network error"
            }

            if (attempt < maxAttempts) {
                delay(400L * attempt)
            }
        }

        val failSummary = "Failed after $attemptsDone attempts: $lastMessage"
        dao?.insertWebhookExecution(
            WebhookExecutionEntity(
                workflowName = workflow.name,
                endpointUrl = url,
                httpStatus = lastStatus,
                signatureHeader = signature,
                attemptCount = attemptsDone,
                responseSummary = failSummary
            )
        )
        WebhookDispatchResult(
            success = false,
            httpStatus = lastStatus,
            signatureHeader = signature,
            attempts = attemptsDone,
            summary = failSummary
        )
    }
}
