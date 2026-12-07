package com.youssef.naghma.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.youssef.naghma.R

/**
 * Design copied in full from nada (f0uri/nada, app/src/main/assets/styles.css):
 * warm sand/cream stage, terracotta accent, glass cards, IBM Plex Sans Arabic.
 * Light tokens are nada's :root, dark tokens are nada's html[data-theme="dark"].
 */
object NadaColors {
    // Light
    val SandLight = Color(0xFFEFE6DA)
    val CreamLight = Color(0xFFF7F1E8)
    val InkLight = Color(0xFF2B241E)
    val MutedLight = Color(0xFF7C7369)
    val SoftLight = Color(0xFFA3988C)
    val PlaceholderLight = Color(0xFF9A8F84)
    val AccentLight = Color(0xFFB56A4E)
    val AccentDarkLight = Color(0xFF9A553C)
    val AccentTopLight = Color(0xFFC88468)
    val SageLight = Color(0xFF6D8A75)
    val GlassLight = Color(0x75FFFFFF)
    val LineLight = Color(0x9EFFFFFF)
    val FieldLight = Color(0x9EFFFFFF)
    val ChipLight = Color(0x7AFFFFFF)
    val GhostLight = Color(0xB8FFFFFF)
    val SecondaryLight = Color(0x85FFFFFF)
    val StageLight = Color(0xFFE7D9C8)
    // Dark
    val SandDark = Color(0xFF1C1814)
    val CreamDark = Color(0xFF241F1A)
    val InkDark = Color(0xFFF3ECE3)
    val MutedDark = Color(0xFFB5AAA0)
    val SoftDark = Color(0xFF8D8278)
    val PlaceholderDark = Color(0xFF8A8076)
    val AccentDark = Color(0xFFD08A6E)
    val AccentDarkDark = Color(0xFFE0B09A)
    val GlassDark = Color(0x14FFFFFF)
    val LineDark = Color(0x1FFFFFFF)
    val FieldDark = Color(0x14FFFFFF)
    val ChipDark = Color(0x14FFFFFF)
    val GhostDark = Color(0x1AFFFFFF)
    val SecondaryDark = Color(0x1AFFFFFF)
    val StageDark = Color(0xFF14110E)
    // Shared
    val PrimaryTextOnAccent = Color(0xFFFFF8F3)
}

val NadaFonts = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold)
)

private val LightColors = lightColorScheme(
    primary = NadaColors.AccentLight,
    onPrimary = NadaColors.PrimaryTextOnAccent,
    primaryContainer = Color(0xFFE7C2AF),
    onPrimaryContainer = NadaColors.AccentDarkLight,
    secondary = NadaColors.SageLight,
    onSecondary = Color(0xFFFFFFFF),
    tertiary = NadaColors.AccentLight,
    onTertiary = NadaColors.PrimaryTextOnAccent,
    background = NadaColors.SandLight,
    onBackground = NadaColors.InkLight,
    surface = NadaColors.CreamLight,
    onSurface = NadaColors.InkLight,
    surfaceVariant = NadaColors.StageLight,
    onSurfaceVariant = NadaColors.MutedLight,
    error = NadaColors.AccentLight,
    onError = NadaColors.PrimaryTextOnAccent,
    outline = Color(0xFFD8CFC4)
)

private val DarkColors = darkColorScheme(
    primary = NadaColors.AccentDark,
    onPrimary = NadaColors.SandDark,
    primaryContainer = Color(0xFF4A3428),
    onPrimaryContainer = NadaColors.AccentDarkDark,
    secondary = NadaColors.SageLight,
    onSecondary = NadaColors.StageDark,
    tertiary = NadaColors.AccentDark,
    onTertiary = NadaColors.SandDark,
    background = NadaColors.SandDark,
    onBackground = NadaColors.InkDark,
    surface = NadaColors.CreamDark,
    onSurface = NadaColors.InkDark,
    surfaceVariant = NadaColors.StageDark,
    onSurfaceVariant = NadaColors.MutedDark,
    error = NadaColors.AccentDark,
    onError = NadaColors.SandDark,
    outline = Color(0xFF3A332C)
)

/** Warm vertical stage gradient, nada's --phone (light) / dark phone gradient. */
@Composable
fun nadaBackgroundBrush(): Brush {
    return if (isSystemInDarkTheme()) {
        Brush.verticalGradient(
            listOf(Color(0xFF221D18), Color(0xFF1A1612), Color(0xFF14110E))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFFF6EFE6), Color(0xFFEFE4D6), Color(0xFFE7D8C8))
        )
    }
}

@Composable
fun NaghmaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(
            displayLarge = TextStyle(fontFamily = NadaFonts, fontSize = 57.sp),
            displayMedium = TextStyle(fontFamily = NadaFonts, fontSize = 45.sp),
            displaySmall = TextStyle(fontFamily = NadaFonts, fontSize = 36.sp),
            headlineLarge = TextStyle(fontFamily = NadaFonts, fontSize = 32.sp),
            headlineMedium = TextStyle(fontFamily = NadaFonts, fontSize = 28.sp),
            headlineSmall = TextStyle(fontFamily = NadaFonts, fontSize = 24.sp),
            titleLarge = TextStyle(fontFamily = NadaFonts, fontSize = 22.sp, fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontFamily = NadaFonts, fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            titleSmall = TextStyle(fontFamily = NadaFonts, fontSize = 14.sp, fontWeight = FontWeight.Medium),
            bodyLarge = TextStyle(fontFamily = NadaFonts, fontSize = 16.sp),
            bodyMedium = TextStyle(fontFamily = NadaFonts, fontSize = 14.sp),
            bodySmall = TextStyle(fontFamily = NadaFonts, fontSize = 12.sp),
            labelLarge = TextStyle(fontFamily = NadaFonts, fontSize = 14.sp, fontWeight = FontWeight.Medium),
            labelMedium = TextStyle(fontFamily = NadaFonts, fontSize = 12.sp),
            labelSmall = TextStyle(fontFamily = NadaFonts, fontSize = 11.sp)
        ),
        content = content
    )
}
