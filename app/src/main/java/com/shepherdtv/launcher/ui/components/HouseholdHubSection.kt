package com.shepherdtv.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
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
            .padding(horizontal = 36.dp)
    ) {
        Text(
            text = "Household Hub",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = ShepherdColors.TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HubCard(
                title = "Daily Devotional",
                modifier = Modifier.weight(1f),
                onClick = onOpenSettings
            ) {
                Text(
                    text = settings.dailyDevotionalText,
                    style = ScriptureStyle.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HubCard(
                title = "Family Calendar & Notes",
                modifier = Modifier.weight(1.2f),
                onClick = onOpenSettings
            ) {
                if (events.isNotEmpty()) {
                    events.take(3).forEach { ev ->
                        Text(
                            text = "• ${ev.title} (${ev.dateLabel})",
                            fontSize = 13.sp,
                            color = ShepherdColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = settings.householdNotes,
                    fontSize = 13.sp,
                    color = ShepherdColors.TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HubCard(
                title = "Smart Home (v1.1)",
                modifier = Modifier.weight(0.8f),
                onClick = onOpenSettings
            ) {
                Text(
                    text = "Reserved slot for Home Assistant status & quick toggles.",
                    fontSize = 13.sp,
                    color = ShepherdColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun HubCard(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .height(148.dp)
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
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = ShepherdColors.Gold
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}
