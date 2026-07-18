package com.neuralburn.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Cosmetic themes unlocked through the streak system. The string ids match the
 * values persisted in [com.neuralburn.domain.model.UserProfile.unlockedThemes].
 */
enum class AppTheme(val id: String, val displayName: String, val unlockStreak: Int) {
    DEFAULT("default", "NeuralBurn", 0),
    INFERNO("inferno", "Inferno Mode", 30),
    AURORA("aurora", "Aurora", 60);

    companion object {
        fun fromId(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * Brand colors that don't map cleanly onto Material's [androidx.compose.material3.ColorScheme]
 * (combo accent, timer gradient, feedback states). Exposed via [LocalNbColors].
 */
@Immutable
data class NbExtendedColors(
    val accent: Color,
    val accentDim: Color,
    val combo: Color,
    val correct: Color,
    val wrong: Color,
    val warning: Color,
    val timerGreen: Color,
    val timerYellow: Color,
    val timerRed: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val surfaceHigh: Color,
)

val LocalNbColors = staticCompositionLocalOf {
    NbExtendedColors(
        accent = NbColors.Cyan,
        accentDim = NbColors.CyanDim,
        combo = NbColors.AcidYellow,
        correct = NbColors.Correct,
        wrong = NbColors.Wrong,
        warning = NbColors.Warning,
        timerGreen = NbColors.TimerGreen,
        timerYellow = NbColors.TimerYellow,
        timerRed = NbColors.TimerRed,
        textSecondary = NbColors.TextSecondary,
        textMuted = NbColors.TextMuted,
        surfaceHigh = NbColors.SurfaceHigh,
    )
}

object NbTheme {
    val colors: NbExtendedColors
        @Composable @ReadOnlyComposable get() = LocalNbColors.current
}

private fun defaultScheme() = darkColorScheme(
    primary = NbColors.Cyan,
    onPrimary = NbColors.Base,
    secondary = NbColors.AcidYellow,
    onSecondary = NbColors.Base,
    tertiary = NbColors.Magenta,
    background = NbColors.Base,
    onBackground = NbColors.TextPrimary,
    surface = NbColors.Surface,
    onSurface = NbColors.TextPrimary,
    surfaceVariant = NbColors.SurfaceHigh,
    onSurfaceVariant = NbColors.TextSecondary,
    outline = NbColors.Outline,
    error = NbColors.Wrong,
    onError = NbColors.TextPrimary,
)

private fun infernoScheme() = darkColorScheme(
    primary = NbColors.Inferno.Accent,
    onPrimary = NbColors.TextPrimary,
    secondary = NbColors.AcidYellow,
    onSecondary = NbColors.Base,
    background = NbColors.Inferno.Base,
    onBackground = NbColors.TextPrimary,
    surface = NbColors.Inferno.Surface,
    onSurface = NbColors.TextPrimary,
    surfaceVariant = NbColors.Inferno.SurfaceHigh,
    onSurfaceVariant = NbColors.TextSecondary,
    outline = NbColors.Inferno.Outline,
    error = NbColors.Wrong,
)

private fun auroraScheme() = darkColorScheme(
    primary = NbColors.Aurora.Accent,
    onPrimary = NbColors.Base,
    secondary = NbColors.Cyan,
    onSecondary = NbColors.Base,
    background = NbColors.Aurora.Base,
    onBackground = NbColors.TextPrimary,
    surface = NbColors.Aurora.Surface,
    onSurface = NbColors.TextPrimary,
    surfaceVariant = NbColors.Aurora.SurfaceHigh,
    onSurfaceVariant = NbColors.TextSecondary,
    outline = NbColors.Aurora.Outline,
    error = NbColors.Wrong,
)

@Composable
fun NeuralBurnTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (appTheme) {
        AppTheme.DEFAULT -> defaultScheme()
        AppTheme.INFERNO -> infernoScheme()
        AppTheme.AURORA -> auroraScheme()
    }

    val extended = when (appTheme) {
        AppTheme.DEFAULT -> LocalNbColors.current
        AppTheme.INFERNO -> LocalNbColors.current.copy(
            accent = NbColors.Inferno.Accent,
            accentDim = NbColors.Inferno.AccentDim,
            surfaceHigh = NbColors.Inferno.SurfaceHigh,
        )
        AppTheme.AURORA -> LocalNbColors.current.copy(
            accent = NbColors.Aurora.Accent,
            accentDim = NbColors.Aurora.AccentDim,
            surfaceHigh = NbColors.Aurora.SurfaceHigh,
        )
    }

    CompositionLocalProvider(LocalNbColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = nbTypography(),
            shapes = NbShapes,
            content = content,
        )
    }
}
