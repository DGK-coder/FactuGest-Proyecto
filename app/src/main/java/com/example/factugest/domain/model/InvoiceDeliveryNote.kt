package com.example.factugest.domain.model

// La restricción UNIQUE de FacturaAlbaran limita cada albarán a una sola factura.
data class InvoiceDeliveryNote(
    val invoiceId: Int,
    val deliveryNoteId: Int
)
