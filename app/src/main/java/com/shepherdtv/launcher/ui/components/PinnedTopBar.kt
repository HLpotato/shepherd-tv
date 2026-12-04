package com.shepherdtv.launcher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.ContentMode
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.Psalm23Data
import com.shepherdtv.launcher.data.WeatherSnapshot
import com.shepherdtv.launcher.ui.theme.ScriptureStyle
import com.shepherdtv.launcher.ui.theme.ShepherdColors
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun PinnedTopBar(
    settings: LauncherSettings,
    activeMode: ContentMode,
    weather: WeatherSnapshot?,
    onToggleMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val verses = remember(settings.psalmTranslation, settings.psalmCustomVerses) {
        Psalm23Data.resolveVerses(settings.psalmTranslation, settings.psalmCustomVerses)
    }

    var verseIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(verses, settings.psalmIntervalSeconds) {
        while (true) {
            delay(settings.psalmIntervalSeconds * 1000L)
            verseIndex = (verseIndex + 1) % verses.size
        }
    }

    var clockText by remember { mutableStateOf(formatCurrentTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatCurrentTime()
            delay(15_000L)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xE6111318))
            .padding(horizontal = 36.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Clock + Weather
        Column(modifier = Modifier.width(170.dp)) {
            Text(
                text = clockText,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShepherdColors.TextPrimary
            )
            val weatherLine = when {
                weather != null && weather.cityLabel.isNotBlank() ->
                    "${weather.temperatureDisplay} • ${weather.conditionLabel} (${weather.cityLabel})"
                weather != null ->
                    "${weather.temperatureDisplay} • ${weather.conditionLabel}"
                else -> "Set weather in Settings"
            }
            Text(
                text = weatherLine,
                fontSize = 12.sp,
                color = ShepherdColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Center: Always-visible rotating Psalm 23 verse-by-verse
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val currentVerse = verses[verseIndex % verses.size]
            Crossfade(
                targetState = currentVerse,
                animationSpec = tween(durationMillis = 900),
                label = "psalm23_crossfade"
            ) { verse ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "“${verse.text}”",
                        style = ScriptureStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (settings.psalmShowReference) {
                        Text(
                            text = verse.reference,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = ShepherdColors.Gold
                        )
                    }
                }
            }
        }

        // Right: Family (PG) / Evening Quick Pill + Settings button
        Row(verticalAlignment = Alignment.CenterVertically) {
            val isFamily = activeMode == ContentMode.FAMILY_PG
            val pillColor = if (isFamily) ShepherdColors.FamilyGreen else ShepherdColors.EveningIndigo
            val pillLabel = if (isFamily) "Family PG" else "Evening"

            TopBarPill(
                label = pillLabel,
                accentColor = pillColor,
                onClick = onToggleMode
            )
            Spacer(modifier = Modifier.width(10.dp))
            TopBarPill(
                label = "Settings",
                accentColor = ShepherdColors.Gold,
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun TopBarPill(
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (focused) accentColor else ShepherdColors.SurfaceElevated)
            .border(1.5.dp, if (focused) Color.White else accentColor.copy(alpha = 0.6f), shape)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (focused) ShepherdColors.Background else ShepherdColors.TextPrimary
        )
    }
}

private fun formatCurrentTime(): String =
    LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"))
