package com.example.factugest.domain.repository

import com.example.factugest.domain.model.DeliveryNote
import com.example.factugest.domain.model.Invoice
import com.example.factugest.domain.model.InvoiceFromNotesInput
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

    suspend fun createInvoiceFromDeliveryNotes(input: InvoiceFromNotesInput): Invoice

    // Las facturas directas no tienen albaranes asociados.
    suspend fun getInvoiceDeliveryNotes(invoiceId: Int): List<DeliveryNote>

    suspend fun isDeliveryNoteInvoiced(deliveryNoteId: Int): Boolean

    // Albaranes emitidos del cliente que siguen pendientes de facturar.
    fun observeAvailableDeliveryNotes(clientId: Int): Flow<List<DeliveryNote>>
}
