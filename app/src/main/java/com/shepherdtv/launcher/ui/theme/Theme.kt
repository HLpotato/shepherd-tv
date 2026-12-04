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
    val Background = Color(0xFF111318)
    val Surface = Color(0xFF1A1E27)
    val SurfaceElevated = Color(0xFF232836)
    val Gold = Color(0xFFD4AF6A)
    val GoldSoft = Color(0x33D4AF6A)
    val TextPrimary = Color(0xFFF3F1EB)
    val TextSecondary = Color(0xFFA7B0C0)
    val FamilyGreen = Color(0xFF6CC497)
    val EveningIndigo = Color(0xFF8B9DFF)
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

val ScriptureStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontStyle = FontStyle.Italic,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    color = ShepherdColors.TextPrimary
)

private val ShepherdTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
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
