package com.shepherdtv.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.CalendarEvent
import com.shepherdtv.launcher.data.ContentMode
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.WeatherSnapshot
import com.shepherdtv.launcher.ui.components.AppDockRow
import com.shepherdtv.launcher.ui.components.HouseholdHubSection
import com.shepherdtv.launcher.ui.components.PinnedTopBar
import com.shepherdtv.launcher.ui.theme.ShepherdColors

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    activeMode: ContentMode,
    weather: WeatherSnapshot?,
    events: List<CalendarEvent>,
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleMode: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShepherdColors.Background)
    ) {
        // Always-visible pinned top bar (never scrolls off screen)
        PinnedTopBar(
            settings = settings,
            activeMode = activeMode,
            weather = weather,
            onToggleMode = onToggleMode,
            onOpenSettings = onOpenSettings
        )

        // Scrollable 10-foot homescreen canvas
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                AppDockRow(
                    apps = apps,
                    onLaunchApp = onLaunchApp,
                    onOpenAllApps = onOpenAllApps
                )
            }

            item {
                HouseholdHubSection(
                    settings = settings,
                    events = events,
                    onOpenSettings = onOpenSettings
                )
            }

            item {
                RecommendationsPreviewBanner(activeMode = activeMode)
            }
        }
    }
}

@Composable
private fun RecommendationsPreviewBanner(activeMode: ContentMode) {
    val modeDesc = if (activeMode == ContentMode.FAMILY_PG) {
        "Family (PG) filter active — mature posters hidden"
    } else {
        "Evening mode active — full catalog enabled"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ShepherdColors.Surface)
            .padding(20.dp)
    ) {
        Text(
            text = "Per-App Recommendations (Phase 3)",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = ShepherdColors.Gold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "YouTube / SmartTube OAuth, Android TV Watch Next, and TMDB/JustWatch per-app rows will render here. ($modeDesc)",
            fontSize = 13.sp,
            color = ShepherdColors.TextSecondary
        )
    }
}
