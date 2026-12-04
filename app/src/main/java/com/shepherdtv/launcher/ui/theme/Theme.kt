package com.shepherdtv.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ShepherdColors {
    val Background = Color(0xFF060913)
    val Surface = Color(0xFF121622)
    val SurfaceElevated = Color(0xFF1B2132)

    // CleanMyTV / tvOS frosted glass tokens
    val GlassSurface = Color(0x14FFFFFF)       // ~8% white
    val GlassSurfaceBright = Color(0x22FFFFFF) // ~13% white
    val GlassDock = Color(0x11FFFFFF)          // ~7% white
    val GlassBorder = Color(0x26FFFFFF)        // ~15% white hairline
    val GlassBorderFocused = Color(0xF0FFFFFF) // luminous crisp white focus ring

    val Gold = Color(0xFFE5C07B)
    val GoldSoft = Color(0x2CE5C07B)
    val TextPrimary = Color(0xFFF6F5F1)
    val TextSecondary = Color(0xB8DDE3F0)
    val TextMuted = Color(0x7AC8D1E3)

    val FamilyGreen = Color(0xFF5EE09B)
    val EveningIndigo = Color(0xFF8EA2FF)
}

enum class VisualThemePreset(
    val id: String,
    val displayName: String,
    val description: String,
    val baseTop: Color,
    val baseBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbWarm: Color
) {
    AURORA(
        id = "AURORA",
        displayName = "Aurora",
        description = "Deep midnight navy with drifting teal & indigo light",
        baseTop = Color(0xFF070C1A),
        baseBottom = Color(0xFF04060D),
        orbPrimary = Color(0xFF14B8A6),
        orbSecondary = Color(0xFF6366F1),
        orbWarm = Color(0xFFD4AF6A)
    ),
    CINEMA(
        id = "CINEMA",
        displayName = "Cinema",
        description = "True OLED obsidian with subtle warm top spotlight",
        baseTop = Color(0xFF090A0D),
        baseBottom = Color(0xFF020305),
        orbPrimary = Color(0xFF475569),
        orbSecondary = Color(0xFF1E293B),
        orbWarm = Color(0xFFC9A25B)
    ),
    HEARTH(
        id = "HEARTH",
        displayName = "Hearth",
        description = "Warm espresso charcoal with cozy golden ember glow",
        baseTop = Color(0xFF130E0C),
        baseBottom = Color(0xFF080606),
        orbPrimary = Color(0xFFD97706),
        orbSecondary = Color(0xFF7C2D12),
        orbWarm = Color(0xFFE5C07B)
    ),
    MIDNIGHT(
        id = "MIDNIGHT",
        displayName = "Midnight",
        description = "Crisp deep slate blue with calm moonlight wash",
        baseTop = Color(0xFF08101E),
        baseBottom = Color(0xFF04070E),
        orbPrimary = Color(0xFF3B82F6),
        orbSecondary = Color(0xFF0EA5E9),
        orbWarm = Color(0xFF94A3B8)
    );

    companion object {
        fun fromId(id: String): VisualThemePreset =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA
    }
}

private val ShepherdColorScheme = darkColorScheme(
    primary = ShepherdColors.Gold,
    onPrimary = ShepherdColors.Background,
    background = ShepherdColors.Background,
    onBackground = ShepherdColors.TextPrimary,
    surface = ShepherdColors.Surface,
    onSurface = ShepherdColors.TextPrimary,
    surfaceVariant = ShepherdColors.SurfaceElevated,
    onSurfaceVariant = ShepherdColors.TextSecondary
)

val ScriptureHeroStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Normal,
    fontSize = 26.sp,
    lineHeight = 36.sp,
    letterSpacing = 0.2.sp,
    color = ShepherdColors.TextPrimary
)

val ScriptureStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontStyle = FontStyle.Italic,
    fontSize = 16.sp,
    lineHeight = 23.sp,
    color = ShepherdColors.TextPrimary
)

private val ShepherdTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        letterSpacing = (-0.3).sp,
        color = ShepherdColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = ShepherdColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ShepherdColors.TextSecondary
    )
)

@Composable
fun ShepherdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShepherdColorScheme,
        typography = ShepherdTypography,
        content = content
    )
}
