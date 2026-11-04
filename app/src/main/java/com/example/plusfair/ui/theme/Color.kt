package com.example.plusfair.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Paleta "Feira": neutros quentes (papel / grafite) e um único verde de acento.
 * Existe em versão clara e escura; toda cor da interface vem daqui.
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
    background = Color(0xFFFAF9F6),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF0EEE8),
    divider = Color(0xFFE7E4DC),
    outline = Color(0xFFD3CFC4),
    textPrimary = Color(0xFF1C1C19),
    textSecondary = Color(0xFF66645C),
    textTertiary = Color(0xFF8A877D),
    accent = Color(0xFF2B7A4B),
    accentContainer = Color(0xFFE2EFE6),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFB3382C),
    dangerContainer = Color(0xFFFBE9E6),
    scrim = Color(0x66000000),
    isDark = false
)

val PfDarkPalette = PfPalette(
    background = Color(0xFF131411),
    surface = Color(0xFF1B1C19),
    surfaceHigh = Color(0xFF262723),
    divider = Color(0xFF2B2C28),
    outline = Color(0xFF3F403B),
    textPrimary = Color(0xFFECEAE3),
    textSecondary = Color(0xFFA4A197),
    textTertiary = Color(0xFF7F7D74),
    accent = Color(0xFF6FC48D),
    accentContainer = Color(0xFF1F3327),
    onAccent = Color(0xFF0C1F13),
    danger = Color(0xFFEE7B6E),
    dangerContainer = Color(0xFF3A1F1B),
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
