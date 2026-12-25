package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalJarvisDarkTheme = staticCompositionLocalOf { true }

val JarvisDarkColorScheme = darkColorScheme(
    primary = JarvisCyan,
    onPrimary = JarvisObsidian,
    primaryContainer = JarvisDarkPrimaryContainer,
    onPrimaryContainer = JarvisDarkOnPrimaryContainer,
    secondary = JarvisGold,
    onSecondary = JarvisObsidian,
    secondaryContainer = JarvisDarkSecondaryContainer,
    onSecondaryContainer = JarvisDarkOnSecondaryContainer,
    tertiary = JarvisElectricBlue,
    onTertiary = JarvisObsidian,
    tertiaryContainer = JarvisDarkTertiaryContainer,
    onTertiaryContainer = JarvisDarkOnTertiaryContainer,
    background = JarvisObsidian,
    onBackground = JarvisTextPrimary,
    surface = JarvisDarkNavy,
    onSurface = JarvisTextPrimary,
    surfaceVariant = JarvisCardBg,
    onSurfaceVariant = JarvisTextSecondary,
    outline = JarvisGoldDim.copy(alpha = 0.65f),
    outlineVariant = JarvisCardBorder.copy(alpha = 0.85f),
    error = JarvisCrimson,
    onError = Color.White
)

val JarvisLightColorScheme = lightColorScheme(
    primary = JarvisLightPrimary,
    onPrimary = Color.White,
    primaryContainer = JarvisLightPrimaryContainer,
    onPrimaryContainer = JarvisLightOnPrimaryContainer,
    secondary = JarvisLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = JarvisLightSecondaryContainer,
    onSecondaryContainer = JarvisLightOnSecondaryContainer,
    tertiary = JarvisLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = JarvisLightTertiaryContainer,
    onTertiaryContainer = JarvisLightOnTertiaryContainer,
    background = JarvisLightBg,
    onBackground = JarvisLightOnSurface,
    surface = JarvisLightSurface,
    onSurface = JarvisLightOnSurface,
    surfaceVariant = JarvisLightSurfaceVariant,
    onSurfaceVariant = JarvisLightOnSurfaceVariant,
    outline = JarvisLightSecondary.copy(alpha = 0.4f),
    outlineVariant = JarvisLightOutline,
    error = JarvisLightError,
    onError = Color.White
)

val JarvisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) JarvisDarkColorScheme else JarvisLightColorScheme
    CompositionLocalProvider(LocalJarvisDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = JarvisShapes,
            content = content
        )
    }
}
