package com.example.factugest.data.fake

import com.example.factugest.domain.model.DeliveryNote
import com.example.factugest.domain.model.DeliveryNoteInput
import com.example.factugest.domain.model.DeliveryNoteLine
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.domain.repository.ClientRepository
import com.example.factugest.domain.repository.DeliveryNoteRepository
import com.example.factugest.domain.repository.ProductRepository
import com.example.factugest.domain.repository.UserRepository
import com.example.factugest.domain.usecase.CalculateDocumentTotals
import com.example.factugest.domain.validation.validateDecimal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeDeliveryNoteRepository(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository,
    private val calculateDocumentTotals: CalculateDocumentTotals
) : DeliveryNoteRepository {
    // La cabecera y sus líneas forman un único registro en memoria.
    private data class StoredDeliveryNote(
        val note: DeliveryNote,
        val lines: List<DeliveryNoteLine>
    )

    private val writeMutex = Mutex()
    private val records = MutableStateFlow<List<StoredDeliveryNote>>(emptyList())

    override fun observeDeliveryNotes(): Flow<List<DeliveryNote>> =
        records.map { list -> list.map { it.note } }

    override suspend fun getDeliveryNoteById(id: Int): DeliveryNote? {
        return records.value.find { it.note.id == id }?.note
    }

    override suspend fun getDeliveryNoteLines(deliveryNoteId: Int): List<DeliveryNoteLine> {
        val record = records.value.find { it.note.id == deliveryNoteId }
        return record?.lines?.toList().orEmpty()
    }

    override suspend fun getDeliveryNoteTotals(deliveryNoteId: Int): DocumentTotals? {
        val record = records.value.find { it.note.id == deliveryNoteId } ?: return null
        // Usamos las líneas guardadas aunque el catálogo haya cambiado.
        return calculateDocumentTotals(record.lines.map {
            CalculateDocumentTotals.Line(it.quantity, it.unitPrice, it.vatRate)
        })
    }

    override suspend fun createDeliveryNote(input: DeliveryNoteInput): DeliveryNote =
        writeMutex.withLock {
            val lines = input.lines.toList()
            require(lines.isNotEmpty()) { "El albarán debe contener al menos una línea." }
            requireNotNull(clientRepository.getClientById(input.clientId)) {
                "No existe el cliente con identificador ${input.clientId}."
            }
            requireNotNull(userRepository.getUserById(input.userId)) {
                "No existe el usuario con identificador ${input.userId}."
            }

            val nextId = (records.value.lastOrNull()?.note?.id ?: 0) + 1
            val note = DeliveryNote(
                id = nextId,
                number = "ALB-" + nextId.toString().padStart(4, '0'),
                issueDate = input.issueDate,
                status = DeliveryNoteStatus.ISSUED,
                clientId = input.clientId,
                userId = input.userId
            )

            // Copiamos el precio y el IVA para conservarlos aunque cambie el producto.
            val savedLines = lines.mapIndexed { index, line ->
                val lineNumber = index + 1
                val product = requireNotNull(productRepository.getProductById(line.productId)) {
                    "En la línea $lineNumber no existe el producto con identificador ${line.productId}."
                }
                require(line.quantity.signum() > 0) {
                    "La cantidad de la línea $lineNumber debe ser mayor que cero."
                }
                validateDecimal("La cantidad de la línea $lineNumber", line.quantity, 10, 3)
                validateDecimal("El precio unitario de la línea $lineNumber", product.price, 10, 2)
                validateDecimal("El IVA de la línea $lineNumber", product.vatRate, 5, 2)

                DeliveryNoteLine(
                    deliveryNoteId = nextId,
                    lineNumber = lineNumber,
                    productId = product.id,
                    quantity = line.quantity,
                    unitPrice = product.price,
                    vatRate = product.vatRate
                )
            }

            // Solo publicamos el registro cuando todas las líneas son válidas.
            records.update { it + StoredDeliveryNote(note, savedLines) }
            note
        }
}
