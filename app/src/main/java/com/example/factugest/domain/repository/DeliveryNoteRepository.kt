package com.example.factugest.domain.repository

import com.example.factugest.domain.model.DeliveryNote
import com.example.factugest.domain.model.DeliveryNoteInput
import com.example.factugest.domain.model.DeliveryNoteLine
import com.example.factugest.domain.model.DocumentTotals
import kotlinx.coroutines.flow.Flow

interface DeliveryNoteRepository {
    // Permite observar los albaranes registrados y sus cambios.
    fun observeDeliveryNotes(): Flow<List<DeliveryNote>>

    suspend fun getDeliveryNoteById(id: Int): DeliveryNote?

    // Devuelve una lista vacía si el albarán no existe.
    suspend fun getDeliveryNoteLines(deliveryNoteId: Int): List<DeliveryNoteLine>

    // Calcula los importes originales o devuelve null si el albarán no existe.
    suspend fun getDeliveryNoteTotals(deliveryNoteId: Int): DocumentTotals?

    // Registra el albarán junto con todas sus líneas.
    suspend fun createDeliveryNote(input: DeliveryNoteInput): DeliveryNote
}
