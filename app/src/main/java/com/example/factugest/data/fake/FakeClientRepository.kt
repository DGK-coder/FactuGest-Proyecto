package com.example.factugest.data.fake

import com.example.factugest.domain.model.Client
import com.example.factugest.domain.repository.ClientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeClientRepository : ClientRepository {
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
        // El modelo Client usa identificadores de tipo Long.
        return clients.value.find { it.id == id }
    }
}
