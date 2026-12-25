package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisGoldDim
import com.example.ui.theme.JarvisGoldHighlight
import com.example.ui.theme.LocalJarvisDarkTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactorOrb(
    status: AssistantStatus,
    amplitude: Float,
    isSpeaking: Boolean,
    orbType: String = "ENERGY",
    colorHue: Float = 188f,
    size: Dp = 180.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalJarvisDarkTheme.current
    val cs = MaterialTheme.colorScheme
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_emblem_orb_anim")

    val breathePeriod = when (status) {
        AssistantStatus.THINKING -> 1200
        AssistantStatus.SPEAKING -> 950
        AssistantStatus.LISTENING -> 1150
        else -> 3200
    }

    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathePeriod, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_breathe"
    )

    val outerSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == AssistantStatus.THINKING) 5200 else 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_energy_spin"
    )

    val counterSpin by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_brass_spin"
    )

    val animatedAmp = remember { Animatable(0f) }
    LaunchedEffect(amplitude) {
        animatedAmp.animateTo(
            targetValue = amplitude.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 100, easing = LinearEasing)
        )
    }

    val listeningColor = if (isDark) JarvisEmerald else Color(0xFF008F6B)
    val thinkingColor = if (isDark) JarvisGoldHighlight else cs.secondary
    val baseEnergyColor = if (isDark) JarvisCyan else cs.primary

    val targetEnergyColor = when (status) {
        AssistantStatus.LISTENING -> listeningColor
        AssistantStatus.THINKING -> thinkingColor
        AssistantStatus.ERROR, AssistantStatus.INTERRUPTED -> cs.error
        AssistantStatus.DISCONNECTED -> cs.onSurfaceVariant
        else -> baseEnergyColor
    }

    val energyColor by animateColorAsState(
        targetValue = targetEnergyColor,
        animationSpec = tween(320),
        label = "orb_energy_color"
    )

    val goldPrimary = if (isDark) JarvisGold else Color(0xFF9C7B32)
    val goldDark = if (isDark) JarvisGoldDim else Color(0xFF6B5320)
    val electricRim = if (isDark) JarvisElectricBlue else Color(0xFF006D9E)

    val ampBoost = 1f + (animatedAmp.value * 0.08f)
    val coreImageSize = size * 0.72f
    val coreScale = 1f + (animatedAmp.value * 0.04f)

    Box(
        modifier = modifier
            .size(size)
            .testTag("arc_reactor_orb")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer precision HUD glow + machined brass ring + rotating plasma cyan arcs
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension / 2f

            // Ambient electric cyan radial energy wash
            val glowRadius = (baseRadius * breatheScale * ampBoost).coerceAtMost(baseRadius)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        energyColor.copy(alpha = if (isDark) 0.30f + animatedAmp.value * 0.16f else 0.22f),
                        electricRim.copy(alpha = if (isDark) 0.12f else 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            // Outer calibrated tick ring (subtle brass precision markings)
            val tickOuter = baseRadius * 0.94f
            val tickInnerMajor = baseRadius * 0.89f
            val tickInnerMinor = baseRadius * 0.915f
            for (i in 0 until 36) {
                val angleRad = ((i * 10f) + counterSpin * 0.15f) * PI / 180.0
                val isMajor = i % 3 == 0
                val inner = if (isMajor) tickInnerMajor else tickInnerMinor
                val start = Offset(
                    center.x + (cos(angleRad) * inner).toFloat(),
                    center.y + (sin(angleRad) * inner).toFloat()
                )
                val end = Offset(
                    center.x + (cos(angleRad) * tickOuter).toFloat(),
                    center.y + (sin(angleRad) * tickOuter).toFloat()
                )
                drawLine(
                    color = if (isMajor) goldPrimary.copy(alpha = 0.65f) else goldDark.copy(alpha = 0.35f),
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Rotating dual electric-cyan reactor energy arcs
            val arcRadius = baseRadius * 0.84f * (0.985f + animatedAmp.value * 0.025f)
            val arcSweep = when (status) {
                AssistantStatus.THINKING -> 88f
                AssistantStatus.LISTENING -> 125f
                AssistantStatus.SPEAKING -> 135f
                else -> 112f
            }
            val strokePx = if (status == AssistantStatus.LISTENING || isSpeaking) 3.dp.toPx() else 2.2.dp.toPx()
            drawArc(
                color = energyColor.copy(alpha = if (isDark) 0.88f else 0.78f),
                startAngle = outerSpin,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = electricRim.copy(alpha = if (isDark) 0.72f else 0.55f),
                startAngle = outerSpin + 180f,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Brushed antique brass inner bezel framing the emblem image
            val bezelRadius = baseRadius * 0.76f
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(goldDark, goldPrimary, JarvisGoldHighlight.copy(alpha = if (isDark) 0.9f else 0.7f), goldDark, goldPrimary, goldDark),
                    center = center
                ),
                radius = bezelRadius,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        // Attached JARVIS brass & cyan arc-reactor emblem core
        Box(
            modifier = Modifier
                .size(coreImageSize)
                .scale(coreScale)
                .clip(CircleShape)
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            goldPrimary.copy(alpha = 0.85f),
                            energyColor.copy(alpha = 0.55f),
                            goldDark.copy(alpha = 0.85f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.jarvis_emblem_core),
                contentDescription = if (isSpeaking) "JARVIS speaking — tap to stop" else "JARVIS — tap to speak",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle stop indicator only while actively speaking so the emblem stays completely clean otherwise
            if (isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, energyColor.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop Speaking",
                        tint = energyColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
