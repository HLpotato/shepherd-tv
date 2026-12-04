package com.shepherdtv.launcher.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.CalendarEvent
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.ui.theme.ScriptureStyle
import com.shepherdtv.launcher.ui.theme.ShepherdColors

@Composable
fun HouseholdHubSection(
    settings: LauncherSettings,
    events: List<CalendarEvent>,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp)
    ) {
        Text(
            text = "HOUSEHOLD",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.4.sp,
            color = ShepherdColors.TextMuted,
            modifier = Modifier.padding(start = 4.dp, bottom = 14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            GlassHubCard(
                eyebrow = "DAILY DEVOTIONAL",
                modifier = Modifier.weight(1f),
                onClick = onOpenSettings
            ) {
                Text(
                    text = settings.dailyDevotionalText,
                    style = ScriptureStyle.copy(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = ShepherdColors.TextPrimary
                    ),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            GlassHubCard(
                eyebrow = if (events.isNotEmpty()) "UPCOMING & FAMILY NOTES" else "FAMILY NOTES",
                modifier = Modifier.weight(1.25f),
                onClick = onOpenSettings
            ) {
                if (events.isNotEmpty()) {
                    events.take(3).forEach { ev ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ShepherdColors.GoldSoft)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = ev.dateLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ShepherdColors.Gold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = ev.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = ShepherdColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (settings.householdNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                if (settings.householdNotes.isNotBlank()) {
                    Text(
                        text = settings.householdNotes,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = ShepherdColors.TextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassHubCard(
    eyebrow: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "hub_card_scale"
    )
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .scale(scale)
            .height(166.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (focused) {
                        listOf(Color(0x24FFFFFF), Color(0x14FFFFFF))
                    } else {
                        listOf(Color(0x14FFFFFF), Color(0x0AFFFFFF))
                    }
                )
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) ShepherdColors.GlassBorderFocused else ShepherdColors.GlassBorder,
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(22.dp)
    ) {
        Text(
            text = eyebrow,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
            color = ShepherdColors.Gold
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}
