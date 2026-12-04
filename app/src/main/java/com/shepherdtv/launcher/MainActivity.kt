package com.shepherdtv.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shepherdtv.launcher.data.CalendarEvent
import com.shepherdtv.launcher.data.CalendarService
import com.shepherdtv.launcher.data.ContentMode
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.data.InstalledAppsProvider
import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.PgModeEvaluator
import com.shepherdtv.launcher.data.SettingsRepository
import com.shepherdtv.launcher.data.WeatherService
import com.shepherdtv.launcher.data.WeatherSnapshot
import com.shepherdtv.launcher.server.LocalConfigServer
import com.shepherdtv.launcher.ui.screens.AllAppsScreen
import com.shepherdtv.launcher.ui.screens.HomeScreen
import com.shepherdtv.launcher.ui.screens.SettingsScreen
import com.shepherdtv.launcher.ui.theme.ShepherdTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class LauncherRoute { HOME, ALL_APPS, SETTINGS }

class MainActivity : ComponentActivity() {
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var localConfigServer: LocalConfigServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsRepository = SettingsRepository(applicationContext)
        localConfigServer = LocalConfigServer(settingsRepository)
        localConfigServer.start()

        setContent {
            ShepherdTheme {
                val scope = rememberCoroutineScope()
                val settings by settingsRepository.settingsFlow
                    .collectAsStateWithLifecycle(initialValue = LauncherSettings())

                var route by remember { mutableStateOf(LauncherRoute.HOME) }
                var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
                var weather by remember { mutableStateOf<WeatherSnapshot?>(null) }
                var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
                var activeMode by remember { mutableStateOf(PgModeEvaluator.evaluate(settings)) }

                LaunchedEffect(Unit) {
                    apps = InstalledAppsProvider.loadApps(applicationContext)
                }

                // Re-evaluate PG schedule every minute or when settings change
                LaunchedEffect(settings) {
                    while (true) {
                        activeMode = PgModeEvaluator.evaluate(settings)
                        delay(60_000L)
                    }
                }

                // Refresh weather when coordinates/units change
                LaunchedEffect(
                    settings.weatherLatitude,
                    settings.weatherLongitude,
                    settings.weatherUseFahrenheit,
                    settings.weatherCityLabel
                ) {
                    weather = WeatherService.fetch(
                        latitude = settings.weatherLatitude,
                        longitude = settings.weatherLongitude,
                        useFahrenheit = settings.weatherUseFahrenheit,
                        cityLabel = settings.weatherCityLabel
                    )
                }

                // Refresh private iCal events when URL changes
                LaunchedEffect(settings.icalUrl) {
                    events = CalendarService.fetchUpcoming(settings.icalUrl)
                }

                BackHandler(enabled = route != LauncherRoute.HOME) {
                    route = LauncherRoute.HOME
                }

                val launchApp: (InstalledApp) -> Unit = { app ->
                    try {
                        startActivity(app.launchIntent)
                    } catch (_: Exception) {
                        // Ignore if app cannot be launched
                    }
                }

                when (route) {
                    LauncherRoute.HOME -> HomeScreen(
                        settings = settings,
                        activeMode = activeMode,
                        weather = weather,
                        events = events,
                        apps = apps,
                        onLaunchApp = launchApp,
                        onToggleMode = {
                            val nextOverride = if (activeMode == ContentMode.FAMILY_PG) {
                                "EVENING"
                            } else {
                                "FAMILY"
                            }
                            scope.launch {
                                settingsRepository.update { it.copy(manualModeOverride = nextOverride) }
                            }
                        },
                        onOpenAllApps = { route = LauncherRoute.ALL_APPS },
                        onOpenSettings = { route = LauncherRoute.SETTINGS }
                    )

                    LauncherRoute.ALL_APPS -> AllAppsScreen(
                        themeId = settings.visualTheme,
                        apps = apps,
                        onLaunchApp = launchApp,
                        onBack = { route = LauncherRoute.HOME }
                    )

                    LauncherRoute.SETTINGS -> SettingsScreen(
                        settings = settings,
                        phoneConfigUrl = localConfigServer.getLocalUrl(),
                        onUpdateSettings = { transform ->
                            scope.launch { settingsRepository.update(transform) }
                        },
                        onBack = { route = LauncherRoute.HOME }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        localConfigServer.stop()
        super.onDestroy()
    }
}
