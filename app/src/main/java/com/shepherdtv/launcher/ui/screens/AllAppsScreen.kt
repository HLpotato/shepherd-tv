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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.ui.components.AppCard
import com.shepherdtv.launcher.ui.theme.ShepherdColors

@Composable
fun AllAppsScreen(
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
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
            var focused by remember { mutableStateOf(false) }
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (focused) ShepherdColors.Gold else ShepherdColors.SurfaceElevated)
                    .border(1.5.dp, if (focused) Color.White else ShepherdColors.Gold, shape)
                    .onFocusChanged { focused = it.isFocused }
                    .focusable()
                    .clickable(onClick = onBack)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "← Back",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (focused) ShepherdColors.Background else ShepherdColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = "All Installed Apps (${apps.size})",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShepherdColors.TextPrimary
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 144.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 36.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppCard(app = app, onClick = { onLaunchApp(app) })
            }
        }
    }
}
