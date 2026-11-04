package com.example.plusfair.ui.theme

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
 *  headlineMedium 24  título da tela
 *  titleLarge     18  títulos de seção / diálogos
 *  titleMedium    16  destaques
 *  titleSmall     14  subtítulos
 *  bodyLarge      15  nome de produto
 *  bodyMedium     14  texto comum
 *  bodySmall      13  informação secundária
 *  labelLarge     14  botões
 *  labelMedium    12  metadados
 */
val Typography = Typography(
    headlineMedium = style(FontWeight.SemiBold, 24, 30, (-0.02).em),
    headlineSmall = style(FontWeight.SemiBold, 22, 28, (-0.015).em),
    titleLarge = style(FontWeight.SemiBold, 18, 24, (-0.01).em),
    titleMedium = style(FontWeight.SemiBold, 16, 22),
    titleSmall = style(FontWeight.SemiBold, 14, 20),
    bodyLarge = style(FontWeight.Medium, 15, 21),
    bodyMedium = style(FontWeight.Normal, 14, 20),
    bodySmall = style(FontWeight.Normal, 13, 18),
    labelLarge = style(FontWeight.SemiBold, 14, 20, 0.01.em),
    labelMedium = style(FontWeight.Medium, 12, 16, 0.02.em),
    labelSmall = style(FontWeight.Medium, 12, 16, 0.02.em)
)

/** Estilo tabular para quantidades, datas e números — dá o tom "instrumento". */
val PfNumeric = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp
)
