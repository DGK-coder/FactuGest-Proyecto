package com.example.factugest.data.fake

import com.example.factugest.domain.model.Product
import com.example.factugest.domain.model.ProductInput
import com.example.factugest.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal

class FakeProductRepository : ProductRepository {
    // Solo una escritura puede validar y guardar datos a la vez.
    private val writeMutex = Mutex()

    // Los productos ficticios se mantienen únicamente en memoria.
    private val products = MutableStateFlow(
        listOf(
            Product(
                id = 1,
                code = "FRU-001",
                name = "Manzana roja",
                description = "Variedad Fuji",
                price = BigDecimal("2.35"),
                unit = "kg",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("38.750")
            ),
            Product(
                id = 2,
                code = "FRU-002",
                name = "Plátano",
                description = null,
                price = BigDecimal("1.95"),
                unit = "kg",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("22.400")
            ),
            Product(
                id = 3,
                code = "FRU-003",
                name = "Naranja",
                description = "Caja de 5 kg",
                price = BigDecimal("8.50"),
                unit = "caja",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("12.000")
            ),
            Product(
                id = 4,
                code = "FRU-004",
                name = "Fresa",
                description = "Bandeja de 250 g",
                price = BigDecimal("2.15"),
                unit = "bandeja",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("0.000")
            ),
            Product(
                id = 5,
                code = "FRU-005",
                name = "Sandía",
                description = null,
                price = BigDecimal("1.20"),
                unit = "kg",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("54.125")
            ),
            Product(
                id = 6,
                code = "VER-001",
                name = "Tomate pera",
                description = null,
                price = BigDecimal("2.10"),
                unit = "kg",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("17.650")
            ),
            Product(
                id = 7,
                code = "VER-002",
                name = "Lechuga",
                description = "Tipo romana",
                price = BigDecimal("0.95"),
                unit = "unidad",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("28.000")
            ),
            Product(
                id = 8,
                code = "VER-003",
                name = "Zanahoria",
                description = "Manojo de 500 g",
                price = BigDecimal("1.25"),
                unit = "manojo",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("16.000")
            ),
            Product(
                id = 9,
                code = "VER-004",
                name = "Calabacín",
                description = null,
                price = BigDecimal("1.75"),
                unit = "kg",
                vatRate = BigDecimal("4.00"),
                stock = BigDecimal("9.375")
            ),
            Product(
                id = 10,
                code = "BEB-001",
                name = "Zumo de manzana",
                description = "Botella de 1 litro",
                price = BigDecimal("3.20"),
                unit = "botella",
                vatRate = BigDecimal("10.00"),
                stock = BigDecimal("24.000")
            )
        )
    )

    override fun observeProducts(): Flow<List<Product>> = products.asStateFlow()

    override suspend fun getProductById(id: Int): Product? {
        return products.value.find { it.id == id }
    }

    override suspend fun addProduct(input: ProductInput): Product = writeMutex.withLock {
        validate(input)
        val nextId = (products.value.maxOfOrNull { it.id } ?: 0) + 1
        val product = Product(
            id = nextId,
            code = input.code.trim(),
            name = input.name,
            description = input.description,
            price = input.price,
            unit = input.unit,
            vatRate = input.vatRate,
            stock = input.stock
        )

        products.update { it + product }
        product
    }

    override suspend fun updateProduct(id: Int, input: ProductInput): Product? = writeMutex.withLock {
        val current = getProductById(id) ?: return@withLock null
        validate(input, id)

        // La copia conserva el identificador y ocupa la misma posición en la lista.
        val updated = current.copy(
            code = input.code.trim(),
            name = input.name,
            description = input.description,
            price = input.price,
            unit = input.unit,
            vatRate = input.vatRate,
            stock = input.stock
        )
        products.update { list ->
            list.map { if (it.id == id) updated else it }
        }
        updated
    }

    private fun validate(input: ProductInput, editingId: Int? = null) {
        val code = input.code.trim()
        require(code.isNotEmpty()) { "El código del producto es obligatorio." }
        require(input.name.isNotBlank()) { "El nombre del producto es obligatorio." }
        require(input.unit.isNotBlank()) { "La unidad de medida es obligatoria." }

        validateLength("El código", code, 50)
        validateLength("El nombre", input.name, 100)
        input.description?.let { validateLength("La descripción", it, 255) }
        validateLength("La unidad de medida", input.unit, 20)

        validateDecimal("El precio", input.price, 10, 2)
        validateDecimal("El porcentaje de IVA", input.vatRate, 5, 2)
        validateDecimal("El stock", input.stock, 10, 3)

        // Al editar, el producto puede conservar su propio código.
        val duplicate = products.value.any {
            it.id != editingId && it.code.equals(code, ignoreCase = true)
        }
        require(!duplicate) { "Ya existe otro producto con ese código." }
    }

    private fun validateLength(field: String, value: String, maxLength: Int) {
        require(value.codePointCount(0, value.length) <= maxLength) {
            "$field no puede superar los $maxLength caracteres."
        }
    }

    private fun validateDecimal(field: String, value: BigDecimal, precision: Int, scale: Int) {
        require(value.signum() >= 0) { "$field no puede ser negativo." }
        require(value.scale() <= scale) { "$field admite como máximo $scale decimales." }

        // DECIMAL reserva parte de la precisión para las cifras decimales.
        val integerDigits = precision - scale
        require(value < BigDecimal.TEN.pow(integerDigits)) {
            "$field admite como máximo $integerDigits cifras enteras."
        }
    }
}
