package com.tkofficial.faabox.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

@Immutable
data class AnimationConfig(
    val masterEnabled: Boolean = true,
    val screenTransitions: Boolean = true,
    val cardButtonEffects: Boolean = true,
    val popupAnimations: Boolean = true,
    val bannerMotion: Boolean = true,
    val loadingShimmer: Boolean = true,
    val backgroundParallax: Boolean = true,
    val reducedEffects: Boolean = false
) {
    val effectiveTransitions get() = masterEnabled && screenTransitions
    val effectiveCardEffects get() = masterEnabled && cardButtonEffects
    val effectivePopups get() = masterEnabled && popupAnimations
    val effectiveBanner get() = masterEnabled && bannerMotion
    val effectiveShimmer get() = masterEnabled && loadingShimmer
    val effectiveParallax get() = masterEnabled && backgroundParallax
}

val LocalFaaBoxPalette = staticCompositionLocalOf {
    paletteForPreset(ThemePreset.EMERALD_SOFT, systemIsDark = true)
}

val LocalAnimationConfig = staticCompositionLocalOf { AnimationConfig() }

val FaaBoxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FaaBoxTheme(
    preset: ThemePreset = ThemePreset.EMERALD_SOFT,
    customAccent: Long? = null,
    isBangla: Boolean = false,
    animationConfig: AnimationConfig = AnimationConfig(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val palette = paletteForPreset(preset, systemDark, customAccent)

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.elevatedCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.glassBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.elevatedCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            outline = palette.glassBorder
        )
    }

    CompositionLocalProvider(
        LocalFaaBoxPalette provides palette,
        LocalAnimationConfig provides animationConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = faaBoxTypography(isBangla),
            shapes = FaaBoxShapes,
            content = content
        )
    }
}

object FaaBoxThemeTokens {
    val palette: FaaBoxPalette
        @Composable get() = LocalFaaBoxPalette.current

    val animations: AnimationConfig
        @Composable get() = LocalAnimationConfig.current
}
