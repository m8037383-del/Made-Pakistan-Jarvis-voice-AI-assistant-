package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.LocalJarvisDarkTheme

@Composable
fun ControlsDeck(
    status: AssistantStatus,
    isSpeaking: Boolean,
    isMuted: Boolean,
    isVoiceOutputEnabled: Boolean,
    selectedLanguage: String,
    selectedMode: String = "UNIFIED",
    selectedModelPersona: String = "JARVIS",
    isConversationActive: Boolean = false,
    onToggleLive: () -> Unit,
    onStopSpeaking: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onModeChanged: (String) -> Unit = {},
    onModelPersonaChanged: (String) -> Unit = {},
    speechRate: Float = 1.2f,
    onCycleSpeechRate: () -> Unit = {},
    onQuickCommand: (String) -> Unit,
    onOpenFeedback: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    val activeGreen = if (isDark) JarvisEmerald else Color(0xFF008F6B)

    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(cs.background)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtle language selector pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageButton(code = "auto", label = "Auto", selected = selectedLanguage == "auto", onClick = { onLanguageSelected("auto") })
            LanguageButton(code = "en", label = "English", selected = selectedLanguage == "en", onClick = { onLanguageSelected("en") })
            LanguageButton(code = "ur", label = "اردو", selected = selectedLanguage == "ur", onClick = { onLanguageSelected("ur") })
            LanguageButton(code = "pa", label = "پنجابی", selected = selectedLanguage == "pa", onClick = { onLanguageSelected("pa") })
            LanguageButton(code = "hi", label = "हिंदी", selected = selectedLanguage == "hi", onClick = { onLanguageSelected("hi") })
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Machined gunmetal composer bar with brass-gold hairline rim
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cs.surfaceVariant.copy(alpha = if (isDark) 0.94f else 0.95f),
            border = BorderStroke(0.9.dp, cs.outline.copy(alpha = if (isDark) 0.62f else 0.42f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenTools,
                    modifier = Modifier.testTag("composer_tools_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Open tools menu",
                        tint = cs.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("text_command_input"),
                    placeholder = {
                        Text(
                            text = when (selectedLanguage) {
                                "hi" -> "जार्विस से पूछें…"
                                "ur" -> "جاروس سے پوچھیں…"
                                else -> "Ask JARVIS"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = cs.onSurfaceVariant.copy(alpha = 0.75f)
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = cs.onSurface,
                        unfocusedTextColor = cs.onSurface,
                        cursorColor = cs.primary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (textInput.isNotBlank()) {
                                val cmd = textInput.trim()
                                textInput = ""
                                onQuickCommand(cmd)
                            }
                        }
                    )
                )

                IconButton(
                    onClick = {
                        if (isSpeaking) onStopSpeaking() else onToggleLive()
                    },
                    modifier = Modifier.testTag("deck_mic_toggle_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSpeaking -> cs.errorContainer
                                    isConversationActive -> activeGreen.copy(alpha = 0.18f)
                                    else -> Color.Transparent
                                }
                            )
                    ) {
                        Icon(
                            imageVector = if (isSpeaking || isConversationActive) Icons.Default.Stop else Icons.Default.GraphicEq,
                            contentDescription = if (isSpeaking || isConversationActive) "Stop voice" else "Start voice mode",
                            tint = when {
                                isSpeaking -> cs.error
                                isConversationActive -> activeGreen
                                else -> cs.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Surface(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            val cmd = textInput.trim()
                            textInput = ""
                            onQuickCommand(cmd)
                        }
                    },
                    shape = CircleShape,
                    color = if (textInput.isNotBlank()) cs.primary else Color.Transparent,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_command_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Command",
                            tint = if (textInput.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModelPill(title: String, selected: Boolean, isSpecial: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) cs.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isSpecial) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = title,
                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

data class QuickActionItem(
    val id: String,
    val icon: ImageVector,
    val command: String,
    val description: String
)

@Composable
fun QuickActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = cs.surfaceVariant,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun QuickCommandChip(text: String, onClick: () -> Unit) {
    QuickActionButton(
        icon = Icons.Default.AutoAwesome,
        contentDescription = text,
        onClick = onClick
    )
}

@Composable
fun ModeButton(title: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) cs.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
fun LanguageButton(code: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            width = if (selected) 0.9.dp else 0.6.dp,
            color = if (selected) cs.primary.copy(alpha = 0.65f) else cs.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Text(
            text = label,
            color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
