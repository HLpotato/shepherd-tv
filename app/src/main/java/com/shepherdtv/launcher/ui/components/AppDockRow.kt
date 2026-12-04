package com.shepherdtv.launcher.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.shepherdtv.launcher.data.InstalledApp
import com.shepherdtv.launcher.ui.theme.ShepherdColors

/**
 * CleanMyTV / Apple TV frosted-glass application dock.
 * Displays 16:9 full-bleed Android TV banners (or branded gradient icon cards)
 * inside a floating translucent glass shelf.
 */
@Composable
fun AppDockRow(
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppFocused: (InstalledApp?) -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    val dockShape = RoundedCornerShape(28.dp)

    LaunchedEffect(apps.isNotEmpty()) {
        if (apps.isNotEmpty()) {
            runCatching { firstItemFocusRequester.requestFocus() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 44.dp)
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x1BFFFFFF),
                        Color(0x0CFFFFFF)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x30FFFFFF),
                        Color(0x10FFFFFF)
                    )
                ),
                shape = dockShape
            )
            .padding(vertical = 22.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            itemsIndexed(apps.take(10), key = { _, app -> app.packageName }) { index, app ->
                AppCard(
                    app = app,
                    onClick = { onLaunchApp(app) },
                    onFocusChange = { isFocused ->
                        if (isFocused) onAppFocused(app)
                    },
                    modifier = if (index == 0) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    }
                )
            }
            item(key = "__all_apps__") {
                AllAppsTile(
                    onClick = onOpenAllApps,
                    onFocusChange = { isFocused ->
                        if (isFocused) onAppFocused(null)
                    }
                )
            }
        }
    }
}

@Composable
fun AppCard(
    app: InstalledApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 192.dp,
    cardHeight: Dp = 108.dp,
    onFocusChange: (Boolean) -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.09f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "app_card_scale"
    )
    val labelColor by animateColorAsState(
        targetValue = if (focused) ShepherdColors.TextPrimary else ShepherdColors.TextMuted,
        animationSpec = tween(220),
        label = "app_label_color"
    )

    val shape = RoundedCornerShape(16.dp)
    val bannerBitmap = remember(app.packageName) { app.banner?.toSafeBitmap(maxW = 480, maxH = 270) }
    val iconBitmap = remember(app.packageName) { app.icon?.toSafeBitmap(maxW = 192, maxH = 192) }
    val brandColor = remember(app.accentColor) { Color(app.accentColor) }

    Column(
        modifier = modifier
            .width(cardWidth)
            .zIndex(if (focused) 2f else 0f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .width(cardWidth)
                .height(cardHeight)
                .shadow(
                    elevation = if (focused) 22.dp else 6.dp,
                    shape = shape,
                    ambientColor = brandColor.copy(alpha = 0.65f),
                    spotColor = brandColor.copy(alpha = 0.85f)
                )
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            lerp(Color(0xFF151926), brandColor, 0.34f),
                            lerp(Color(0xFF0C0F18), brandColor, 0.14f)
                        )
                    )
                )
                .border(
                    width = if (focused) 2.5.dp else 1.dp,
                    color = if (focused) ShepherdColors.GlassBorderFocused else Color(0x24FFFFFF),
                    shape = shape
                )
                .onFocusChanged { state ->
                    focused = state.isFocused
                    onFocusChange(state.isFocused)
                }
                .focusable()
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (bannerBitmap != null) {
                // Full-bleed 16:9 Android TV banner
                Image(
                    bitmap = bannerBitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (iconBitmap != null) {
                // Branded ambient gradient tile with crisp centered icon
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(10.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x18FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = iconBitmap.asImageBitmap(),
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ShepherdColors.TextPrimary
                )
            }

            // Subtle top-edge glass specular sheen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = if (focused) 0.14f else 0.06f),
                            0.35f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = if (focused) 0.04f else 0.18f)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = app.label,
            fontSize = 13.sp,
            fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AllAppsTile(
    onClick: () -> Unit,
    onFocusChange: (Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.09f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "all_apps_scale"
    )
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .width(192.dp)
            .zIndex(if (focused) 2f else 0f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .width(192.dp)
                .height(108.dp)
                .clip(shape)
                .background(
                    if (focused) ShepherdColors.GlassSurfaceBright else ShepherdColors.GlassSurface
                )
                .border(
                    width = if (focused) 2.5.dp else 1.dp,
                    color = if (focused) ShepherdColors.GlassBorderFocused else ShepherdColors.GlassBorder,
                    shape = shape
                )
                .onFocusChanged { state ->
                    focused = state.isFocused
                    onFocusChange(state.isFocused)
                }
                .focusable()
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            // Crisp minimalist 2x2 rounded-square grid icon
            val dotColor = if (focused) Color.White else ShepherdColors.TextSecondary
            Canvas(modifier = Modifier.size(30.dp)) {
                val gap = 6.dp.toPx()
                val cell = (size.width - gap) / 2f
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                drawRoundRect(dotColor, Offset(0f, 0f), Size(cell, cell), corner)
                drawRoundRect(dotColor, Offset(cell + gap, 0f), Size(cell, cell), corner)
                drawRoundRect(dotColor, Offset(0f, cell + gap), Size(cell, cell), corner)
                drawRoundRect(dotColor, Offset(cell + gap, cell + gap), Size(cell, cell), corner)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "All Apps",
            fontSize = 13.sp,
            fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal,
            color = if (focused) ShepherdColors.TextPrimary else ShepherdColors.TextMuted,
            maxLines = 1
        )
    }
}

private fun Drawable.toSafeBitmap(maxW: Int, maxH: Int): Bitmap? {
    if (this is BitmapDrawable && bitmap != null) return bitmap
    val w = intrinsicWidth.takeIf { it > 0 } ?: maxW
    val h = intrinsicHeight.takeIf { it > 0 } ?: maxH
    return try {
        val targetW = w.coerceAtMost(maxW)
        val targetH = h.coerceAtMost(maxH)
        val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    } catch (_: Exception) {
        null
    }
}
