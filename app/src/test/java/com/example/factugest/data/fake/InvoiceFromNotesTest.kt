package com.example.factugest.data.fake

import com.example.factugest.domain.model.DeliveryNote
import com.example.factugest.domain.model.DeliveryNoteInput
import com.example.factugest.domain.model.DeliveryNoteLine
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.DocumentLineInput
import com.example.factugest.domain.model.InvoiceFromNotesInput
import com.example.factugest.domain.model.InvoiceInput
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.domain.model.ProductInput
import com.example.factugest.domain.repository.DeliveryNoteRepository
import com.example.factugest.domain.usecase.CalculateDocumentTotals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class InvoiceFromNotesTest {
    private val clients = FakeClientRepository()
    private val products = FakeProductRepository()
    private val users = FakeUserRepository()
    private val calculate = CalculateDocumentTotals()
    private val notes = FakeDeliveryNoteRepository(clients, products, users, calculate)
    private fun repositoryWith(source: DeliveryNoteRepository) =
        FakeInvoiceRepository(clients, products, users, calculate, source)

    private val invoices = repositoryWith(notes)
    private val date = LocalDate.of(2026, 12, 22)
    private val noteInput = DeliveryNoteInput(
        1, 2, date, listOf(DocumentLineInput(1, BigDecimal("2.500")))
    )
    private val input = InvoiceFromNotesInput(1, 3, date, listOf(1))

    @Test
    fun keepsSeparateHistoricalLinesAndSharesDirectNumbering() = runBlocking {
        val first = notes.createDeliveryNote(noteInput)
        val original = notes.getDeliveryNoteLines(first.id)
        val product = requireNotNull(products.getProductById(1))
        val change = ProductInput(
            code = product.code, name = product.name, unit = product.unit,
            price = BigDecimal("3.00"), vatRate = BigDecimal("10.00"), stock = product.stock
        )
        products.updateProduct(1, change)
        val second = notes.createDeliveryNote(noteInput.copy(lines = listOf(DocumentLineInput(1, BigDecimal.ONE))))
        products.updateProduct(1, change.copy(price = BigDecimal("99.00"), vatRate = BigDecimal.ZERO))
        val direct = invoices.createInvoice(InvoiceInput(1, 3, date, noteInput.lines))
        assertTrue(invoices.getInvoiceDeliveryNotes(direct.id).isEmpty())

        val invoice = invoices.createInvoiceFromDeliveryNotes(input.copy(deliveryNoteIds = listOf(2, 1)))
        assertEquals("FAC-0002", invoice.number)
        assertEquals(InvoiceStatus.PENDING, invoice.status)
        assertEquals(input.userId, invoice.userId)
        assertEquals(listOf(second, first), invoices.getInvoiceDeliveryNotes(invoice.id))
        val lines = invoices.getInvoiceLines(invoice.id)
        assertEquals(listOf(1, 2), lines.map { it.lineNumber })
        assertEquals(listOf(1, 1), lines.map { it.productId })
        assertEquals(listOf(BigDecimal.ONE, BigDecimal("2.500")), lines.map { it.quantity })
        assertEquals(listOf(change.price, product.price), lines.map { it.unitPrice })
        assertEquals(listOf(change.vatRate, product.vatRate), lines.map { it.vatRate })
        assertEquals(BigDecimal("8.88"), invoice.taxableBase)
        assertEquals(BigDecimal("0.54"), invoice.totalVat)
        assertEquals(BigDecimal("9.42"), invoice.total)
        val noteTotals = listOf(first, second).map { requireNotNull(notes.getDeliveryNoteTotals(it.id)) }
        assertEquals(invoice.taxableBase, noteTotals.sumOf { it.taxableBase })
        assertEquals(invoice.totalVat, noteTotals.sumOf { it.totalVat })
        assertEquals(invoice.total, noteTotals.sumOf { it.total })
        assertEquals(first, notes.getDeliveryNoteById(first.id))
        assertEquals(original, notes.getDeliveryNoteLines(first.id))
        assertEquals(product.stock, products.getProductById(1)?.stock)
    }

    @Test
    fun availabilityReactsToBothFlows() = runBlocking {
        notes.createDeliveryNote(noteInput.copy(clientId = 2))
        withTimeout(5000) {
            val updates = invoices.observeAvailableDeliveryNotes(1).produceIn(this)
            try {
                assertTrue(updates.receive().isEmpty())
                val note = notes.createDeliveryNote(noteInput)
                assertEquals(listOf(note), updates.receive())
                invoices.createInvoiceFromDeliveryNotes(input.copy(deliveryNoteIds = listOf(note.id)))
                assertTrue(updates.receive().isEmpty())
                assertTrue(invoices.isDeliveryNoteInvoiced(note.id))
            } finally {
                updates.cancel()
            }
        }
    }

    @Test
    fun invalidSelectionsNeverReserveOtherNotes() = runBlocking {
        val first = notes.createDeliveryNote(noteInput)
        notes.createDeliveryNote(noteInput.copy(clientId = 2))
        notes.createDeliveryNote(noteInput.copy(issueDate = date.plusDays(1)))
        notes.createDeliveryNote(noteInput)
        val previous = invoices.createInvoiceFromDeliveryNotes(input.copy(deliveryNoteIds = listOf(4)))
        val invalid = listOf(
            input.copy(clientId = 999), input.copy(userId = 999),
            input.copy(deliveryNoteIds = emptyList()),
            input.copy(deliveryNoteIds = listOf(1, 1)),
            input.copy(deliveryNoteIds = listOf(1, 999)),
            input.copy(deliveryNoteIds = listOf(1, 2)),
            input.copy(deliveryNoteIds = listOf(1, 3)),
            input.copy(deliveryNoteIds = listOf(1, 4))
        )
        for (request in invalid) {
            val result = runCatching { invoices.createInvoiceFromDeliveryNotes(request) }
            assertTrue(request.toString(), result.exceptionOrNull() is IllegalArgumentException)
            assertFalse(invoices.isDeliveryNoteInvoiced(first.id))
            assertEquals(listOf(previous), invoices.observeInvoices().first())
            assertTrue(invoices.getInvoiceLines(2).isEmpty())
            assertTrue(invoices.getInvoiceDeliveryNotes(2).isEmpty())
        }
        assertEquals("FAC-0002", invoices.createInvoiceFromDeliveryNotes(input).number)
    }

    @Test
    fun rejectsCancelledEmptyAndInvalidNotesWithoutSavingLinks() = runBlocking {
        val first = notes.createDeliveryNote(noteInput)
        val second = notes.createDeliveryNote(noteInput)
        val line = notes.getDeliveryNoteLines(2).single()
        var header = second.copy(status = DeliveryNoteStatus.CANCELLED)
        var lines = listOf(line)
        // Simulamos situaciones que el repositorio de albaranes actual impide crear.
        val source = object : DeliveryNoteRepository by notes {
            override fun observeDeliveryNotes() = flowOf(listOf(first, header))
            override suspend fun getDeliveryNoteById(id: Int): DeliveryNote? =
                if (id == 2) header else notes.getDeliveryNoteById(id)
            override suspend fun getDeliveryNoteLines(deliveryNoteId: Int): List<DeliveryNoteLine> =
                if (deliveryNoteId == 2) lines else notes.getDeliveryNoteLines(deliveryNoteId)
        }
        val repository = repositoryWith(source)
        assertEquals(listOf(first), repository.observeAvailableDeliveryNotes(1).first())
        suspend fun checkRejected() {
            val result = runCatching {
                repository.createInvoiceFromDeliveryNotes(input.copy(deliveryNoteIds = listOf(1, 2)))
            }
            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
            assertTrue(repository.observeInvoices().first().isEmpty())
            assertFalse(repository.isDeliveryNoteInvoiced(1))
            assertFalse(repository.isDeliveryNoteInvoiced(2))
        }
        checkRejected()
        header = second
        lines = emptyList()
        checkRejected()
        lines = listOf(line.copy(unitPrice = BigDecimal("1.234")))
        checkRejected()
        lines = listOf(line.copy(quantity = BigDecimal("1000"), unitPrice = BigDecimal("10000000")))
        checkRejected()
    }

    @Test
    fun onlyOneConcurrentRequestCanInvoiceTheSameNote() = runBlocking {
        val note = notes.createDeliveryNote(noteInput)
        val results = (1..20).map {
            async(Dispatchers.Default) { runCatching { invoices.createInvoiceFromDeliveryNotes(input) } }
        }.awaitAll()
        assertEquals(1, results.count { it.isSuccess })
        assertEquals(19, results.count { it.exceptionOrNull() is IllegalArgumentException })
        assertEquals("FAC-0001", invoices.observeInvoices().first().single().number)
        assertEquals(listOf(note), invoices.getInvoiceDeliveryNotes(1))
    }
}
