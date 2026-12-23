package com.example.factugest.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale.forLanguageTag("es-ES")
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/uuuu", spanish)

internal fun LocalDate.formatIssueDate(): String = format(dateFormat)

// DecimalFormat es mutable. Cada llamada usa su propia instancia.
private fun BigDecimal.formatSpanish(pattern: String): String =
    DecimalFormat(pattern, DecimalFormatSymbols.getInstance(spanish)).apply {
        roundingMode = RoundingMode.HALF_UP
    }.format(this)

internal fun BigDecimal.formatEuros(): String = formatSpanish("#,##0.00") + "\u00A0€"

internal fun BigDecimal.formatStock(): String = formatSpanish("#,##0.###")

// El modelo ya expresa el IVA en puntos porcentuales.
internal fun BigDecimal.formatVat(): String = formatSpanish("0.##") + "\u00A0%"
