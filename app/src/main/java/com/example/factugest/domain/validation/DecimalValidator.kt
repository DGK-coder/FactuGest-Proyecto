package com.example.factugest.domain.validation

import java.math.BigDecimal

// Comprueba los límites de DECIMAL sin redondear el valor recibido.
internal fun validateDecimal(
    field: String,
    value: BigDecimal,
    precision: Int,
    scale: Int,
    negativeMessage: String = "$field no puede ser negativo."
) {
    require(value.signum() >= 0) { negativeMessage }
    require(value.scale() <= scale) { "$field admite como máximo $scale decimales." }

    val integerDigits = precision - scale
    require(value < BigDecimal.TEN.pow(integerDigits)) {
        "$field admite como máximo $integerDigits cifras enteras."
    }
}
