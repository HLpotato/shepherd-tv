package com.shepherdtv.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shepherdtv.launcher.ui.theme.VisualThemePreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * CleanMyTV / tvOS-inspired full-bleed ambient canvas.
 * Renders soft, GPU-friendly radial aurora gradients and a subtle color wash
 * that responds smoothly to the currently focused app's brand color.
 */
@Composable
fun AmbientBackdrop(
    themeId: String,
    focusedAccentColor: Color?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val preset = VisualThemePreset.fromId(themeId)

    val animatedBaseTop by animateColorAsState(
        targetValue = preset.baseTop,
        animationSpec = tween(700),
        label = "bg_top"
    )
    val animatedBaseBottom by animateColorAsState(
        targetValue = preset.baseBottom,
        animationSpec = tween(700),
        label = "bg_bottom"
    )
    val animatedOrbPrimary by animateColorAsState(
        targetValue = preset.orbPrimary,
        animationSpec = tween(700),
        label = "orb_primary"
    )
    val animatedOrbSecondary by animateColorAsState(
        targetValue = preset.orbSecondary,
        animationSpec = tween(700),
        label = "orb_secondary"
    )
    val animatedOrbWarm by animateColorAsState(
        targetValue = preset.orbWarm,
        animationSpec = tween(700),
        label = "orb_warm"
    )
    val animatedFocusGlow by animateColorAsState(
        targetValue = focusedAccentColor ?: preset.orbPrimary,
        animationSpec = tween(650),
        label = "focus_glow"
    )

    val infinite = rememberInfiniteTransition(label = "aurora_drift")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Deep living-room vertical base gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(animatedBaseTop, animatedBaseBottom)
                )
            )

            // 2. Slow-drifting upper-left ambient aurora orb
            val orb1Center = Offset(
                x = w * (0.20f + 0.06f * cos(phase)),
                y = h * (0.18f + 0.05f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedOrbPrimary.copy(alpha = if (preset == VisualThemePreset.CINEMA) 0.10f else 0.22f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = w * 0.52f
                ),
                center = orb1Center,
                radius = w * 0.52f
            )

            // 3. Slow-drifting upper-right secondary orb
            val orb2Center = Offset(
                x = w * (0.80f + 0.05f * sin(phase * 0.8f)),
                y = h * (0.24f + 0.06f * cos(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedOrbSecondary.copy(alpha = if (preset == VisualThemePreset.CINEMA) 0.09f else 0.20f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = w * 0.48f
                ),
                center = orb2Center,
                radius = w * 0.48f
            )

            // 4. Subtle warm crown glow behind the Psalm 23 scripture hero
            val warmCenter = Offset(x = w * 0.50f, y = h * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedOrbWarm.copy(alpha = if (preset == VisualThemePreset.CINEMA) 0.10f else 0.13f),
                        Color.Transparent
                    ),
                    center = warmCenter,
                    radius = w * 0.38f
                ),
                center = warmCenter,
                radius = w * 0.38f
            )

            // 5. Dynamic focus-reactive ambient glow rising gently behind the glass dock
            val focusCenter = Offset(x = w * 0.50f, y = h * 0.88f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedFocusGlow.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = focusCenter,
                    radius = w * 0.55f
                ),
                center = focusCenter,
                radius = w * 0.55f
            )

            // 6. Subtle cinematic vignette for crisp 10-foot legibility
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Black.copy(alpha = 0.26f),
                    0.22f to Color.Transparent,
                    0.80f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.42f)
                )
            )
        }

        content()
    }
}
