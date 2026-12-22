package com.example.factugest.data.fake

import com.example.factugest.domain.model.ProductInput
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

class FakeProductRepositoryTest {
    private val repository = FakeProductRepository()
    private val input = ProductInput(
        code = "FRU-006",
        name = "Pera",
        price = BigDecimal("2.50"),
        unit = "kg",
        vatRate = BigDecimal("4.00")
    )

    @Test
    fun addAndUpdatePreserveIdAndPreviousLists() = runBlocking {
        val products = repository.observeProducts()
        val initial = products.first()
        assertEquals(10, initial.size)
        val created = repository.addProduct(input)
        assertEquals(11, created.id)
        assertEquals(BigDecimal.ZERO, created.stock)
        assertNull(created.description)
        val afterAdd = products.first()

        val changes = input.copy(name = "Pera de agua", stock = BigDecimal("8.125"))
        val updated = repository.updateProduct(created.id, changes)
        assertEquals(created.copy(name = changes.name, stock = changes.stock), updated)
        assertEquals(updated, repository.getProductById(created.id))
        assertEquals(initial + created, afterAdd)
        assertNull(repository.getProductById(999))
        assertNull(repository.updateProduct(999, input))
        assertEquals(initial + updated, products.first())
    }

    @Test
    fun acceptsExactLimitsAndZero() = runBlocking {
        val limits = input.copy(
            code = "A".repeat(50),
            name = "B".repeat(100),
            description = "C".repeat(255),
            unit = "D".repeat(20),
            price = BigDecimal("99999999.99"),
            vatRate = BigDecimal("999.99"),
            stock = BigDecimal("9999999.999")
        )
        val created = repository.addProduct(limits)
        assertEquals(limits.price, created.price)
        assertEquals(limits.vatRate, created.vatRate)
        assertEquals(limits.stock, created.stock)
        val zero = input.copy(price = BigDecimal.ZERO, vatRate = BigDecimal.ZERO)
        assertEquals(zero.code, repository.updateProduct(created.id, zero)?.code)
    }

    @Test
    fun invalidWritesLeaveProductsUnchanged() = runBlocking {
        val initial = repository.observeProducts().first()
        val invalidInputs = listOf(
            input.copy(code = " "),
            input.copy(name = ""),
            input.copy(unit = "  "),
            input.copy(code = " fru-001 "),
            input.copy(code = "A".repeat(51)),
            input.copy(name = "B".repeat(101)),
            input.copy(description = "C".repeat(256)),
            input.copy(unit = "D".repeat(21)),
            input.copy(price = BigDecimal("-0.01")),
            input.copy(price = BigDecimal("100000000")),
            input.copy(price = BigDecimal("0.001")),
            input.copy(vatRate = BigDecimal("-0.01")),
            input.copy(vatRate = BigDecimal("1000")),
            input.copy(vatRate = BigDecimal("0.001")),
            input.copy(stock = BigDecimal("-0.001")),
            input.copy(stock = BigDecimal("10000000")),
            input.copy(stock = BigDecimal("0.0001"))
        )
        for (invalid in invalidInputs) {
            val add = runCatching { repository.addProduct(invalid) }
            val edit = runCatching { repository.updateProduct(2, invalid) }
            assertTrue(invalid.toString(), add.exceptionOrNull() is IllegalArgumentException)
            assertTrue(invalid.toString(), edit.exceptionOrNull() is IllegalArgumentException)
        }
        assertEquals(initial, repository.observeProducts().first())
    }

    @Test
    fun concurrentWritesKeepCodesAndIdsUnique() = runBlocking {
        // Dos solicitudes por código. Solo una de cada pareja puede tener éxito.
        val results = (0 until 40).map { index ->
            async(Dispatchers.Default) {
                runCatching { repository.addProduct(input.copy(code = "TEST-${index % 20}")) }
            }
        }.awaitAll()
        assertEquals(20, results.count { it.isSuccess })
        assertEquals(20, results.count { it.exceptionOrNull() is IllegalArgumentException })
        val products = repository.observeProducts().first()
        assertEquals(30, products.size)
        assertEquals(30, products.distinctBy { it.id }.size)
        assertEquals(30, products.distinctBy { it.code }.size)
    }
}
