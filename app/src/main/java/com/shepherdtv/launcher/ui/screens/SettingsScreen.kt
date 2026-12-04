package com.shepherdtv.launcher.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.PgModeEvaluator
import com.shepherdtv.launcher.ui.theme.ShepherdColors

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    phoneConfigUrl: String,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShepherdColors.Background)
            .padding(36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsActionButton(label = "← Back", onClick = onBack)
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = "Shepherd TV Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShepherdColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Phone Web Config Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ShepherdColors.Surface)
                .border(1.dp, ShepherdColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Configure from your Phone or Laptop (Same Wi-Fi)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShepherdColors.Gold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phoneConfigUrl,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ShepherdColors.TextPrimary
            )
            Text(
                text = "Use the web UI to easily paste your iCal URL, weather location, custom ESV/NIV/NLT verses, and family notes. Everything stays local on this TV.",
                fontSize = 12.sp,
                color = ShepherdColors.TextSecondary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingRowCard(
                    title = "Scheduled PG / Family Mode",
                    subtitle = if (settings.pgScheduleEnabled) "Automatically switches between Family PG and Evening" else "Schedule paused (manual only)",
                    value = if (settings.pgScheduleEnabled) "Enabled" else "Disabled",
                    onClick = {
                        onUpdateSettings { it.copy(pgScheduleEnabled = !it.pgScheduleEnabled) }
                    }
                )
            }

            item {
                SettingRowCard(
                    title = "PG Mode Start Time",
                    subtitle = "Press OK to advance by 1 hour",
                    value = PgModeEvaluator.formatTime(settings.pgStartHour, settings.pgStartMinute),
                    onClick = {
                        onUpdateSettings { it.copy(pgStartHour = (it.pgStartHour + 1) % 24) }
                    }
                )
            }

            item {
                SettingRowCard(
                    title = "PG Mode End Time (Evening Starts)",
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
                    subtitle = "Cycle between Auto (schedule), Family PG, and Evening",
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
                    subtitle = "KJV & WEB are bundled offline; use Phone Web UI for custom ESV/NIV/NLT",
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
                    title = "Psalm 23 Rotation Interval",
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
                    title = "Prefer SmartTube for YouTube Links",
                    subtitle = "Falls back to stock YouTube if SmartTube is not installed",
                    value = if (settings.preferSmartTube) "SmartTube" else "YouTube",
                    onClick = {
                        onUpdateSettings { it.copy(preferSmartTube = !it.preferSmartTube) }
                    }
                )
            }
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
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) ShepherdColors.SurfaceElevated else ShepherdColors.Surface)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) ShepherdColors.Gold else Color(0xFF282E3D),
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShepherdColors.TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ShepherdColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = ShepherdColors.Gold
        )
    }
}

@Composable
private fun SettingsActionButton(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (focused) ShepherdColors.Gold else ShepherdColors.SurfaceElevated)
            .border(1.5.dp, if (focused) Color.White else ShepherdColors.Gold, shape)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (focused) ShepherdColors.Background else ShepherdColors.TextPrimary
        )
    }
}
