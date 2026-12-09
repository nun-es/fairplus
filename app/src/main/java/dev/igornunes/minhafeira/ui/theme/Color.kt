package dev.igornunes.minhafeira.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Paleta "Feira": fundo branco, neutros frios e um único azul de acento.
 * O app usa a versão clara; a escura fica definida para uso futuro; toda cor da interface vem daqui.
 */
class PfPalette(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val divider: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val danger: Color,
    val dangerContainer: Color,
    val scrim: Color,
    val isDark: Boolean
)

val PfLightPalette = PfPalette(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF2F4F7),
    divider = Color(0xFFE5E8EC),
    outline = Color(0xFFC9CFD8),
    textPrimary = Color(0xFF14181F),
    textSecondary = Color(0xFF5B6472),
    textTertiary = Color(0xFF858D9A),
    accent = Color(0xFF2563EB),
    accentContainer = Color(0xFFE8EFFE),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFC62F2F),
    dangerContainer = Color(0xFFFCEAEA),
    scrim = Color(0x66000000),
    isDark = false
)

val PfDarkPalette = PfPalette(
    background = Color(0xFF111418),
    surface = Color(0xFF1A1E24),
    surfaceHigh = Color(0xFF252A32),
    divider = Color(0xFF2B3038),
    outline = Color(0xFF424852),
    textPrimary = Color(0xFFEBEEF3),
    textSecondary = Color(0xFFA0A8B5),
    textTertiary = Color(0xFF7A828F),
    accent = Color(0xFF7BA4FF),
    accentContainer = Color(0xFF1E2C4D),
    onAccent = Color(0xFF0B1630),
    danger = Color(0xFFF08080),
    dangerContainer = Color(0xFF3B2022),
    scrim = Color(0x99000000),
    isDark = true
)

val LocalPfPalette = staticCompositionLocalOf { PfLightPalette }

/** Atalhos legíveis para a paleta ativa (usar sempre dentro de composables). */
object PfColors {
    val Background: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.surface
    val SurfaceHigh: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.surfaceHigh
    val Divider: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.divider
    val Outline: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.outline
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.textSecondary
    val TextTertiary: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.textTertiary
    val Accent: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.accent
    val AccentContainer: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.accentContainer
    val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.onAccent
    val Danger: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.danger
    val DangerContainer: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.dangerContainer
    val Scrim: Color @Composable @ReadOnlyComposable get() = LocalPfPalette.current.scrim
}
