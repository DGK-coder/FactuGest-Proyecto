package com.example.factugest.domain.repository

import com.example.factugest.domain.model.Client
import com.example.factugest.domain.model.ClientInput
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    // Permite observar la lista actual de clientes y sus cambios.
    fun observeClients(): Flow<List<Client>>

    // Devuelve null si no existe un cliente con ese identificador.
    suspend fun getClientById(id: Int): Client?

    // Crea un cliente y lo devuelve con el identificador asignado.
    suspend fun addClient(input: ClientInput): Client

    // Sustituye los datos del cliente o devuelve null si no existe.
    suspend fun updateClient(id: Int, input: ClientInput): Client?
}
