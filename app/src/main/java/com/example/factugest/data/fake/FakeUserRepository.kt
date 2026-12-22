package com.example.factugest.data.fake

import com.example.factugest.domain.model.User
import com.example.factugest.domain.model.UserInput
import com.example.factugest.domain.model.UserRole
import com.example.factugest.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeUserRepository : UserRepository {
    // Solo una escritura puede validar y guardar datos a la vez.
    private val writeMutex = Mutex()

    // Cada parte del dominio admite guiones únicamente en su interior.
    private val emailPattern = Regex(
        """[A-Za-z0-9_%+-]+(?:\.[A-Za-z0-9_%+-]+)*@""" +
            """(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+[A-Za-z]{2,63}"""
    )

    // Estos usuarios solo existen en memoria y no permiten iniciar sesión.
    private val users = MutableStateFlow(
        listOf(
            User(
                id = 1,
                name = "Administración de prueba",
                email = "admin@example.com",
                role = UserRole.ADMIN
            ),
            User(
                id = 2,
                name = "Ventas de prueba",
                email = "ventas@example.com",
                role = UserRole.USER
            ),
            User(
                id = 3,
                name = "Almacén de prueba",
                email = "almacen@example.com",
                role = UserRole.USER
            ),
            User(
                id = 4,
                name = "Compras de prueba",
                email = "compras@example.com",
                role = UserRole.USER
            )
        )
    )

    override fun observeUsers(): Flow<List<User>> = users.asStateFlow()

    override suspend fun getUserById(id: Int): User? {
        return users.value.find { it.id == id }
    }

    override suspend fun addUser(input: UserInput): User = writeMutex.withLock {
        validate(input)
        val nextId = (users.value.maxOfOrNull { it.id } ?: 0) + 1
        val user = User(
            id = nextId,
            name = input.name,
            email = input.email.trim(),
            role = input.role
        )

        users.update { it + user }
        user
    }

    override suspend fun updateUser(id: Int, input: UserInput): User? = writeMutex.withLock {
        val current = getUserById(id) ?: return@withLock null
        validate(input, id)

        // La copia conserva el identificador y la posición en la lista.
        val updated = current.copy(
            name = input.name,
            email = input.email.trim(),
            role = input.role
        )
        users.update { list ->
            list.map { if (it.id == id) updated else it }
        }
        updated
    }

    private fun validate(input: UserInput, editingId: Int? = null) {
        require(input.name.isNotBlank()) { "El nombre del usuario es obligatorio." }
        require(input.name.codePointCount(0, input.name.length) <= 100) {
            "El nombre del usuario no puede superar los 100 caracteres."
        }

        val email = input.email.trim()
        require(email.isNotEmpty()) { "El correo electrónico es obligatorio." }
        require(email.length <= 150) { "El correo electrónico no puede superar los 150 caracteres." }
        require(emailPattern.matches(email)) { "El formato del correo electrónico no es válido." }

        // Al editar, el usuario puede conservar su propio correo.
        val duplicate = users.value.any {
            it.id != editingId && it.email.equals(email, ignoreCase = true)
        }
        require(!duplicate) { "Ya existe otro usuario con ese correo electrónico." }
    }
}
