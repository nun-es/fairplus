package com.example.plusfair.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta "Nocturne": preto-azulado em camadas finas, texto frio e um único
 * acento mint→azul elétrico. Toda cor da interface deve vir daqui.
 */
object PfColors {
    // Superfícies (da mais funda para a mais alta)
    val Background = Color(0xFF080A0E)
    val Surface = Color(0xFF0F1218)
    val SurfaceRaised = Color(0xFF151922)
    val SurfaceHigh = Color(0xFF1C212C)

    // Linhas
    val Hairline = Color(0xFF212736)
    val HairlineStrong = Color(0xFF30384B)

    // Texto
    val TextPrimary = Color(0xFFEDF0F6)
    val TextSecondary = Color(0xFF9CA5B7)
    val TextTertiary = Color(0xFF7C8598)

    // Acento
    val Accent = Color(0xFF5CE8C8)
    val AccentBlue = Color(0xFF5B8CFF)
    val AccentContainer = Color(0xFF11302D)
    val OnAccent = Color(0xFF03130F)

    // Semânticas
    val Danger = Color(0xFFFF6B7D)
    val DangerContainer = Color(0xFF2F151B)
    val Warning = Color(0xFFFFB84D)

    val Scrim = Color(0xB3000000)
}

object PfGradients {
    val Accent: Brush = Brush.linearGradient(listOf(PfColors.Accent, PfColors.AccentBlue))
    val AccentSweep: Brush = Brush.sweepGradient(
        listOf(PfColors.AccentBlue, PfColors.Accent, PfColors.AccentBlue)
    )

    /** Brilho discreto no topo de cartões de destaque. */
    val HeroSurface: Brush = Brush.linearGradient(
        listOf(Color(0xFF14262A), PfColors.SurfaceRaised, PfColors.SurfaceRaised)
    )
}
