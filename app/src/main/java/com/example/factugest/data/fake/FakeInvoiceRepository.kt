package com.example.factugest.data.fake

import com.example.factugest.domain.model.Invoice
import com.example.factugest.domain.model.InvoiceInput
import com.example.factugest.domain.model.InvoiceLine
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.domain.repository.ClientRepository
import com.example.factugest.domain.repository.InvoiceRepository
import com.example.factugest.domain.repository.ProductRepository
import com.example.factugest.domain.repository.UserRepository
import com.example.factugest.domain.usecase.CalculateDocumentTotals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal

class FakeInvoiceRepository(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository,
    private val calculateDocumentTotals: CalculateDocumentTotals
) : InvoiceRepository {
    // La cabecera con los importes y sus líneas forman un único registro.
    private data class StoredInvoice(
        val invoice: Invoice,
        val lines: List<InvoiceLine>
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

    override suspend fun createInvoice(input: InvoiceInput): Invoice =
        writeMutex.withLock {
            val lines = input.lines.toList()
            require(lines.isNotEmpty()) { "La factura debe contener al menos una línea." }
            requireNotNull(clientRepository.getClientById(input.clientId)) {
                "No existe el cliente con identificador ${input.clientId}."
            }
            requireNotNull(userRepository.getUserById(input.userId)) {
                "No existe el usuario con identificador ${input.userId}."
            }

            val nextId = (records.value.lastOrNull()?.invoice?.id ?: 0) + 1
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

                InvoiceLine(
                    invoiceId = nextId,
                    lineNumber = lineNumber,
                    productId = product.id,
                    quantity = line.quantity,
                    unitPrice = product.price,
                    vatRate = product.vatRate
                )
            }

            // Usamos los mismos precios y tipos de IVA que conservará la factura.
            val totals = calculateDocumentTotals(savedLines.map {
                CalculateDocumentTotals.Line(it.quantity, it.unitPrice, it.vatRate)
            })
            validateDecimal("La base imponible", totals.taxableBase, 12, 2)
            validateDecimal("El IVA total", totals.totalVat, 12, 2)
            validateDecimal("El total de la factura", totals.total, 12, 2)

            val invoice = Invoice(
                id = nextId,
                number = "FAC-" + nextId.toString().padStart(4, '0'),
                issueDate = input.issueDate,
                taxableBase = totals.taxableBase,
                totalVat = totals.totalVat,
                total = totals.total,
                status = InvoiceStatus.PENDING,
                clientId = input.clientId,
                userId = input.userId
            )

            // Solo publicamos la factura cuando todas las comprobaciones han terminado.
            records.update { it + StoredInvoice(invoice, savedLines) }
            invoice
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
