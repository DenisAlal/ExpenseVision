package com.denalal.expensevision.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.denalal.expensevision.core.model.ThemeMode
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.lerp

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,

    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,

    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,

    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,

    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,

    surfaceTint = LightSurfaceTint,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,

    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = LightScrim,

    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,

    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,

    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,

    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,

    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,

    surfaceTint = DarkSurfaceTint,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,

    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = DarkScrim,

    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

@Composable
fun ExpenseVisionTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val target = if (dark) DarkColors else LightColors
    val colorScheme = animatedColorScheme(target, durationMillis = 100)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

@Composable
fun animatedColorScheme(
    target: ColorScheme,
    durationMillis: Int = 350,
): ColorScheme {
    var previous by remember { mutableStateOf(target) }
    val progress = remember(target) {
        Animatable(if (previous === target) 1f else 0f)
    }
    LaunchedEffect(target) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
        )
        previous = target
    }

    val t = progress.value
    val from = previous

    return target.copy(
        primary = lerp(from.primary, target.primary, t),
        onPrimary = lerp(from.onPrimary, target.onPrimary, t),
        primaryContainer = lerp(from.primaryContainer, target.primaryContainer, t),
        onPrimaryContainer = lerp(from.onPrimaryContainer, target.onPrimaryContainer, t),

        secondary = lerp(from.secondary, target.secondary, t),
        onSecondary = lerp(from.onSecondary, target.onSecondary, t),
        secondaryContainer = lerp(from.secondaryContainer, target.secondaryContainer, t),
        onSecondaryContainer = lerp(from.onSecondaryContainer, target.onSecondaryContainer, t),

        tertiary = lerp(from.tertiary, target.tertiary, t),
        onTertiary = lerp(from.onTertiary, target.onTertiary, t),
        tertiaryContainer = lerp(from.tertiaryContainer, target.tertiaryContainer, t),
        onTertiaryContainer = lerp(from.onTertiaryContainer, target.onTertiaryContainer, t),

        error = lerp(from.error, target.error, t),
        onError = lerp(from.onError, target.onError, t),
        errorContainer = lerp(from.errorContainer, target.errorContainer, t),
        onErrorContainer = lerp(from.onErrorContainer, target.onErrorContainer, t),

        background = lerp(from.background, target.background, t),
        onBackground = lerp(from.onBackground, target.onBackground, t),
        surface = lerp(from.surface, target.surface, t),
        onSurface = lerp(from.onSurface, target.onSurface, t),
        surfaceVariant = lerp(from.surfaceVariant, target.surfaceVariant, t),
        onSurfaceVariant = lerp(from.onSurfaceVariant, target.onSurfaceVariant, t),

        outline = lerp(from.outline, target.outline, t),
        outlineVariant = lerp(from.outlineVariant, target.outlineVariant, t),
        inverseSurface = lerp(from.inverseSurface, target.inverseSurface, t),
        inverseOnSurface = lerp(from.inverseOnSurface, target.inverseOnSurface, t),
        inversePrimary = lerp(from.inversePrimary, target.inversePrimary, t),
        surfaceTint = lerp(from.surfaceTint, target.surfaceTint, t),

        surfaceDim = lerp(from.surfaceDim, target.surfaceDim, t),
        surfaceBright = lerp(from.surfaceBright, target.surfaceBright, t),
        surfaceContainerLowest = lerp(
            from.surfaceContainerLowest,
            target.surfaceContainerLowest,
            t
        ),
        surfaceContainerLow = lerp(from.surfaceContainerLow, target.surfaceContainerLow, t),
        surfaceContainer = lerp(from.surfaceContainer, target.surfaceContainer, t),
        surfaceContainerHigh = lerp(from.surfaceContainerHigh, target.surfaceContainerHigh, t),
        surfaceContainerHighest = lerp(
            from.surfaceContainerHighest,
            target.surfaceContainerHighest,
            t
        ),
    )
}