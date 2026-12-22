package com.example.factugest.domain.model

import java.math.BigDecimal

data class Product (
    val id: Int,
    val code: String,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val unit: String,
    val vatRate: BigDecimal,
    val stock: BigDecimal = BigDecimal.ZERO
)