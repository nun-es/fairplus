package com.example.plusfair.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PfColorScheme = darkColorScheme(
    primary = PfColors.Accent,
    onPrimary = PfColors.OnAccent,
    primaryContainer = PfColors.AccentContainer,
    onPrimaryContainer = PfColors.Accent,
    secondary = PfColors.AccentBlue,
    onSecondary = PfColors.OnAccent,
    secondaryContainer = PfColors.SurfaceHigh,
    onSecondaryContainer = PfColors.TextPrimary,
    tertiary = PfColors.Warning,
    background = PfColors.Background,
    onBackground = PfColors.TextPrimary,
    surface = PfColors.Surface,
    onSurface = PfColors.TextPrimary,
    surfaceVariant = PfColors.SurfaceHigh,
    onSurfaceVariant = PfColors.TextSecondary,
    surfaceContainerLowest = PfColors.Background,
    surfaceContainerLow = PfColors.Surface,
    surfaceContainer = PfColors.SurfaceRaised,
    surfaceContainerHigh = PfColors.SurfaceHigh,
    surfaceContainerHighest = PfColors.SurfaceHigh,
    error = PfColors.Danger,
    onError = PfColors.OnAccent,
    errorContainer = PfColors.DangerContainer,
    onErrorContainer = PfColors.Danger,
    outline = PfColors.HairlineStrong,
    outlineVariant = PfColors.Hairline,
    scrim = PfColors.Scrim
)

/** Escala de raios de borda. */
object PfRadius {
    val Small = 10.dp
    val Medium = 14.dp
    val Large = 20.dp
    val Sheet = 24.dp
}

/** Escala de espaçamento (grade de 4dp). */
object PfSpace {
    val XXS: Dp = 2.dp
    val XS: Dp = 4.dp
    val S: Dp = 8.dp
    val M: Dp = 12.dp
    val L: Dp = 16.dp
    val XL: Dp = 24.dp
    val XXL: Dp = 32.dp

    /** Margem lateral padrão das telas. */
    val Screen: Dp = 16.dp
}

private val PfShapes = Shapes(
    extraSmall = RoundedCornerShape(PfRadius.Small),
    small = RoundedCornerShape(PfRadius.Small),
    medium = RoundedCornerShape(PfRadius.Medium),
    large = RoundedCornerShape(PfRadius.Large),
    extraLarge = RoundedCornerShape(PfRadius.Sheet)
)

/** true quando o usuário desligou as animações do sistema. */
val LocalReduceMotion = compositionLocalOf { false }

/** Duração padrão das microinterações, em ms. */
object PfMotion {
    const val Fast = 140
    const val Base = 220
}

/** Animação curta; vira troca instantânea quando animações estão desativadas. */
@Composable
@ReadOnlyComposable
fun <T> pfSpec(durationMs: Int = PfMotion.Base): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else tween(durationMs, easing = FastOutSlowInEasing)

@Composable
fun PlusFairTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = PfColorScheme,
            typography = Typography,
            shapes = PfShapes,
            content = content
        )
    }
}
