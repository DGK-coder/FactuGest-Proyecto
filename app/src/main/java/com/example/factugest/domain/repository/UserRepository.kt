package com.example.factugest.domain.repository

import com.example.factugest.domain.model.User
import com.example.factugest.domain.model.UserInput
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    // Permite observar la lista actual de usuarios y sus cambios.
    fun observeUsers(): Flow<List<User>>

    // Devuelve null si no existe un usuario con ese identificador.
    suspend fun getUserById(id: Int): User?

    // Crea un usuario y lo devuelve con el identificador asignado.
    suspend fun addUser(input: UserInput): User

    // Sustituye los datos del usuario o devuelve null si no existe.
    suspend fun updateUser(id: Int, input: UserInput): User?
}
