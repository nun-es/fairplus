package dev.igornunes.minhafeira.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private fun style(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: TextUnit = 0.sp,
    family: FontFamily = FontFamily.SansSerif
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking
)

/**
 * Escala compacta (mínimo de 12sp). Usa sp, então respeita o tamanho de fonte
 * escolhido pelo usuário no Android.
 *
 *  headlineMedium 22  título da tela
 *  titleLarge     18  títulos de seção / diálogos
 *  titleMedium    16  destaques
 *  titleSmall     14  subtítulos
 *  bodyLarge      16  nome de produto
 *  bodyMedium     14  texto comum
 *  bodySmall      13  informação secundária
 *  labelLarge     14  botões
 *  labelMedium    12  metadados
 */
val Typography = Typography(
    headlineMedium = style(FontWeight.SemiBold, 22, 28, (-0.01).em),
    headlineSmall = style(FontWeight.SemiBold, 22, 28, (-0.015).em),
    titleLarge = style(FontWeight.SemiBold, 18, 24),
    titleMedium = style(FontWeight.SemiBold, 16, 22),
    titleSmall = style(FontWeight.SemiBold, 14, 20),
    bodyLarge = style(FontWeight.Normal, 16, 22),
    bodyMedium = style(FontWeight.Normal, 14, 20),
    bodySmall = style(FontWeight.Normal, 13, 18),
    labelLarge = style(FontWeight.Medium, 14, 20),
    labelMedium = style(FontWeight.Medium, 12, 16),
    labelSmall = style(FontWeight.Medium, 12, 16)
)

/** Números e quantidades: mesma família, com algarismos tabulares. */
val PfNumeric = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontFeatureSettings = "tnum"
)
