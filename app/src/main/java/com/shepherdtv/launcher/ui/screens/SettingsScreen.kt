package com.shepherdtv.launcher.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.PgModeEvaluator
import com.shepherdtv.launcher.ui.components.AmbientBackdrop
import com.shepherdtv.launcher.ui.components.GlassPillButton
import com.shepherdtv.launcher.ui.theme.ShepherdColors
import com.shepherdtv.launcher.ui.theme.VisualThemePreset

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    phoneConfigUrl: String,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onBack: () -> Unit
) {
    val activePreset = VisualThemePreset.fromId(settings.visualTheme)

    AmbientBackdrop(
        themeId = settings.visualTheme,
        focusedAccentColor = activePreset.orbPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillButton(label = "Back", onClick = onBack)
                Spacer(modifier = Modifier.width(20.dp))
                Text(
                    text = "Settings",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.3).sp,
                    color = ShepherdColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clean two-column tvOS / CleanMyTV settings layout
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Left Pane: Phone Web Config Card + Visual Theme Switcher
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Phone Web Config Glass Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x1CFFFFFF), Color(0x0DFFFFFF))
                                )
                            )
                            .border(1.dp, ShepherdColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .padding(22.dp)
                    ) {
                        Text(
                            text = "PHONE WEB CONFIG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp,
                            color = ShepherdColors.Gold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = phoneConfigUrl,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ShepherdColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Open this address on your phone or laptop on the same Wi-Fi to configure weather, iCal calendars, custom Bible translations, and family notes.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = ShepherdColors.TextSecondary
                        )
                    }

                    // CleanMyTV Ambient Theme Picker
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x16FFFFFF), Color(0x0AFFFFFF))
                                )
                            )
                            .border(1.dp, ShepherdColors.GlassBorder, RoundedCornerShape(22.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "AMBIENT THEME",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp,
                            color = ShepherdColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VisualThemePreset.entries.forEach { preset ->
                                ThemePresetRow(
                                    preset = preset,
                                    selected = preset.id.equals(settings.visualTheme, ignoreCase = true),
                                    onClick = {
                                        onUpdateSettings { it.copy(visualTheme = preset.id) }
                                    }
                                )
                            }
                        }
                    }
                }

                // Right Pane: Scrollable Glass Settings List
                LazyColumn(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SettingRowCard(
                            title = "Scheduled Family (PG) Mode",
                            subtitle = if (settings.pgScheduleEnabled) "Automatically switches between Family and Evening" else "Schedule paused (manual only)",
                            value = if (settings.pgScheduleEnabled) "On" else "Off",
                            onClick = {
                                onUpdateSettings { it.copy(pgScheduleEnabled = !it.pgScheduleEnabled) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Family Mode Start",
                            subtitle = "Press OK to advance by 1 hour",
                            value = PgModeEvaluator.formatTime(settings.pgStartHour, settings.pgStartMinute),
                            onClick = {
                                onUpdateSettings { it.copy(pgStartHour = (it.pgStartHour + 1) % 24) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Evening Mode Start",
                            subtitle = "Press OK to advance by 1 hour",
                            value = PgModeEvaluator.formatTime(settings.pgEndHour, settings.pgEndMinute),
                            onClick = {
                                onUpdateSettings { it.copy(pgEndHour = (it.pgEndHour + 1) % 24) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Mode Override",
                            subtitle = "Cycle Auto (schedule), Family, or Evening",
                            value = settings.manualModeOverride,
                            onClick = {
                                val next = when (settings.manualModeOverride) {
                                    "AUTO" -> "FAMILY"
                                    "FAMILY" -> "EVENING"
                                    else -> "AUTO"
                                }
                                onUpdateSettings { it.copy(manualModeOverride = next) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Psalm 23 Translation",
                            subtitle = "KJV & WEB offline; paste custom ESV/NIV/NLT in Phone Web UI",
                            value = settings.psalmTranslation,
                            onClick = {
                                val next = when (settings.psalmTranslation) {
                                    "KJV" -> "WEB"
                                    "WEB" -> "CUSTOM"
                                    else -> "KJV"
                                }
                                onUpdateSettings { it.copy(psalmTranslation = next) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Verse Rotation Interval",
                            subtitle = "Press OK to cycle 10s / 15s / 20s / 30s",
                            value = "${settings.psalmIntervalSeconds}s",
                            onClick = {
                                val next = when (settings.psalmIntervalSeconds) {
                                    10 -> 15
                                    15 -> 20
                                    20 -> 30
                                    else -> 10
                                }
                                onUpdateSettings { it.copy(psalmIntervalSeconds = next) }
                            }
                        )
                    }

                    item {
                        SettingRowCard(
                            title = "Prefer SmartTube",
                            subtitle = "Open YouTube links in SmartTube when installed",
                            value = if (settings.preferSmartTube) "SmartTube" else "YouTube",
                            onClick = {
                                onUpdateSettings { it.copy(preferSmartTube = !it.preferSmartTube) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePresetRow(
    preset: VisualThemePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "theme_row_scale"
    )
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    focused -> Color.White
                    selected -> Color(0x20FFFFFF)
                    else -> Color(0x0BFFFFFF)
                }
            )
            .border(
                width = if (focused) 1.5.dp else 1.dp,
                color = when {
                    focused -> Color.White
                    selected -> ShepherdColors.Gold.copy(alpha = 0.65f)
                    else -> Color(0x16FFFFFF)
                },
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Color swatch preview
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(preset.orbPrimary, preset.orbSecondary))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = preset.displayName,
                fontSize = 14.sp,
                fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Normal,
                color = if (focused) Color(0xFF0A0D16) else ShepherdColors.TextPrimary
            )
        }
        if (selected) {
            Text(
                text = "Active",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (focused) Color(0xFF0A0D16) else ShepherdColors.Gold
            )
        }
    }
}

@Composable
private fun SettingRowCard(
    title: String,
    subtitle: String,
    value: String,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "setting_row_scale"
    )
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (focused) Color(0x26FFFFFF) else Color(0x12FFFFFF)
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) ShepherdColors.GlassBorderFocused else ShepherdColors.GlassBorder,
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = ShepherdColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ShepherdColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (focused) Color.White else ShepherdColors.GoldSoft)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (focused) Color(0xFF0A0D16) else ShepherdColors.Gold
            )
        }
    }
}
