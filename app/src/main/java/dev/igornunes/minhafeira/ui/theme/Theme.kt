package dev.igornunes.minhafeira.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun colorSchemeFor(p: PfPalette) = (if (p.isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = p.accent,
    onPrimary = p.onAccent,
    primaryContainer = p.accentContainer,
    onPrimaryContainer = p.accent,
    secondary = p.accent,
    onSecondary = p.onAccent,
    secondaryContainer = p.surfaceHigh,
    onSecondaryContainer = p.textPrimary,
    background = p.background,
    onBackground = p.textPrimary,
    surface = p.surface,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceHigh,
    onSurfaceVariant = p.textSecondary,
    surfaceContainerLowest = p.background,
    surfaceContainerLow = p.surface,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surfaceHigh,
    surfaceContainerHighest = p.surfaceHigh,
    error = p.danger,
    onError = p.onAccent,
    errorContainer = p.dangerContainer,
    onErrorContainer = p.danger,
    outline = p.outline,
    outlineVariant = p.divider,
    scrim = p.scrim
)

/** Escala de raios de borda. */
object PfRadius {
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val Sheet = 20.dp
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
fun MinhaFeiraTheme(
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

    // Tema claro (branco) como padrão. Para voltar a seguir o sistema:
    // val palette = if (isSystemInDarkTheme()) PfDarkPalette else PfLightPalette
    val palette = PfLightPalette

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalPfPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorSchemeFor(palette),
            typography = Typography,
            shapes = PfShapes,
            content = content
        )
    }
}
