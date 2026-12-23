package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.factugest.R
import com.example.factugest.domain.model.DeliveryNoteStatus
import com.example.factugest.domain.model.InvoiceStatus
import com.example.factugest.ui.theme.FactuGestTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StateComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun badgesDescribeAllDocumentStates() {
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                Column {
                    InvoiceStatus.entries.forEach { StatusBadge(it) }
                    DeliveryNoteStatus.entries.forEach { StatusBadge(it) }
                }
            }
        }
        listOf("Pendiente", "Pagada", "Anulada", "Emitido", "Anulado").forEach {
            compose.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun loadingHasAccessibleFallbackAndAcceptsCustomMessage() {
        val message = mutableStateOf<String?>(null)
        compose.setContent { FactuGestTheme { LoadingScreen(message = message.value) } }
        compose.onNodeWithContentDescription("Cargando").assertExists()
        compose.runOnIdle { message.value = "Buscando clientes" }
        compose.onNodeWithText("Buscando clientes").assertIsDisplayed()
    }

    @Test
    fun emptyStateRequiresBothLabelAndAction() {
        var clicks = 0
        val enabled = mutableStateOf(false)
        compose.setContent {
            FactuGestTheme {
                EmptyState(
                    icon = painterResource(R.drawable.ic_client),
                    title = "Sin clientes",
                    description = "Crea el primer cliente",
                    buttonText = "Añadir",
                    onClick = if (enabled.value) ({ clicks++ }) else null
                )
            }
        }
        compose.onNodeWithText("Añadir").assertDoesNotExist()
        compose.runOnIdle { enabled.value = true }
        compose.onNodeWithText("Añadir").performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun retryOnlyAppearsWhenProvided() {
        val retries = mutableStateOf(0)
        compose.setContent {
            FactuGestTheme {
                ErrorScreen(
                    title = "Error",
                    message = "No se pudo cargar",
                    onRetry = if (retries.value == 0) ({ retries.value++ }) else null
                )
            }
        }
        compose.onNodeWithText("Reintentar").performClick()
        compose.onNodeWithText("Reintentar").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, retries.value) }
    }

    @Test
    fun dialogLeavesVisibilityAndActionsToCaller() {
        val visible = mutableStateOf(true)
        var confirmations = 0
        compose.setContent {
            FactuGestTheme {
                if (visible.value) {
                    ConfirmationDialog(
                        title = "¿Descartar?",
                        message = "Los cambios se perderán",
                        confirmText = "Descartar",
                        cancelText = "Volver",
                        isDestructive = true,
                        onConfirm = { confirmations++ },
                        onDismiss = { visible.value = false }
                    )
                }
            }
        }
        compose.onNodeWithText("Descartar").performClick()
        compose.onNodeWithText("Volver").performClick()
        compose.onNodeWithText("¿Descartar?").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, confirmations) }
    }
}
