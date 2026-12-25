package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.LocalJarvisDarkTheme

@Composable
fun VoiceFocusOverlay(
    status: AssistantStatus,
    amplitude: Float,
    isSpeaking: Boolean,
    isMuted: Boolean,
    liveUserSpeech: String,
    lastAssistantReply: String?,
    selectedLanguage: String = "auto",
    orbType: String = "ENERGY",
    colorHue: Float = 188f,
    onToggleMute: () -> Unit,
    onSendNow: () -> Unit,
    onStopSpeaking: () -> Unit,
    onMinimize: () -> Unit,
    onEndSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    BackHandler(onBack = onMinimize)

    val statusLabel = when {
        isMuted -> when {
            isUrdu -> "مائیک بند ہے"
            isHindi -> "माइक म्यूट है"
            else -> "Microphone muted"
        }
        status == AssistantStatus.LISTENING -> when {
            isUrdu -> "سن رہا ہوں…"
            isHindi -> "सुन रहा हूँ…"
            else -> "Listening…"
        }
        status == AssistantStatus.THINKING -> when {
            isUrdu -> "سوچ رہا ہوں…"
            isHindi -> "सोच रहा हूँ…"
            else -> "Thinking…"
        }
        isSpeaking || status == AssistantStatus.SPEAKING -> when {
            isUrdu -> "بول رہا ہوں…"
            isHindi -> "बोल रहा हूँ…"
            else -> "Speaking…"
        }
        status == AssistantStatus.ERROR -> when {
            isUrdu -> "کنکشن مسئلہ"
            isHindi -> "कनेक्शन समस्या"
            else -> "Voice connection issue"
        }
        else -> when {
            isUrdu -> "تیار ہوں"
            isHindi -> "तैयार हूँ"
            else -> "Ready to listen"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF05080B), Color(0xFF0B121A), Color(0xFF060A0E))
                    } else {
                        listOf(cs.background, cs.surface, cs.background)
                    }
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (isDark) JarvisCyan else cs.primary).copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width / 2f, size.height * 0.44f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("voice_focus_overlay")
    ) {
        // Minimal top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("voice_overlay_minimize_button")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Minimize to chat",
                    tint = cs.secondary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "JARVIS LIVE",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDark) JarvisGold else cs.secondary,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isUrdu) "نائز آئسولیشن فعال ہے" else "Voice isolation active",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.size(48.dp))
        }

        // Center JARVIS arc-reactor emblem orb & captions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcReactorOrb(
                status = status,
                amplitude = amplitude,
                isSpeaking = isSpeaking,
                orbType = orbType,
                colorHue = colorHue,
                size = 216.dp,
                onClick = {
                    if (isSpeaking) onStopSpeaking() else onToggleMute()
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedContent(
                targetState = statusLabel,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "voice_overlay_status"
            ) { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 20.sp,
                    color = cs.primary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                AudioWaveformVisualizer(
                    amplitude = amplitude,
                    isActive = !isMuted && (status == AssistantStatus.LISTENING || isSpeaking),
                    isSpeaking = isSpeaking,
                    height = 30.dp,
                    barCount = 24,
                    modifier = Modifier.fillMaxWidth(0.74f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            val caption = liveUserSpeech.takeIf { it.isNotBlank() }
                ?: lastAssistantReply?.takeIf { it.isNotBlank() }

            if (caption != null) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (liveUserSpeech.isNotBlank()) cs.onBackground else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            if (liveUserSpeech.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onSendNow,
                    shape = RoundedCornerShape(24.dp),
                    color = cs.primaryContainer,
                    border = BorderStroke(0.9.dp, cs.primary.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("voice_overlay_send_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send speech now",
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrdu) "ابھی بھیجیں" else "Send now",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Bottom machined action controls (Mute & End)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 36.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = onToggleMute,
                    shape = CircleShape,
                    color = if (isMuted) cs.secondaryContainer else cs.surfaceVariant,
                    border = BorderStroke(1.dp, if (isMuted) cs.secondary.copy(alpha = 0.7f) else cs.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .testTag("voice_overlay_mute_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = if (isMuted) "Unmute microphone" else "Mute microphone",
                            tint = if (isMuted) cs.secondary else cs.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isMuted) (if (isUrdu) "ان میوٹ" else "Unmute") else (if (isUrdu) "میوٹ" else "Mute"),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = onEndSession,
                    shape = CircleShape,
                    color = cs.errorContainer,
                    border = BorderStroke(0.9.dp, cs.error.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .testTag("voice_overlay_end_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "End voice session",
                            tint = cs.onErrorContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isUrdu) "بند کریں" else "End",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}
