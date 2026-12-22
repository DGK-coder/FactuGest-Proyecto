package com.example.factugest.domain.model

import java.math.BigDecimal

// Datos para dar de alta o modificar un producto sin cambiar su identificador.
data class ProductInput(
    val code: String,
    val name: String,
    val description: String? = null,
    val price: BigDecimal,
    val unit: String,
    val vatRate: BigDecimal,
    val stock: BigDecimal = BigDecimal.ZERO
)
