package com.example.factugest.domain.model

// Datos para dar de alta o modificar un usuario sin incluir credenciales.
data class UserInput(
    val name: String,
    val email: String,
    val role: UserRole = UserRole.USER
)
