package com.shepherdtv.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.ContentMode
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.ScriptureVerse
import com.shepherdtv.launcher.data.WeatherSnapshot
import com.shepherdtv.launcher.ui.theme.ScriptureStyle
import com.shepherdtv.launcher.ui.theme.ShepherdColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun PinnedTopBar(
    settings: LauncherSettings,
    currentVerse: ScriptureVerse,
    showCompactScripture: Boolean,
    activeMode: ContentMode,
    weather: WeatherSnapshot?,
    onToggleMode: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clockText by remember { mutableStateOf(formatCurrentTime()) }
    var dateText by remember { mutableStateOf(formatCurrentDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatCurrentTime()
            dateText = formatCurrentDate()
            delay(15_000L)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (showCompactScripture) 0.58f else 0.18f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 48.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Crisp Apple TV-style clock + date + optional weather
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = clockText,
                fontSize = 34.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-0.5).sp,
                color = ShepherdColors.TextPrimary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = dateText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShepherdColors.TextSecondary,
                    maxLines = 1
                )
                if (weather != null) {
                    val weatherLine = if (weather.cityLabel.isNotBlank()) {
                        "${weather.temperatureDisplay} · ${weather.conditionLabel} · ${weather.cityLabel}"
                    } else {
                        "${weather.temperatureDisplay} · ${weather.conditionLabel}"
                    }
                    Text(
                        text = weatherLine,
                        fontSize = 12.sp,
                        color = ShepherdColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Center: Compact Psalm 23 appears smoothly when scrolled past the Hero Scripture
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = showCompactScripture,
                enter = fadeIn(tween(400)),
                exit = fadeOut(tween(300))
            ) {
                Crossfade(
                    targetState = currentVerse,
                    animationSpec = tween(700),
                    label = "compact_psalm_crossfade"
                ) { verse ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "“${verse.text}”",
                            style = ScriptureStyle.copy(fontSize = 14.sp, lineHeight = 19.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (settings.psalmShowReference) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = verse.reference,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ShepherdColors.Gold
                            )
                        }
                    }
                }
            }
        }

        // Right: Sleek frosted-glass tvOS pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isFamily = activeMode == ContentMode.FAMILY_PG
            val dotColor = if (isFamily) ShepherdColors.FamilyGreen else ShepherdColors.EveningIndigo
            val modeLabel = if (isFamily) "Family" else "Evening"

            GlassPillButton(
                label = modeLabel,
                dotColor = dotColor,
                onClick = onToggleMode
            )
            GlassPillButton(
                label = "Apps",
                onClick = onOpenAllApps
            )
            GlassPillButton(
                label = "Settings",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
fun GlassPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotColor: Color? = null
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pill_scale"
    )
    val shape = RoundedCornerShape(999.dp)

    Row(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(if (focused) Color.White else ShepherdColors.GlassSurface)
            .border(
                width = 1.dp,
                color = if (focused) Color.White else ShepherdColors.GlassBorder,
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp,
            color = if (focused) Color(0xFF0A0D16) else ShepherdColors.TextPrimary
        )
    }
}

private fun formatCurrentTime(): String =
    LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm"))

private fun formatCurrentDate(): String =
    LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d"))
