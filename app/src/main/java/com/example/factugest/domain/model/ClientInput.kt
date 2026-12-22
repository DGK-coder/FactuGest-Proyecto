package com.example.factugest.domain.model

// Datos para dar de alta o modificar un cliente sin cambiar su identificador.
data class ClientInput(
    val name: String,
    val taxId: String,
    val address: String,
    val postalCode: String? = null,
    val city: String? = null,
    val phone: String? = null,
    val email: String? = null
)
