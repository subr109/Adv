package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage

private val LightColorScheme = lightColorScheme(
    primary = ChambersNavy,
    onPrimary = Color.White,
    primaryContainer = ChambersNavyContainer,
    onPrimaryContainer = OnChambersNavyContainer,
    secondary = BurnishedBrass,
    onSecondary = Color.White,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = OnBrassContainer,
    tertiary = BengalTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = LegalPaper,
    onBackground = InkCharcoal,
    surface = Color.White,
    onSurface = InkCharcoal,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = InkMuted,
    outline = HairlineStone,
    error = ClashAlertFg,
    onError = Color.White,
    errorContainer = ClashAlertBg,
    onErrorContainer = ClashAlertFg,
)

private val DarkColorScheme = darkColorScheme(
    primary = WarmBrass,
    onPrimary = ChambersNavy,
    primaryContainer = ChambersNavyLight,
    onPrimaryContainer = DarkInk,
    secondary = WarmBrass,
    onSecondary = ChambersNavy,
    secondaryContainer = Color(0xFF3C2D12),
    onSecondaryContainer = BrassContainer,
    tertiary = Color(0xFFF28B76),
    onTertiary = Color(0xFF421006),
    tertiaryContainer = Color(0xFF5F1D10),
    onTertiaryContainer = TerracottaContainer,
    background = DarkSlateBg,
    onBackground = DarkInk,
    surface = DarkSlateSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSlateVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

val AdvocateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AdvocateDeskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val fontFamily = when (language) {
        AppLanguage.BANGLA -> NotoSansBengaliFontFamily
        AppLanguage.HINDI -> NotoSansDevanagariFontFamily
        AppLanguage.ENGLISH -> PlusJakartaFontFamily
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildAdvocateTypography(fontFamily),
        shapes = AdvocateShapes,
        content = content,
    )
}
