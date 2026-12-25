package com.example.ui.components.suite

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.example.data.model.McpAuditLogEntity
import com.example.service.AgentStepStatus
import com.example.service.McpBridgeEngine
import com.example.service.McpConnectorSpec
import com.example.service.McpDryRunPreview
import com.example.service.McpPingResult
import com.example.service.MultiAgentRunState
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

@Composable
fun MultiAgentOrchestrationTab(
    runState: MultiAgentRunState,
    onRunObjective: (String, Boolean) -> Unit,
    onCancelRun: () -> Unit,
    onSpeakSynthesis: (String) -> Unit
) {
    var objectiveInput by remember { mutableStateOf(runState.objective.ifBlank { "Design offline-first Kotlin sync architecture" }) }
    var includeCoder by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "MULTI-AGENT ORCHESTRATOR (DAG)",
            color = JarvisCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Planner → Parallel Researcher & Coder → Writer → Critic with Shared Context Bus.",
            color = JarvisTextSecondary,
            fontSize = 11.sp
        )

        OutlinedTextField(
            value = objectiveInput,
            onValueChange = { objectiveInput = it },
            label = { Text("Mission Objective", fontSize = 11.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("multi_agent_objective_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onRunObjective(objectiveInput, includeCoder) },
                enabled = !runState.isRunning && objectiveInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan, contentColor = JarvisObsidian),
                modifier = Modifier
                    .weight(1f)
                    .testTag("multi_agent_run_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Launch DAG", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (runState.isRunning) "RUNNING..." else "LAUNCH AGENTS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            if (runState.isRunning) {
                OutlinedButton(
                    onClick = onCancelRun,
                    modifier = Modifier.testTag("multi_agent_cancel_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = JarvisCrimson, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CANCEL", color = JarvisCrimson, fontSize = 11.sp)
                }
            }
        }

        if (runState.steps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                runState.steps.forEach { step ->
                    val accent = when (step.status) {
                        AgentStepStatus.COMPLETED -> JarvisEmerald
                        AgentStepStatus.RUNNING -> JarvisGold
                        AgentStepStatus.FAILED, AgentStepStatus.CANCELLED -> JarvisCrimson
                        AgentStepStatus.PENDING -> JarvisTextDim
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(JarvisCardBg)
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${step.role.title} [${step.role.badge}]",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (step.status == AgentStepStatus.RUNNING) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = JarvisGold)
                            } else {
                                Text(step.status.name, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(step.taskTitle, color = JarvisTextSecondary, fontSize = 10.sp)
                        if (step.outputSummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(step.outputSummary, color = JarvisTextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (runState.finalSynthesis.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisPurple.copy(alpha = 0.12f))
                    .border(1.dp, JarvisPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FINAL SYNTHESIS", color = JarvisPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    OutlinedButton(onClick = { onSpeakSynthesis(runState.finalSynthesis.take(400)) }) {
                        Text("SPEAK", fontSize = 10.sp, color = JarvisCyan)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(runState.finalSynthesis, color = JarvisTextPrimary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun McpBridgeTab(
    selectedConnector: McpConnectorSpec,
    lastPing: McpPingResult?,
    dryRunPreview: McpDryRunPreview?,
    auditLogs: List<McpAuditLogEntity>,
    onSelectConnector: (McpConnectorSpec) -> Unit,
    onPingConnector: (McpConnectorSpec) -> Unit,
    onBuildDryRun: (McpConnectorSpec, String) -> Unit,
    onConfirmExecute: (McpConnectorSpec, McpDryRunPreview) -> Unit
) {
    var argsJson by remember(selectedConnector.id) { mutableStateOf(selectedConnector.sampleArgsJson) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "MCP & EXTERNAL TOOL BRIDGES",
            color = JarvisCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            McpBridgeEngine.BUILTIN_CONNECTORS.forEach { spec ->
                val active = spec.id == selectedConnector.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg)
                        .border(1.dp, if (active) JarvisCyan else JarvisCardBorder, RoundedCornerShape(10.dp))
                        .clickable { onSelectConnector(spec) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("mcp_connector_${spec.id}")
                ) {
                    Text(spec.name, color = if (active) JarvisCyan else JarvisTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(JarvisCardBg)
                .border(1.dp, JarvisCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text("Tool: ${selectedConnector.toolName}", color = JarvisCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text("Required JSON fields: ${selectedConnector.requiredFields.joinToString(", ")}", color = JarvisTextDim, fontSize = 10.sp)
            if (lastPing != null && lastPing.connectorId == selectedConnector.id) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Telemetry: ${if (lastPing.healthy) "ONLINE" else "DEGRADED"} • ${lastPing.detail}",
                    color = if (lastPing.healthy) JarvisEmerald else JarvisGold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        OutlinedTextField(
            value = argsJson,
            onValueChange = { argsJson = it },
            label = { Text("JSON Arguments Payload", fontSize = 11.sp) },
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisCardBorder,
                focusedTextColor = JarvisTextPrimary,
                unfocusedTextColor = JarvisTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mcp_args_input")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onPingConnector(selectedConnector) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mcp_ping_button")
            ) {
                Icon(Icons.Default.Sync, contentDescription = "Ping", modifier = Modifier.size(14.dp), tint = JarvisCyan)
                Spacer(modifier = Modifier.width(4.dp))
                Text("PING", fontSize = 11.sp, color = JarvisCyan)
            }

            Button(
                onClick = { onBuildDryRun(selectedConnector, argsJson) },
                colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple, contentColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .testTag("mcp_dry_run_button")
            ) {
                Icon(Icons.Default.Hub, contentDescription = "Dry Run", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("DRY-RUN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (dryRunPreview != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, if (dryRunPreview.isValid) JarvisEmerald else JarvisCrimson, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = if (dryRunPreview.isValid) "DRY-RUN SCHEMA VALID" else "SCHEMA VALIDATION ERRORS",
                    color = if (dryRunPreview.isValid) JarvisEmerald else JarvisCrimson,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (dryRunPreview.validationErrors.isNotEmpty()) {
                    Text(dryRunPreview.validationErrors.joinToString("\n"), color = JarvisCrimson, fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(dryRunPreview.validatedPayloadJson, color = JarvisTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onConfirmExecute(selectedConnector, dryRunPreview) },
                    enabled = dryRunPreview.isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = JarvisEmerald, contentColor = JarvisObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcp_confirm_execute_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Confirm", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CONFIRM & LOG EXECUTION", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (auditLogs.isNotEmpty()) {
            Text("AUDIT TRAIL (${auditLogs.size})", color = JarvisTextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            auditLogs.take(5).forEach { log ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(JarvisCardBg)
                        .border(1.dp, JarvisCardBorder, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text("${log.serverName} • ${log.toolName}", color = JarvisCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${log.status} (${log.latencyMs}ms)", color = JarvisTextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}
