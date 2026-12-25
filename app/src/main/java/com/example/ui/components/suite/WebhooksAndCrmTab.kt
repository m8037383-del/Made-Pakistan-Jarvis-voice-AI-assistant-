package com.example.ui.components.suite

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrmClientEntity
import com.example.data.model.WebhookExecutionEntity
import com.example.data.model.WebhookWorkflowEntity
import com.example.service.FreelanceCommerceEngine
import com.example.service.WebhookAutomationEngine
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary
import java.util.concurrent.TimeUnit

@Composable
fun WebhooksAutomationTab(
    workflows: List<WebhookWorkflowEntity>,
    executions: List<WebhookExecutionEntity>,
    onSaveWorkflow: (name: String, provider: String, url: String, secret: String, payload: String) -> Unit,
    onTriggerWorkflow: (WebhookWorkflowEntity) -> Unit,
    onDeleteWorkflow: (WebhookWorkflowEntity) -> Unit
) {
    var wfName by remember { mutableStateOf("n8n Daily Digest") }
    var provider by remember { mutableStateOf("n8n") }
    var endpointUrl by remember { mutableStateOf("https://httpbin.org/post") }
    var secret by remember { mutableStateOf("") }
    var payload by remember { mutableStateOf("{\"event\":\"jarvis_sync\",\"source\":\"android\"}") }

    val hmacPreview = remember(payload, secret) {
        WebhookAutomationEngine.computeHmacSha256(payload, secret)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "WORKFLOW AUTOMATION (n8n / MAKE / WEBHOOKS)",
            color = JarvisCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("n8n", "Make", "Custom").forEach { p ->
                val active = provider == p
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg)
                        .border(1.dp, if (active) JarvisCyan else JarvisCardBorder, RoundedCornerShape(8.dp))
                        .clickable { provider = p }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(p, color = if (active) JarvisCyan else JarvisTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = wfName,
            onValueChange = { wfName = it },
            label = { Text("Workflow Name", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("webhook_name_input")
        )
        OutlinedTextField(
            value = endpointUrl,
            onValueChange = { endpointUrl = it },
            label = { Text("Webhook Endpoint URL", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("webhook_url_input")
        )
        OutlinedTextField(
            value = secret,
            onValueChange = { secret = it },
            label = { Text("HMAC-SHA256 Signing Secret (Optional)", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("webhook_secret_input")
        )
        OutlinedTextField(
            value = payload,
            onValueChange = { payload = it },
            label = { Text("JSON Payload Inspector", fontSize = 11.sp) },
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("webhook_payload_input")
        )

        Text(
            text = "X-Jarvis-Signature: ${hmacPreview.take(40)}${if (hmacPreview.length > 40) "…" else ""}",
            color = JarvisPurple,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )

        Button(
            onClick = { onSaveWorkflow(wfName, provider, endpointUrl, secret, payload) },
            enabled = wfName.isNotBlank() && endpointUrl.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
            modifier = Modifier.fillMaxWidth().testTag("save_webhook_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Save Workflow", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("SAVE WEBHOOK WORKFLOW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        workflows.forEach { wf ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${wf.name} [${wf.provider}]", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(wf.endpointUrl, color = JarvisTextDim, fontSize = 10.sp)
                    }
                    Row {
                        IconButton(onClick = { onTriggerWorkflow(wf) }, modifier = Modifier.testTag("trigger_webhook_${wf.id}")) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Trigger", tint = JarvisEmerald)
                        }
                        IconButton(onClick = { onDeleteWorkflow(wf) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = JarvisCrimson)
                        }
                    }
                }
            }
        }

        if (executions.isNotEmpty()) {
            Text("RECENT EXECUTIONS (${executions.size})", color = JarvisTextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            executions.take(5).forEach { ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(JarvisDarkNavy)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ex.workflowName} • ${ex.attemptCount}x", color = JarvisCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(ex.responseSummary, color = JarvisTextSecondary, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FreelanceCrmTab(
    clients: List<CrmClientEntity>,
    draftOutput: String,
    onAddClient: (name: String, project: String, amount: Double, status: String, notes: String, deadlineDays: Int) -> Unit,
    onMarkPaid: (CrmClientEntity) -> Unit,
    onDraftDocument: (CrmClientEntity, String) -> Unit,
    onDeleteClient: (CrmClientEntity) -> Unit
) {
    val summary = remember(clients) { FreelanceCommerceEngine.analyzeCrmPortfolio(clients) }
    var clientName by remember { mutableStateOf("") }
    var projectTitle by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("1200") }
    var notes by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "FREELANCE CRM & BILLING TRACKER",
            color = JarvisCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(JarvisCardBg)
                .border(1.dp, if (summary.overdueClients.isNotEmpty()) JarvisCrimson else JarvisEmerald, RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Pending: $${"%.0f".format(summary.totalPendingAmount)} | Paid: $${"%.0f".format(summary.totalPaidAmount)}", color = JarvisTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Overdue Alerts: ${summary.overdueClients.size} | Due <=3d: ${summary.dueSoonClients.size}", color = if (summary.overdueClients.isNotEmpty()) JarvisCrimson else JarvisTextSecondary, fontSize = 10.sp)
            }
            if (summary.overdueClients.isNotEmpty()) {
                Icon(Icons.Default.Warning, contentDescription = "Overdue alert", tint = JarvisCrimson)
            }
        }

        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text("Client Name", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("crm_client_name_input")
        )
        OutlinedTextField(
            value = projectTitle,
            onValueChange = { projectTitle = it },
            label = { Text("Project / Deliverable", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
            modifier = Modifier.fillMaxWidth().testTag("crm_project_input")
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = it },
                label = { Text("Amount ($)", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(1f).testTag("crm_amount_input")
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Call Notes", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JarvisCyan, unfocusedBorderColor = JarvisCardBorder, focusedTextColor = JarvisTextPrimary, unfocusedTextColor = JarvisTextPrimary),
                modifier = Modifier.weight(1.4f)
            )
        }

        Button(
            onClick = {
                val amt = budgetText.toDoubleOrNull() ?: 500.0
                onAddClient(clientName, projectTitle, amt, "PENDING", notes, 7)
                clientName = ""
                projectTitle = ""
                notes = ""
            },
            enabled = clientName.isNotBlank() && projectTitle.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
            modifier = Modifier.fillMaxWidth().testTag("crm_add_client_button")
        ) {
            Text("ADD CLIENT DOSSIER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        clients.forEach { client ->
            val daysLeft = TimeUnit.MILLISECONDS.toDays(client.deadlineMillis - System.currentTimeMillis())
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisCardBg)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${client.clientName} — ${client.projectTitle}", color = JarvisTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${client.currency} ${"%.0f".format(client.rateOrBudget)} • ${client.invoiceStatus} • Due in ${daysLeft}d", color = JarvisGold, fontSize = 10.sp)
                    }
                    IconButton(onClick = { onDeleteClient(client) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Client", tint = JarvisCrimson, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onDraftDocument(client, "SOW") }) {
                        Text("SOW", fontSize = 10.sp, color = JarvisCyan)
                    }
                    OutlinedButton(onClick = { onDraftDocument(client, "STATUS_EMAIL") }) {
                        Text("EMAIL", fontSize = 10.sp, color = JarvisPurple)
                    }
                    if (!client.invoiceStatus.equals("PAID", true)) {
                        OutlinedButton(onClick = { onMarkPaid(client) }) {
                            Text("MARK PAID", fontSize = 10.sp, color = JarvisEmerald)
                        }
                    }
                }
            }
        }

        if (draftOutput.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, JarvisPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text("GENERATED SOW / EMAIL DRAFT", color = JarvisPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Text(draftOutput, color = JarvisTextPrimary, fontSize = 11.sp)
            }
        }
    }
}
