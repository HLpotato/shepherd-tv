package com.shepherdtv.launcher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.ui.components.AmbientBackdrop
import com.shepherdtv.launcher.ui.components.AppCard
import com.shepherdtv.launcher.ui.components.GlassPillButton
import com.shepherdtv.launcher.ui.theme.ShepherdColors

@Composable
fun AllAppsScreen(
    themeId: String,
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onBack: () -> Unit
) {
    var focusedAccent by remember { mutableStateOf<Color?>(null) }

    AmbientBackdrop(
        themeId = themeId,
        focusedAccentColor = focusedAccent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillButton(label = "Back", onClick = onBack)
                Spacer(modifier = Modifier.width(20.dp))
                Text(
                    text = "All Apps",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.3).sp,
                    color = ShepherdColors.TextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${apps.size}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShepherdColors.TextMuted
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 196.dp),
                contentPadding = PaddingValues(top = 28.dp, bottom = 44.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppCard(
                        app = app,
                        cardWidth = 196.dp,
                        cardHeight = 110.dp,
                        onClick = { onLaunchApp(app) },
                        onFocusChange = { isFocused ->
                            if (isFocused) focusedAccent = Color(app.accentColor)
                        }
                    )
                }
            }
        }
    }
}
