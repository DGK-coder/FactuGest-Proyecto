package com.example.factugest.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: UserRole
)
