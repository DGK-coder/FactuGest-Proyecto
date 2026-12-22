package com.example.factugest.data.fake

import com.example.factugest.domain.model.UserInput
import com.example.factugest.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeUserRepositoryTest {
    private val repository = FakeUserRepository()
    private val input = UserInput("Prueba", "equipo.turno+1@example.com")

    @Test
    fun initialUsersAndChangesAreLocalToEachRepository() = runBlocking {
        val initial = repository.observeUsers().first()
        assertEquals(4, initial.size)
        assertEquals(1, initial.count { it.role == UserRole.ADMIN })
        assertEquals(3, initial.count { it.role == UserRole.USER })
        assertTrue(initial.all { it.email.endsWith("@example.com") })
        val created = repository.addUser(input)
        assertEquals(5, created.id)
        assertEquals(UserRole.USER, created.role)
        assertEquals(initial + created, repository.observeUsers().first())
        assertEquals(initial, FakeUserRepository().observeUsers().first())
    }

    @Test
    fun editKeepsIdPositionAndOwnEmail() = runBlocking {
        val users = repository.observeUsers()
        val before = users.first()
        val original = before[1]
        val changes = UserInput("Ventas", original.email, UserRole.ADMIN)
        val updated = repository.updateUser(original.id, changes)
        assertEquals(original.copy(name = changes.name, role = changes.role), updated)
        assertEquals(updated, repository.getUserById(original.id))
        assertNull(repository.getUserById(999))
        assertNull(repository.updateUser(999, input))
        assertEquals(before.map { if (it.id == original.id) updated else it }, users.first())
        assertEquals(UserRole.USER, before[1].role)
    }

    @Test
    fun acceptsExactLengthLimitsAndTrimsEmail() = runBlocking {
        val email = "a".repeat(60) + "@" + "b".repeat(60) + "." + "c".repeat(24) + ".com"
        assertEquals(150, email.length)
        val created = repository.addUser(UserInput("A".repeat(100), " $email "))
        assertEquals(email, created.email)
        assertEquals(input.email, repository.updateUser(created.id, input)?.email)
    }

    @Test
    fun invalidWritesLeaveUsersUnchanged() = runBlocking {
        val initial = repository.observeUsers().first()
        val invalidEmails = listOf(
            "", "  ", "sin-arroba", "@example.com", "a@@example.com", "a@dominio",
            "a b@example.com", "a..b@example.com", "a@-example.com", "a@example..com",
            " ADMIN@EXAMPLE.COM ",
            "a".repeat(60) + "@" + "b".repeat(60) + "." + "c".repeat(25) + ".com"
        )
        val invalidInputs = invalidEmails.map { input.copy(email = it) } +
            listOf(input.copy(name = "  "), input.copy(name = "A".repeat(101)))
        for (invalid in invalidInputs) {
            val add = runCatching { repository.addUser(invalid) }
            val edit = runCatching { repository.updateUser(2, invalid) }
            assertTrue(invalid.toString(), add.exceptionOrNull() is IllegalArgumentException)
            assertTrue(invalid.toString(), edit.exceptionOrNull() is IllegalArgumentException)
        }
        assertEquals(initial, repository.observeUsers().first())
    }

    @Test
    fun concurrentWritesKeepEmailsAndIdsUnique() = runBlocking {
        val results = (0 until 40).map { index ->
            async(Dispatchers.Default) {
                val email = "test${index % 20}@example.com"
                val address = if (index < 20) email else email.uppercase()
                runCatching { repository.addUser(input.copy(email = address)) }
            }
        }.awaitAll()
        assertEquals(20, results.count { it.isSuccess })
        assertEquals(20, results.count { it.exceptionOrNull() is IllegalArgumentException })
        val users = repository.observeUsers().first()
        assertEquals(24, users.size)
        assertEquals(24, users.distinctBy { it.id }.size)
        assertEquals(24, users.distinctBy { it.email.lowercase() }.size)
    }
}
