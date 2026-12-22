package com.example.factugest.data.fake

import com.example.factugest.domain.model.DeliveryNote
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.Invoice
import com.example.factugest.domain.model.InvoiceDeliveryNote
import com.example.factugest.domain.model.InvoiceFromNotesInput
import com.example.factugest.domain.model.InvoiceInput
import com.example.factugest.domain.model.InvoiceLine
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.domain.repository.ClientRepository
import com.example.factugest.domain.repository.DeliveryNoteRepository
import com.example.factugest.domain.repository.InvoiceRepository
import com.example.factugest.domain.repository.ProductRepository
import com.example.factugest.domain.repository.UserRepository
import com.example.factugest.domain.usecase.CalculateDocumentTotals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal
import java.time.LocalDate

class FakeInvoiceRepository(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository,
    private val calculateDocumentTotals: CalculateDocumentTotals,
    private val deliveryNoteRepository: DeliveryNoteRepository
) : InvoiceRepository {
    // La cabecera, las líneas y las relaciones se publican juntas.
    private data class StoredInvoice(
        val invoice: Invoice,
        val lines: List<InvoiceLine>,
        val links: List<InvoiceDeliveryNote>
    )

    private data class PricedLine(
        val productId: Int,
        val quantity: BigDecimal,
        val unitPrice: BigDecimal,
        val vatRate: BigDecimal
    )

    private val writeMutex = Mutex()
    private val records = MutableStateFlow<List<StoredInvoice>>(emptyList())

    override fun observeInvoices(): Flow<List<Invoice>> =
        records.map { list -> list.map { it.invoice } }

    override suspend fun getInvoiceById(id: Int): Invoice? {
        return records.value.find { it.invoice.id == id }?.invoice
    }

    override suspend fun getInvoiceLines(invoiceId: Int): List<InvoiceLine> {
        val record = records.value.find { it.invoice.id == invoiceId }
        return record?.lines?.toList().orEmpty()
    }

    override suspend fun getInvoiceDeliveryNotes(invoiceId: Int): List<DeliveryNote> {
        val record = records.value.find { it.invoice.id == invoiceId } ?: return emptyList()
        return record.links.mapNotNull { deliveryNoteRepository.getDeliveryNoteById(it.deliveryNoteId) }
    }

    override suspend fun isDeliveryNoteInvoiced(deliveryNoteId: Int): Boolean =
        records.value.any { record -> record.links.any { it.deliveryNoteId == deliveryNoteId } }

    private fun invoicedIds(invoices: List<StoredInvoice>): Set<Int> =
        invoices.flatMap { it.links }.mapTo(mutableSetOf()) { it.deliveryNoteId }

    override fun observeAvailableDeliveryNotes(clientId: Int): Flow<List<DeliveryNote>> =
        combine(deliveryNoteRepository.observeDeliveryNotes(), records) { notes, invoices ->
            val invoiced = invoicedIds(invoices)
            notes.filter {
                it.clientId == clientId && it.status == DeliveryNoteStatus.ISSUED && it.id !in invoiced
            }
        }

    override suspend fun createInvoice(input: InvoiceInput): Invoice =
        writeMutex.withLock {
            val lines = input.lines.toList()
            require(lines.isNotEmpty()) { "La factura debe contener al menos una línea." }
            validateParticipants(input.clientId, input.userId)
            val pricedLines = lines.mapIndexed { index, line ->
                val product = requireNotNull(productRepository.getProductById(line.productId)) {
                    "En la línea ${index + 1} no existe el producto con identificador ${line.productId}."
                }
                PricedLine(product.id, line.quantity, product.price, product.vatRate)
            }
            saveInvoice(input.clientId, input.userId, input.issueDate, pricedLines)
        }

    override suspend fun createInvoiceFromDeliveryNotes(input: InvoiceFromNotesInput): Invoice =
        writeMutex.withLock {
            val ids = input.deliveryNoteIds.toList()
            require(ids.isNotEmpty()) { "Selecciona al menos un albarán para facturar." }
            require(ids.distinct().size == ids.size) { "La selección contiene albaranes repetidos." }
            validateParticipants(input.clientId, input.userId)

            // Volvemos a comprobar la disponibilidad dentro del mismo bloqueo que el guardado.
            val invoiced = invoicedIds(records.value)
            val pricedLines = ids.flatMap { id ->
                val note = requireNotNull(deliveryNoteRepository.getDeliveryNoteById(id)) {
                    "No existe el albarán con identificador $id."
                }
                require(note.clientId == input.clientId) {
                    "El albarán ${note.number} pertenece a otro cliente."
                }
                require(note.status == DeliveryNoteStatus.ISSUED) {
                    "El albarán ${note.number} no está emitido o está anulado."
                }
                require(id !in invoiced) { "El albarán ${note.number} ya está facturado." }
                require(!input.issueDate.isBefore(note.issueDate)) {
                    "La fecha de factura no puede ser anterior a la del albarán ${note.number}."
                }

                val lines = deliveryNoteRepository.getDeliveryNoteLines(id)
                require(lines.isNotEmpty()) { "El albarán ${note.number} no contiene líneas." }
                // Conservamos cada línea por separado con sus importes originales.
                lines.map { PricedLine(it.productId, it.quantity, it.unitPrice, it.vatRate) }
            }
            saveInvoice(input.clientId, input.userId, input.issueDate, pricedLines, ids)
        }

    private suspend fun validateParticipants(clientId: Int, userId: Int) {
        requireNotNull(clientRepository.getClientById(clientId)) {
            "No existe el cliente con identificador $clientId."
        }
        requireNotNull(userRepository.getUserById(userId)) {
            "No existe el usuario con identificador $userId."
        }
    }

    // Ambas vías comparten la numeración, las validaciones económicas y el cálculo.
    private fun saveInvoice(
        clientId: Int,
        userId: Int,
        issueDate: LocalDate,
        lines: List<PricedLine>,
        deliveryNoteIds: List<Int> = emptyList()
    ): Invoice {
        val nextId = (records.value.lastOrNull()?.invoice?.id ?: 0) + 1
        val savedLines = lines.mapIndexed { index, line ->
            val lineNumber = index + 1
            require(line.quantity.signum() > 0) {
                "La cantidad de la línea $lineNumber debe ser mayor que cero."
            }
            validateDecimal("La cantidad de la línea $lineNumber", line.quantity, 10, 3)
            validateDecimal("El precio unitario de la línea $lineNumber", line.unitPrice, 10, 2)
            validateDecimal("El IVA de la línea $lineNumber", line.vatRate, 5, 2)

            InvoiceLine(
                invoiceId = nextId,
                lineNumber = lineNumber,
                productId = line.productId,
                quantity = line.quantity,
                unitPrice = line.unitPrice,
                vatRate = line.vatRate
            )
        }

        val totals = calculateDocumentTotals(savedLines.map {
            CalculateDocumentTotals.Line(it.quantity, it.unitPrice, it.vatRate)
        })
        validateDecimal("La base imponible", totals.taxableBase, 12, 2)
        validateDecimal("El IVA total", totals.totalVat, 12, 2)
        validateDecimal("El total de la factura", totals.total, 12, 2)

        val invoice = Invoice(
            id = nextId,
            number = "FAC-" + nextId.toString().padStart(4, '0'),
            issueDate = issueDate,
            taxableBase = totals.taxableBase,
            totalVat = totals.totalVat,
            total = totals.total,
            status = InvoiceStatus.PENDING,
            clientId = clientId,
            userId = userId
        )

        val links = deliveryNoteIds.map { InvoiceDeliveryNote(nextId, it) }
        records.update { it + StoredInvoice(invoice, savedLines, links) }
        return invoice
    }

    private fun validateDecimal(field: String, value: BigDecimal, precision: Int, scale: Int) {
        require(value.signum() >= 0) { "$field no admite valores negativos." }
        require(value.scale() <= scale) { "$field admite como máximo $scale decimales." }
        val integerDigits = precision - scale
        require(value < BigDecimal.TEN.pow(integerDigits)) {
            "$field admite como máximo $integerDigits cifras enteras."
        }
    }
}
