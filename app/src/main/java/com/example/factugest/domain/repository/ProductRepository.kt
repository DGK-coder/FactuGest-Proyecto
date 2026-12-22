package com.example.factugest.domain.repository

import com.example.factugest.domain.model.Product
import com.example.factugest.domain.model.ProductInput
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    // Permite observar la lista actual de productos y sus cambios.
    fun observeProducts(): Flow<List<Product>>

    // Devuelve null si no existe un producto con ese identificador.
    suspend fun getProductById(id: Int): Product?

    // Crea un producto y lo devuelve con el identificador asignado.
    suspend fun addProduct(input: ProductInput): Product

    // Sustituye los datos del producto o devuelve null si no existe.
    suspend fun updateProduct(id: Int, input: ProductInput): Product?
}
