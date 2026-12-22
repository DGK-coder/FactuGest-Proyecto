package com.example.factugest.data.fake

import com.example.factugest.domain.model.ClientInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FakeClientRepositoryTest {
    private val repository = FakeClientRepository()
    private val input = ClientInput("Tienda de prueba", "TEST-006", "Calle de prueba, 1")

    @Test
    fun altaYEdicionConservanElIdYLasListasAnteriores() = runBlocking {
        val clients = repository.observeClients()
        val initial = clients.first()
        val created = repository.addClient(input.copy(phone = "000 000 006"))
        val afterAdd = clients.first()
        assertEquals(6, created.id)
        assertEquals(initial + created, afterAdd)

        val updated = repository.updateClient(created.id, input.copy(name = "Nuevo nombre"))
        assertEquals(created.copy(name = "Nuevo nombre", phone = null), updated)
        assertEquals(updated, repository.getClientById(created.id))
        assertEquals(initial + updated, clients.first())
        assertEquals(created, afterAdd.last())
        assertEquals(5, initial.size)
        assertNull(repository.updateClient(999, input))
        assertEquals(initial + updated, clients.first())
    }

    @Test
    fun entradasInvalidasNoCambianLaLista() = runBlocking {
        val initial = repository.observeClients().first()
        val invalidInputs = listOf(
            input.copy(name = "  "),
            input.copy(taxId = ""),
            input.copy(address = " "),
            input.copy(taxId = " test-001 ")
        )
        for (invalid in invalidInputs) {
            assertTrue(runCatching { repository.addClient(invalid) }.exceptionOrNull() is IllegalArgumentException)
            assertTrue(runCatching { repository.updateClient(2, invalid) }.exceptionOrNull() is IllegalArgumentException)
        }
        assertEquals(initial, repository.observeClients().first())
    }

    @Test
    fun altasSimultaneasNoRepitenIdentificadoresNiNif() = runBlocking {
        // Dos solicitudes por cada NIF. Solo una de ellas debe tener éxito.
        val results = (0 until 40).map { index ->
            async(Dispatchers.Default) {
                runCatching { repository.addClient(input.copy(taxId = "PRUEBA-${index % 20}")) }
            }
        }.awaitAll()
        assertEquals(20, results.count { it.isSuccess })
        assertEquals(20, results.count { it.exceptionOrNull() is IllegalArgumentException })
        val clients = repository.observeClients().first()
        assertEquals(25, clients.size)
        assertEquals(25, clients.distinctBy { it.id }.size)
        assertEquals(25, clients.distinctBy { it.taxId }.size)
    }
}
