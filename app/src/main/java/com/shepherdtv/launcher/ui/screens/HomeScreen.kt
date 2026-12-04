package com.shepherdtv.launcher.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.CalendarEvent
import com.shepherdtv.launcher.data.ContentMode
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.Psalm23Data
import com.shepherdtv.launcher.data.ScriptureVerse
import com.shepherdtv.launcher.data.WeatherSnapshot
import com.shepherdtv.launcher.ui.components.AmbientBackdrop
import com.shepherdtv.launcher.ui.components.AppDockRow
import com.shepherdtv.launcher.ui.components.HouseholdHubSection
import com.shepherdtv.launcher.ui.components.PinnedTopBar
import com.shepherdtv.launcher.ui.theme.ScriptureHeroStyle
import com.shepherdtv.launcher.ui.theme.ShepherdColors
import kotlinx.coroutines.delay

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
    val currentVerse = verses[verseIndex % verses.size]

    var focusedAccentColor by remember { mutableStateOf<Color?>(null) }
    val listState = rememberLazyListState()
    val showCompactScripture by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    AmbientBackdrop(
        themeId = settings.visualTheme,
        focusedAccentColor = focusedAccentColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Always-visible floating top bar (minimalist clock, weather, pills + compact Psalm 23 when scrolled)
            PinnedTopBar(
                settings = settings,
                currentVerse = currentVerse,
                showCompactScripture = showCompactScripture,
                activeMode = activeMode,
                weather = weather,
                onToggleMode = onToggleMode,
                onOpenAllApps = onOpenAllApps,
                onOpenSettings = onOpenSettings
            )

            // Airy 10-foot living-room canvas
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 52.dp),
                verticalArrangement = Arrangement.spacedBy(34.dp)
            ) {
                // 1. Serene Editorial Psalm 23 Hero (Apple TV Top Shelf breathing room)
                item(key = "scripture_hero") {
                    ScriptureHeroShowcase(
                        verse = currentVerse,
                        verseIndex = verseIndex % verses.size,
                        totalVerses = verses.size,
                        showReference = settings.psalmShowReference
                    )
                }

                // 2. Signature CleanMyTV Frosted-Glass App Dock
                item(key = "glass_dock") {
                    AppDockRow(
                        apps = apps,
                        onLaunchApp = onLaunchApp,
                        onAppFocused = { app ->
                            focusedAccentColor = app?.let { Color(it.accentColor) }
                        },
                        onOpenAllApps = onOpenAllApps
                    )
                }

                // 3. Household Hub (cleanly below the fold on D-pad Down)
                item(key = "household_hub") {
                    HouseholdHubSection(
                        settings = settings,
                        events = events,
                        onOpenSettings = onOpenSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun ScriptureHeroShowcase(
    verse: ScriptureVerse,
    verseIndex: Int,
    totalVerses: Int,
    showReference: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 72.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Delicate gold hairline accent
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(2.dp)
                .clip(CircleShape)
                .background(ShepherdColors.Gold.copy(alpha = 0.72f))
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .height(92.dp),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = verse,
                animationSpec = tween(durationMillis = 1000),
                label = "psalm_hero_crossfade"
            ) { v ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "“${v.text}”",
                        style = ScriptureHeroStyle,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showReference) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = v.reference.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.6.sp,
                            color = ShepherdColors.Gold.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Minimalist verse progress dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalVerses) { idx ->
                val isCurrent = idx == verseIndex
                val dotWidth by animateDpAsState(
                    targetValue = if (isCurrent) 20.dp else 5.dp,
                    animationSpec = tween(400),
                    label = "dot_width"
                )
                Box(
                    modifier = Modifier
                        .width(dotWidth)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) ShepherdColors.Gold else Color.White.copy(alpha = 0.22f)
                        )
                )
            }
        }
    }
}
