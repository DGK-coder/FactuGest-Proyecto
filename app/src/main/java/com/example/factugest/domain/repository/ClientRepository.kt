package com.example.factugest.domain.repository

import com.example.factugest.domain.model.Client
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    // Permite observar la lista actual de clientes y sus cambios.
    fun observeClients(): Flow<List<Client>>

    // Devuelve null si no existe un cliente con ese identificador.
    suspend fun getClientById(id: Int): Client?
}
