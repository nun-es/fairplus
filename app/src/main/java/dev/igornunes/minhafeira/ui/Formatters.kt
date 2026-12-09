package dev.igornunes.minhafeira.ui

import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PtBr: Locale = Locale.forLanguageTag("pt-BR")

/** "2,5" / "3" — para exibição. */
internal fun formatQuantity(value: Double): String =
    NumberFormat.getNumberInstance(PtBr).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 3
        isGroupingUsed = false
    }.format(value)

/** Texto editável de quantidade, com vírgula decimal. */
internal fun editableQuantity(quantity: Double): String =
    BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString().replace('.', ',')

/** "04 nov 2026 · 14:30" */
internal fun formatTripDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy · HH:mm", PtBr).format(Date(timestamp)).replace(".", "")

/** "Quarta, 4 nov" — identifica a feira em andamento. */
internal fun formatToday(now: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("EEEE, d MMM", PtBr).format(Date(now))
        .replace(".", "")
        .replaceFirstChar { it.titlecase(PtBr) }
