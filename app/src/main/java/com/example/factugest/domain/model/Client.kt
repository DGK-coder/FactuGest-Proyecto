package com.example.factugest.domain.model

data class Client (
    val id: Long,
    val name: String,
    val taxId: String,
    val address: String,
    val postalCode: String?,
    val city: String?,
    val phone: String?,
    val email: String?
)