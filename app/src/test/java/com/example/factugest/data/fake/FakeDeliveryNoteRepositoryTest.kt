package com.example.factugest.data.fake

import com.example.factugest.domain.model.DeliveryNoteInput
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.DocumentLineInput
import com.example.factugest.domain.model.Product
import com.example.factugest.domain.model.ProductInput
import com.example.factugest.domain.repository.ProductRepository
import com.example.factugest.domain.usecase.CalculateDocumentTotals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class FakeDeliveryNoteRepositoryTest {
    private val clients = FakeClientRepository()
    private val products = FakeProductRepository()
    private val users = FakeUserRepository()
    private val calculate = CalculateDocumentTotals()
    private val repository = FakeDeliveryNoteRepository(clients, products, users, calculate)
    private val input = DeliveryNoteInput(
        clientId = 2,
        userId = 3,
        issueDate = LocalDate.of(2026, 12, 22),
        lines = listOf(
            DocumentLineInput(1, BigDecimal("0.001")),
            DocumentLineInput(2, BigDecimal("9999999.999"))
        )
    )

    @Test
    fun createsCompleteNotesAndRestartsLineNumbers() = runBlocking {
        val notes = repository.observeDeliveryNotes()
        assertTrue(notes.first().isEmpty())
        val first = repository.createDeliveryNote(input)
        val second = repository.createDeliveryNote(input.copy(lines = input.lines.take(1)))
        assertEquals(listOf(first, second), notes.first())
        assertEquals(first, repository.getDeliveryNoteById(1))
        assertEquals("ALB-0001", first.number)
        assertEquals("ALB-0002", second.number)
        assertEquals(DeliveryNoteStatus.ISSUED, first.status)
        assertEquals(input.clientId, first.clientId)
        assertEquals(input.userId, first.userId)
        assertEquals(input.issueDate, first.issueDate)
        val lines = repository.getDeliveryNoteLines(first.id)
        assertEquals(listOf(1, 2), lines.map { it.lineNumber })
        assertTrue(lines.all { it.deliveryNoteId == first.id })
        assertEquals(input.lines, lines.map { DocumentLineInput(it.productId, it.quantity) })
        assertEquals(1, repository.getDeliveryNoteLines(second.id).single().lineNumber)
    }

    @Test
    fun totalsUseStoredLinesAfterCatalogChanges() = runBlocking {
        assertNull(repository.getDeliveryNoteTotals(999))
        val note = repository.createDeliveryNote(input.copy(lines = listOf(
            DocumentLineInput(1, BigDecimal("2.500")),
            DocumentLineInput(10, BigDecimal("3"))
        )))
        val product = requireNotNull(products.getProductById(1))
        products.updateProduct(1, ProductInput(
            code = product.code, name = product.name, unit = product.unit,
            price = BigDecimal("9.99"), vatRate = BigDecimal("21.00"), stock = product.stock
        ))
        val totals = requireNotNull(repository.getDeliveryNoteTotals(note.id))
        assertEquals(BigDecimal("15.48"), totals.taxableBase)
        assertEquals(BigDecimal("1.20"), totals.totalVat)
        assertEquals(BigDecimal("16.68"), totals.total)
        assertEquals(listOf(BigDecimal("4.00"), BigDecimal("10.00")), totals.vatBreakdown.map { it.vatRate })
    }

    @Test
    fun preservesOriginalPriceAndVatWithoutChangingStock() = runBlocking {
        val product = requireNotNull(products.getProductById(1))
        val note = repository.createDeliveryNote(input)
        assertEquals(product, products.getProductById(1))
        val changes = ProductInput(
            code = product.code,
            name = product.name,
            price = BigDecimal("9.99"),
            unit = product.unit,
            vatRate = BigDecimal("21.00"),
            stock = product.stock
        )
        products.updateProduct(1, changes)
        val original = repository.getDeliveryNoteLines(note.id).first()
        assertEquals(product.price, original.unitPrice)
        assertEquals(product.vatRate, original.vatRate)
        val next = repository.createDeliveryNote(input)
        val latest = repository.getDeliveryNoteLines(next.id).first()
        assertEquals(changes.price, latest.unitPrice)
        assertEquals(changes.vatRate, latest.vatRate)
    }

    @Test
    fun invalidDocumentsDoNotLeavePartialRecordsOrConsumeNumbers() = runBlocking {
        val first = repository.createDeliveryNote(input)
        val original = repository.getDeliveryNoteLines(first.id)
        val invalid = listOf(
            input.copy(clientId = 999),
            input.copy(userId = 999),
            input.copy(lines = emptyList()),
            input.copy(lines = input.lines + DocumentLineInput(999, BigDecimal.ONE))
        ) + listOf("0", "-1", "0.0001", "1.0000", "10000000").map {
            input.copy(lines = listOf(input.lines.first(), DocumentLineInput(2, BigDecimal(it))))
        }
        for (request in invalid) {
            val result = runCatching { repository.createDeliveryNote(request) }
            assertTrue(request.toString(), result.exceptionOrNull() is IllegalArgumentException)
            assertEquals(listOf(first), repository.observeDeliveryNotes().first())
            assertEquals(original, repository.getDeliveryNoteLines(first.id))
            assertNull(repository.getDeliveryNoteById(2))
            assertTrue(repository.getDeliveryNoteLines(2).isEmpty())
        }
        assertEquals("ALB-0002", repository.createDeliveryNote(input).number)
    }

    @Test
    fun validatesPriceAndVatFromInjectedRepository() = runBlocking {
        // Simulamos un catálogo que permite devolver importes fuera de los límites.
        val product = requireNotNull(products.getProductById(2))
        var replacement = product
        val catalog = object : ProductRepository by products {
            override suspend fun getProductById(id: Int): Product? =
                if (id == product.id) replacement else products.getProductById(id)
        }
        val notes = FakeDeliveryNoteRepository(clients, catalog, users, calculate)
        val invalid = listOf("-0.01", "0.001", "100000000").map {
            product.copy(price = BigDecimal(it))
        } + listOf("-0.01", "0.001", "1000").map {
            product.copy(vatRate = BigDecimal(it))
        }
        for (item in invalid) {
            replacement = item
            val result = runCatching { notes.createDeliveryNote(input) }
            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
            assertTrue(notes.observeDeliveryNotes().first().isEmpty())
            assertTrue(notes.getDeliveryNoteLines(1).isEmpty())
        }
        replacement = product.copy(price = BigDecimal("99999999.99"), vatRate = BigDecimal("999.99"))
        assertEquals(1, notes.createDeliveryNote(input).id)
        replacement = product.copy(price = BigDecimal.ZERO, vatRate = BigDecimal.ZERO)
        assertEquals(2, notes.createDeliveryNote(input).id)
    }

    @Test
    fun concurrentCreationsKeepNumbersUniqueAndLinesTogether() = runBlocking {
        val notes = (1..40).map {
            async(Dispatchers.Default) { repository.createDeliveryNote(input) }
        }.awaitAll()
        assertEquals(40, notes.distinctBy { it.number }.size)
        assertEquals((1..40).toList(), repository.observeDeliveryNotes().first().map { it.id })
        for (note in notes) {
            val lines = repository.getDeliveryNoteLines(note.id)
            assertEquals(listOf(1, 2), lines.map { it.lineNumber })
            assertTrue(lines.all { it.deliveryNoteId == note.id })
        }
    }
}
