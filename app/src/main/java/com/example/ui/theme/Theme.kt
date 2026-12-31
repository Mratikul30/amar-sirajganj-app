package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemePalette(val previewColor: Color, val labelBn: String, val labelEn: String) {
    JAMUNA_TEAL(TealPrimaryLight, "যমুনা টিল", "Jamuna Teal"),
    BENGAL_EMERALD(EmeraldPrimaryLight, "বাংলা পান্না", "Bengal Emerald"),
    SKY_BLUE(BluePrimaryLight, "আকাশী নীল", "Sky Blue"),
    GOLDEN_SUNSET(SunsetPrimaryLight, "সোনালী সূর্যাস্ত", "Golden Sunset")
}

enum class ThemeMode(val labelBn: String, val labelEn: String) {
    LIGHT("লাইট", "Light"),
    DARK("ডার্ক", "Dark"),
    SYSTEM("সিস্টেম", "System")
}

private fun lightSchemeFor(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.JAMUNA_TEAL -> lightColorScheme(
        primary = TealPrimaryLight,
        onPrimary = Color.White,
        primaryContainer = TealContainerLight,
        onPrimaryContainer = TealOnContainerLight,
        secondary = TealSecondaryLight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCCFBF1),
        onSecondaryContainer = Color(0xFF0A4D48),
        tertiary = HeritageAmber,
        onTertiary = Color.White,
        tertiaryContainer = HeritageAmberSoft,
        onTertiaryContainer = Color(0xFF78350F),
        background = WarmOffWhite,
        onBackground = InkPrimary,
        surface = CrispWhite,
        onSurface = InkPrimary,
        surfaceVariant = SoftSlateSurface,
        onSurfaceVariant = InkSecondary,
        outline = SlateBorder,
        outlineVariant = Color(0xFFCBD5E1),
        error = EmergencyRed,
        onError = Color.White,
        errorContainer = EmergencyRedSoft,
        onErrorContainer = EmergencyRedDark
    )

    AppThemePalette.BENGAL_EMERALD -> lightColorScheme(
        primary = EmeraldPrimaryLight,
        onPrimary = Color.White,
        primaryContainer = EmeraldContainerLight,
        onPrimaryContainer = EmeraldOnContainerLight,
        secondary = EmeraldSecondaryLight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD1FAE5),
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = HeritageAmber,
        onTertiary = Color.White,
        tertiaryContainer = HeritageAmberSoft,
        onTertiaryContainer = Color(0xFF78350F),
        background = Color(0xFFF7FAF7),
        onBackground = InkPrimary,
        surface = CrispWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFEFF5F0),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFDAE6DC),
        outlineVariant = Color(0xFFC2D6C5),
        error = EmergencyRed,
        onError = Color.White,
        errorContainer = EmergencyRedSoft,
        onErrorContainer = EmergencyRedDark
    )

    AppThemePalette.SKY_BLUE -> lightColorScheme(
        primary = BluePrimaryLight,
        onPrimary = Color.White,
        primaryContainer = BlueContainerLight,
        onPrimaryContainer = BlueOnContainerLight,
        secondary = BlueSecondaryLight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDBEAFE),
        onSecondaryContainer = Color(0xFF1E3A8A),
        tertiary = HeritageAmber,
        onTertiary = Color.White,
        tertiaryContainer = HeritageAmberSoft,
        onTertiaryContainer = Color(0xFF78350F),
        background = Color(0xFFF6F9FC),
        onBackground = InkPrimary,
        surface = CrispWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFEEF3FA),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFD9E2EF),
        outlineVariant = Color(0xFFC0CEE3),
        error = EmergencyRed,
        onError = Color.White,
        errorContainer = EmergencyRedSoft,
        onErrorContainer = EmergencyRedDark
    )

    AppThemePalette.GOLDEN_SUNSET -> lightColorScheme(
        primary = SunsetPrimaryLight,
        onPrimary = Color.White,
        primaryContainer = SunsetContainerLight,
        onPrimaryContainer = SunsetOnContainerLight,
        secondary = SunsetSecondaryLight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFDE68A),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = TealPrimaryLight,
        onTertiary = Color.White,
        tertiaryContainer = TealContainerLight,
        onTertiaryContainer = TealOnContainerLight,
        background = Color(0xFFFDFBF7),
        onBackground = InkPrimary,
        surface = CrispWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFF6EFE6),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFE8DCCB),
        outlineVariant = Color(0xFFD7C4AA),
        error = EmergencyRed,
        onError = Color.White,
        errorContainer = EmergencyRedSoft,
        onErrorContainer = EmergencyRedDark
    )
}

private fun darkSchemeFor(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.JAMUNA_TEAL -> darkColorScheme(
        primary = TealPrimaryDark,
        onPrimary = TealOnPrimaryDark,
        primaryContainer = TealContainerDark,
        onPrimaryContainer = Color(0xFFCCFBF1),
        secondary = TealPrimaryLight,
        onSecondary = Color.White,
        secondaryContainer = TealSurfaceVarDark,
        onSecondaryContainer = TealPrimaryDark,
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        background = TealBgDark,
        onBackground = DarkInk,
        surface = TealSurfaceDark,
        onSurface = DarkInk,
        surfaceVariant = TealSurfaceVarDark,
        onSurfaceVariant = DarkInkSecondary,
        outline = TealBorderDark,
        outlineVariant = Color(0xFF334E52),
        error = DarkEmergency,
        onError = Color.White,
        errorContainer = DarkEmergencyContainer,
        onErrorContainer = Color(0xFFFECACA)
    )

    AppThemePalette.BENGAL_EMERALD -> darkColorScheme(
        primary = EmeraldPrimaryDark,
        onPrimary = EmeraldOnPrimaryDark,
        primaryContainer = EmeraldContainerDark,
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = EmeraldPrimaryLight,
        onSecondary = Color.White,
        secondaryContainer = EmeraldSurfaceVarDark,
        onSecondaryContainer = EmeraldPrimaryDark,
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        background = EmeraldBgDark,
        onBackground = DarkInk,
        surface = EmeraldSurfaceDark,
        onSurface = DarkInk,
        surfaceVariant = EmeraldSurfaceVarDark,
        onSurfaceVariant = DarkInkSecondary,
        outline = EmeraldBorderDark,
        outlineVariant = Color(0xFF345740),
        error = DarkEmergency,
        onError = Color.White,
        errorContainer = DarkEmergencyContainer,
        onErrorContainer = Color(0xFFFECACA)
    )

    AppThemePalette.SKY_BLUE -> darkColorScheme(
        primary = BluePrimaryDark,
        onPrimary = BlueOnPrimaryDark,
        primaryContainer = BlueContainerDark,
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = BluePrimaryLight,
        onSecondary = Color.White,
        secondaryContainer = BlueSurfaceVarDark,
        onSecondaryContainer = BluePrimaryDark,
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        background = BlueBgDark,
        onBackground = DarkInk,
        surface = BlueSurfaceDark,
        onSurface = DarkInk,
        surfaceVariant = BlueSurfaceVarDark,
        onSurfaceVariant = DarkInkSecondary,
        outline = BlueBorderDark,
        outlineVariant = Color(0xFF385075),
        error = DarkEmergency,
        onError = Color.White,
        errorContainer = DarkEmergencyContainer,
        onErrorContainer = Color(0xFFFECACA)
    )

    AppThemePalette.GOLDEN_SUNSET -> darkColorScheme(
        primary = SunsetPrimaryDark,
        onPrimary = SunsetOnPrimaryDark,
        primaryContainer = SunsetContainerDark,
        onPrimaryContainer = Color(0xFFFEF3C7),
        secondary = SunsetPrimaryLight,
        onSecondary = Color.White,
        secondaryContainer = SunsetSurfaceVarDark,
        onSecondaryContainer = SunsetPrimaryDark,
        tertiary = TealPrimaryDark,
        onTertiary = TealOnPrimaryDark,
        background = SunsetBgDark,
        onBackground = DarkInk,
        surface = SunsetSurfaceDark,
        onSurface = DarkInk,
        surfaceVariant = SunsetSurfaceVarDark,
        onSurfaceVariant = DarkInkSecondary,
        outline = SunsetBorderDark,
        outlineVariant = Color(0xFF5D4632),
        error = DarkEmergency,
        onError = Color.White,
        errorContainer = DarkEmergencyContainer,
        onErrorContainer = Color(0xFFFECACA)
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AmarSirajganjTheme(
    palette: AppThemePalette = AppThemePalette.JAMUNA_TEAL,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) darkSchemeFor(palette) else lightSchemeFor(palette)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
