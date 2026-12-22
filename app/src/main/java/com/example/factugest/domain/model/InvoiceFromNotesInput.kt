package com.example.factugest.domain.model

import java.time.LocalDate

// Los albaranes seleccionados aportan las líneas y sus condiciones originales.
data class InvoiceFromNotesInput(
    val clientId: Int,
    val userId: Int,
    val issueDate: LocalDate,
    val deliveryNoteIds: List<Int>
)
