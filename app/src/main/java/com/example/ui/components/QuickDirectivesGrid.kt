package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JarvisEmerald
import com.example.ui.theme.LocalJarvisDarkTheme

@Composable
fun QuickDirectivesGrid(
    isVoiceActive: Boolean,
    isEthicalSecurityOn: Boolean = false,
    isDefenseLockedByMisuse: Boolean = false,
    selectedLanguage: String = "auto",
    onToggleVoiceMode: () -> Unit,
    onOpenNeuralLens: () -> Unit,
    onOpenAmoledMap: () -> Unit,
    onOpenAuraControl: () -> Unit,
    onActivateEthicalSecurity: () -> Unit = {},
    onOpenCapCutEditing: () -> Unit = {},
    onOpenDeepResearch: () -> Unit,
    onOpenProductHunter: () -> Unit,
    onOpenSuperpowers: () -> Unit,
    onOpenSuite2: () -> Unit = {},
    onOpenAstra: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = LocalJarvisDarkTheme.current
    val cs = MaterialTheme.colorScheme
    val liveGreen = if (isDark) JarvisEmerald else Color(0xFF2B8A66)

    val isUrdu = selectedLanguage == "ur" || selectedLanguage == "pa"
    val isHindi = selectedLanguage == "hi"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("quick_directives_grid")
    ) {
        val astraSubtitle = when {
            isUrdu -> "ایسٹرا ماڈل، پرسنل ڈاٹس، لانگ رن اور پروجیکٹس"
            isHindi -> "Astra मॉडल, पर्सनल Dots, लॉन्ग-रन और प्रोजेक्ट्स"
            else -> "Dots Agents, Intelligent UI, Long-Run & Coder"
        }

        Surface(
            onClick = onOpenAstra,
            shape = RoundedCornerShape(18.dp),
            color = cs.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f),
            border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("directive_card_astra_hub")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "GPT-6.3 Astra & Dots",
                        tint = cs.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GPT-6.3 Astra & Dots",
                        color = cs.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = astraSubtitle,
                        color = cs.onPrimaryContainer.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DirectiveBentoCard(
                title = "Voice Mode",
                subtitle = if (isVoiceActive) "Listening live" else "Hands-free session",
                icon = Icons.Default.GraphicEq,
                accent = if (isVoiceActive) liveGreen else cs.onSurfaceVariant,
                badgeText = if (isVoiceActive) "LIVE" else null,
                onClick = onToggleVoiceMode,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            DirectiveBentoCard(
                title = "Neural Lens",
                subtitle = "Scan & analyze",
                icon = Icons.Default.CameraAlt,
                accent = cs.onSurfaceVariant,
                onClick = onOpenNeuralLens,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DirectiveBentoCard(
                title = "AMOLED Map",
                subtitle = "Vector radar",
                icon = Icons.Default.Explore,
                accent = cs.onSurfaceVariant,
                onClick = onOpenAmoledMap,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            DirectiveBentoCard(
                title = "Aura Control",
                subtitle = "Orb & themes",
                icon = Icons.Default.Tune,
                accent = cs.onSurfaceVariant,
                onClick = onOpenAuraControl,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cs.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                val securityAccent = when {
                    isDefenseLockedByMisuse -> cs.error
                    isEthicalSecurityOn -> liveGreen
                    else -> cs.onSurfaceVariant
                }
                val securityBadge = when {
                    isDefenseLockedByMisuse -> "LOCKED"
                    isEthicalSecurityOn -> "ON"
                    else -> "ETHICAL"
                }
                val securitySubtitle = when {
                    isDefenseLockedByMisuse -> if (isUrdu) "غلط استعمال پر آٹو بند" else "Auto-OFF guard active"
                    isEthicalSecurityOn -> if (isUrdu) "سائبر ڈیفنس موڈ آن ہے" else "Authorized defense mode ON"
                    else -> if (isUrdu) "ایتھیکل سیکیورٹی اور ویب سائٹ آڈٹ" else "Cyber defense & security audit"
                }

                FeatureListRow(
                    title = "Ethical Security",
                    subtitle = securitySubtitle,
                    icon = if (isDefenseLockedByMisuse) Icons.Default.Security else Icons.Default.Shield,
                    accent = securityAccent,
                    badge = securityBadge,
                    testTag = "directive_card_ethical_security",
                    onClick = onActivateEthicalSecurity
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.6.dp,
                    color = cs.outlineVariant.copy(alpha = 0.6f)
                )

                val capCutSubtitle = when {
                    isUrdu -> "ویڈیو اور فوٹو AI ایڈٹنگ اسٹوڈیو"
                    isHindi -> "वीडियो और फोटो AI एडिटिंग स्टूडियो"
                    else -> "AI video, reels & photo editor"
                }
                FeatureListRow(
                    title = "CapCut AI Editing",
                    subtitle = capCutSubtitle,
                    icon = Icons.Default.MovieCreation,
                    accent = cs.onSurfaceVariant,
                    badge = "AI EDITOR",
                    testTag = "directive_card_capcut_ai_editing",
                    onClick = onOpenCapCutEditing
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickExploreChip(
                label = "Deep Research",
                icon = Icons.Default.Search,
                testTag = "deep_research_pill",
                onClick = onOpenDeepResearch
            )
            QuickExploreChip(
                label = "95 Superpowers",
                icon = Icons.Default.AutoAwesome,
                testTag = "superpowers_hub_pill",
                onClick = onOpenSuperpowers
            )
            QuickExploreChip(
                label = "Product Hunter",
                icon = Icons.Default.ShoppingBag,
                testTag = "product_hunter_pill",
                onClick = onOpenProductHunter
            )
            QuickExploreChip(
                label = "AI Suite 2.0",
                icon = Icons.Default.AutoAwesome,
                testTag = "ai_suite_2_pill",
                onClick = onOpenSuite2
            )
        }
    }
}

@Composable
private fun DirectiveBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.testTag("directive_card_${title.lowercase().replace(" ", "_")}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )

                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(cs.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = cs.onPrimaryContainer,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = cs.onSurface,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = cs.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeatureListRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badge: String?,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = cs.onSurface,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = subtitle,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(cs.surface)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = cs.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickExploreChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = cs.onSurface,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
