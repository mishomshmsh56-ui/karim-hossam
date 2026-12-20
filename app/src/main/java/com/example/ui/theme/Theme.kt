package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage

private val SaleLightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = PureWhiteBg,
    primaryContainer = SkyContainerSoft,
    onPrimaryContainer = SkyOnContainer,
    secondary = SkyDeep,
    onSecondary = PureWhiteBg,
    secondaryContainer = SkyContainerSoft,
    onSecondaryContainer = SkyOnContainer,
    tertiary = VerifiedEmerald,
    onTertiary = PureWhiteBg,
    tertiaryContainer = VerifiedEmeraldSoft,
    onTertiaryContainer = VerifiedEmerald,
    background = PureWhiteBg,
    onBackground = DeepNavyInk,
    surface = PureWhiteBg,
    onSurface = DeepNavyInk,
    surfaceVariant = IceSkySurface,
    onSurfaceVariant = SlateMuted,
    outline = SkyHairline,
    outlineVariant = SkyOutlineSubtle,
    error = SaleCrimson,
    onError = PureWhiteBg
)

private val SaleDarkColorScheme = darkColorScheme(
    primary = DarkSkyPrimary,
    onPrimary = DarkSkyBg,
    primaryContainer = DarkSkyContainer,
    onPrimaryContainer = DarkOnSkyContainer,
    secondary = DarkSkyPrimary,
    onSecondary = DarkSkyBg,
    secondaryContainer = DarkSkyContainer,
    onSecondaryContainer = DarkOnSkyContainer,
    tertiary = DarkEmerald,
    onTertiary = DarkSkyBg,
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = DarkOnEmeraldContainer,
    background = DarkSkyBg,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkElevatedSurface,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkHairline,
    outlineVariant = DarkHairline,
    error = DarkErrorRed,
    onError = DarkSkyBg
)

val SaleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.AR }

@Composable
fun SaleTheme(
    language: AppLanguage = AppLanguage.AR,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SaleDarkColorScheme else SaleLightColorScheme
    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SaleTypography,
            shapes = SaleShapes,
            content = content
        )
    }
}
