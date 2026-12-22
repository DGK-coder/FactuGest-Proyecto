package com.example.factugest.data.fake

import com.example.factugest.domain.model.Client
import com.example.factugest.domain.model.ClientInput
import com.example.factugest.domain.repository.ClientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeClientRepository : ClientRepository {
    // Solo una escritura puede validar y guardar datos a la vez.
    private val writeMutex = Mutex()

    // Los datos ficticios se mantienen únicamente en memoria.
    private val clients = MutableStateFlow(
        listOf(
            Client(
                id = 1,
                name = "Frutería Nube de Pera",
                taxId = "TEST-001",
                address = "Calle del Pomelo Azul, 4",
                postalCode = "00001",
                city = "Villafruta",
                phone = "000 000 001",
                email = "pedidos@nubedepera.example"
            ),
            Client(
                id = 2,
                name = "Restaurante El Mantel Lunar",
                taxId = "TEST-002",
                address = "Plaza de las Tres Lunas, 8",
                postalCode = "00002",
                city = "Puerto Cometa",
                phone = "000 000 002",
                email = null
            ),
            Client(
                id = 3,
                name = "Imprenta Papel de Bruma",
                taxId = "TEST-003",
                address = "Avenida de la Tinta Verde, 12",
                postalCode = null,
                city = "Valle Tintero",
                phone = null,
                email = "info@papeldebruma.example"
            ),
            Client(
                id = 4,
                name = "Frutería Kiwi de Cristal",
                taxId = "TEST-004",
                address = "Mercado de las Nubes, puesto 7",
                postalCode = null,
                city = null,
                phone = null,
                email = null
            ),
            Client(
                id = 5,
                name = "Restaurante Cuchara de Sol",
                taxId = "TEST-005",
                address = "Paseo de los Dos Soles, 3",
                postalCode = "00002",
                city = "Puerto Cometa",
                phone = "000 000 005",
                email = "compras@cucharadesol.example"
            )
        )
    )

    // Desde fuera del repositorio solo se puede observar el estado.
    override fun observeClients(): Flow<List<Client>> = clients.asStateFlow()

    override suspend fun getClientById(id: Int): Client? {
        return clients.value.find { it.id == id }
    }

    override suspend fun addClient(input: ClientInput): Client = writeMutex.withLock {
        validate(input)
        val nextId = (clients.value.maxOfOrNull { it.id } ?: 0) + 1
        val client = Client(
            id = nextId,
            name = input.name,
            taxId = input.taxId.trim(),
            address = input.address,
            postalCode = input.postalCode,
            city = input.city,
            phone = input.phone,
            email = input.email
        )

        // Publicamos una lista nueva sin modificar la anterior.
        clients.update { it + client }
        client
    }

    override suspend fun updateClient(id: Int, input: ClientInput): Client? = writeMutex.withLock {
        val current = getClientById(id) ?: return@withLock null
        validate(input, id)

        // La copia conserva el identificador del cliente original.
        val updated = current.copy(
            name = input.name,
            taxId = input.taxId.trim(),
            address = input.address,
            postalCode = input.postalCode,
            city = input.city,
            phone = input.phone,
            email = input.email
        )
        clients.update { list ->
            list.map { if (it.id == id) updated else it }
        }
        updated
    }

    private fun validate(input: ClientInput, editingId: Int? = null) {
        require(input.name.isNotBlank()) { "El nombre del cliente es obligatorio." }
        require(input.taxId.isNotBlank()) { "El NIF/CIF es obligatorio." }
        require(input.address.isNotBlank()) { "La dirección es obligatoria." }

        // Al editar, el cliente puede conservar su propio NIF/CIF.
        val taxId = input.taxId.trim()
        val duplicate = clients.value.any {
            it.id != editingId && it.taxId.equals(taxId, ignoreCase = true)
        }
        require(!duplicate) { "Ya existe otro cliente con ese NIF/CIF." }
    }
}
