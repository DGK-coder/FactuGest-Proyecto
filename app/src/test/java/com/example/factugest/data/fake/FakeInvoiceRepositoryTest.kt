package com.example.factugest.data.fake

import com.example.factugest.domain.model.DocumentLineInput
import com.example.factugest.domain.model.InvoiceInput
import com.example.factugest.domain.model.InvoiceStatus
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

class FakeInvoiceRepositoryTest {
    private val products = FakeProductRepository()
    private fun repositoryWith(catalog: ProductRepository): FakeInvoiceRepository {
        val clients = FakeClientRepository()
        val users = FakeUserRepository()
        val calculate = CalculateDocumentTotals()
        return FakeInvoiceRepository(
            clients, catalog, users, calculate,
            FakeDeliveryNoteRepository(clients, catalog, users, calculate)
        )
    }

    private val repository = repositoryWith(products)
    private val input = InvoiceInput(
        clientId = 2,
        userId = 3,
        issueDate = LocalDate.of(2026, 12, 22),
        lines = listOf(
            DocumentLineInput(1, BigDecimal("2.500")),
            DocumentLineInput(10, BigDecimal("3"))
        )
    )

    @Test
    fun storesPendingInvoiceAndKeepsOriginalPricesAndTaxes() = runBlocking {
        val invoices = repository.observeInvoices()
        assertTrue(invoices.first().isEmpty())
        val product = requireNotNull(products.getProductById(1))
        val invoice = repository.createInvoice(input)
        assertEquals(product, products.getProductById(1))
        assertEquals("FAC-0001", invoice.number)
        assertEquals(InvoiceStatus.PENDING, invoice.status)
        assertEquals(input.clientId, invoice.clientId)
        assertEquals(input.userId, invoice.userId)
        assertEquals(input.issueDate, invoice.issueDate)
        assertEquals(BigDecimal("15.48"), invoice.taxableBase)
        assertEquals(BigDecimal("1.20"), invoice.totalVat)
        assertEquals(BigDecimal("16.68"), invoice.total)

        products.updateProduct(1, ProductInput(
            code = product.code, name = product.name, unit = product.unit,
            price = BigDecimal("9.00"), vatRate = BigDecimal("21.00")
        ))
        val lines = repository.getInvoiceLines(1)
        assertEquals(listOf(1, 2), lines.map { it.lineNumber })
        assertEquals(input.lines, lines.map { DocumentLineInput(it.productId, it.quantity) })
        assertEquals(product.price, lines.first().unitPrice)
        assertEquals(product.vatRate, lines.first().vatRate)
        assertEquals(invoice, repository.getInvoiceById(1))
        val second = repository.createInvoice(input.copy(lines = input.lines.take(1)))
        assertEquals("FAC-0002", second.number)
        assertEquals(1, repository.getInvoiceLines(2).single().lineNumber)
        assertEquals(BigDecimal("27.23"), second.total)
        assertEquals(listOf(invoice, second), invoices.first())
    }

    @Test
    fun invalidReferencesAndQuantitiesLeaveNoPartialInvoices() = runBlocking {
        val first = repository.createInvoice(input)
        val invalid = listOf(
            input.copy(clientId = 999),
            input.copy(userId = 999),
            input.copy(lines = emptyList()),
            input.copy(lines = input.lines + DocumentLineInput(999, BigDecimal.ONE))
        ) + listOf("0", "-1", "0.0001", "1.0000", "10000000").map {
            input.copy(lines = input.lines + DocumentLineInput(1, BigDecimal(it)))
        }
        for (request in invalid) {
            val result = runCatching { repository.createInvoice(request) }
            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
            assertEquals(listOf(first), repository.observeInvoices().first())
            assertNull(repository.getInvoiceById(2))
            assertTrue(repository.getInvoiceLines(2).isEmpty())
        }
        assertEquals("FAC-0002", repository.createInvoice(input).number)
    }

    @Test
    fun rejectsInvalidCatalogValuesBeforeRounding() = runBlocking {
        val original = requireNotNull(products.getProductById(10))
        var replacement = original
        val catalog = object : ProductRepository by products {
            override suspend fun getProductById(id: Int): Product? =
                if (id == original.id) replacement else products.getProductById(id)
        }
        val invoices = repositoryWith(catalog)
        val invalid = listOf("-0.01", "0.001", "100000000").map {
            original.copy(price = BigDecimal(it))
        } + listOf("-0.01", "0.001", "1000").map {
            original.copy(vatRate = BigDecimal(it))
        }
        for (product in invalid) {
            replacement = product
            val result = runCatching { invoices.createInvoice(input) }
            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
            assertTrue(invoices.observeInvoices().first().isEmpty())
            assertTrue(invoices.getInvoiceLines(1).isEmpty())
        }
    }

    @Test
    fun rejectsOverflowOfEachAmountAndAcceptsExactMaximum() = runBlocking {
        suspend fun line(code: String, price: String, vat: String, quantity: String): DocumentLineInput {
            val product = products.addProduct(ProductInput(
                code = code, name = code, unit = "kg",
                price = BigDecimal(price), vatRate = BigDecimal(vat)
            ))
            return DocumentLineInput(product.id, BigDecimal(quantity))
        }

        val invalid = listOf(
            line("BASE", "10000000", "0", "1000") to "La base imponible",
            line("IVA", "2000000", "600", "1000") to "El IVA total",
            line("TOTAL", "9000000", "21", "1000") to "El total de la factura"
        )
        for ((item, field) in invalid) {
            val error = runCatching {
                repository.createInvoice(input.copy(lines = listOf(item)))
            }.exceptionOrNull()
            assertTrue(error is IllegalArgumentException && error.message.orEmpty().contains(field))
            assertTrue(repository.observeInvoices().first().isEmpty())
            assertTrue(repository.getInvoiceLines(1).isEmpty())
        }
        val lines = listOf(
            line("MAX", "99999999.99", "0", "100"),
            line("REST", "0.99", "0", "1")
        )
        val invoice = repository.createInvoice(input.copy(lines = lines))
        assertEquals("FAC-0001", invoice.number)
        assertEquals(BigDecimal("9999999999.99"), invoice.total)
        assertEquals(BigDecimal("0.00"), invoice.totalVat)
    }

    @Test
    fun concurrentCreationsKeepNumbersUniqueAndLinesTogether() = runBlocking {
        val invoices = (1..40).map {
            async(Dispatchers.Default) { repository.createInvoice(input) }
        }.awaitAll()
        assertEquals(40, invoices.distinctBy { it.number }.size)
        assertEquals((1..40).toList(), repository.observeInvoices().first().map { it.id })
        for (invoice in invoices) {
            val lines = repository.getInvoiceLines(invoice.id)
            assertEquals(listOf(1, 2), lines.map { it.lineNumber })
            assertTrue(lines.all { it.invoiceId == invoice.id })
        }
    }
}
