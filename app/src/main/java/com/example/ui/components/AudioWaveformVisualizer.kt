package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisElectricBlue
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.LocalJarvisDarkTheme
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun AudioWaveformVisualizer(
    amplitude: Float,
    isActive: Boolean,
    isSpeaking: Boolean,
    height: Dp = 32.dp,
    barCount: Int = 28,
    modifier: Modifier = Modifier
) {
    val barHeights = remember { List(barCount) { Animatable(0.10f) } }
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    val listeningColor = if (isDark) JarvisEmerald else Color(0xFF008F6B)
    val inactiveColor = cs.outlineVariant.copy(alpha = if (isDark) 0.65f else 0.85f)
    val activeBrush = if (isSpeaking) {
        Brush.verticalGradient(
            colors = listOf(
                if (isDark) JarvisCyan else cs.primary,
                if (isDark) JarvisElectricBlue else cs.tertiary
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                listeningColor,
                if (isDark) JarvisGold.copy(alpha = 0.85f) else cs.secondary
            )
        )
    }

    LaunchedEffect(amplitude, isActive) {
        for (i in 0 until barCount) {
            val distFromCenter = abs(i - (barCount / 2f)) / (barCount / 2f)
            val bellFactor = (1f - distFromCenter * 0.7f).coerceIn(0.18f, 1f)

            val baseTarget = if (isActive) {
                val noise = Random.nextFloat() * 0.14f
                val computed = ((amplitude * 1.45f) * bellFactor) + noise
                computed.coerceIn(0.12f, 0.90f)
            } else {
                0.08f * bellFactor + 0.05f
            }

            barHeights[i].animateTo(
                targetValue = baseTarget,
                animationSpec = tween(durationMillis = 100, easing = LinearEasing)
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val totalWidth = size.width
        val canvasHeight = size.height
        val barWidth = (totalWidth / (barCount * 2.4f)).coerceIn(2.dp.toPx(), 4.dp.toPx())
        val spacing = (totalWidth - (barCount * barWidth)) / (barCount - 1).coerceAtLeast(1)

        for (i in 0 until barCount) {
            val h = (barHeights[i].value * canvasHeight).coerceAtLeast(3.dp.toPx())
            val x = i * (barWidth + spacing)
            val y = (canvasHeight - h) / 2f

            if (isActive && barHeights[i].value > 0.14f) {
                drawRoundRect(
                    brush = activeBrush,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            } else {
                drawRoundRect(
                    color = inactiveColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}
