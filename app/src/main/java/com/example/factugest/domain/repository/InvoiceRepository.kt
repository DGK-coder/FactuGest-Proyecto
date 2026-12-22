package com.example.factugest.domain.repository

import com.example.factugest.domain.model.Invoice
import com.example.factugest.domain.model.InvoiceInput
import com.example.factugest.domain.model.InvoiceLine
import kotlinx.coroutines.flow.Flow

interface InvoiceRepository {
    // Permite observar las facturas registradas y sus cambios.
    fun observeInvoices(): Flow<List<Invoice>>

    suspend fun getInvoiceById(id: Int): Invoice?

    // Devuelve una lista vacía si la factura no existe.
    suspend fun getInvoiceLines(invoiceId: Int): List<InvoiceLine>

    // Registra una factura directa junto con todas sus líneas.
    suspend fun createInvoice(input: InvoiceInput): Invoice
}
