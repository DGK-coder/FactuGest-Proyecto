package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.factugest.R
import com.example.factugest.ui.theme.FactuGestTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longSectionActionMovesBelowTitleWhenSpaceIsLimited() {
        val action = "Ver todos los documentos pendientes de este cliente"
        var clicks = 0
        compose.setContent {
            FactuGestTheme {
                SectionHeader(
                    title = "Facturas",
                    modifier = Modifier.width(240.dp),
                    actionText = action,
                    onClick = { clicks++ }
                )
            }
        }
        val title = compose.onNodeWithText("Facturas").assertIsDisplayed().fetchSemanticsNode()
        val button = compose.onNodeWithText(action).assertIsDisplayed()
        assertTrue(title.boundsInRoot.bottom <= button.fetchSemanticsNode().boundsInRoot.top)
        button.performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun primaryButtonDisablesWhenLoadingStarts() {
        val loading = mutableStateOf(false)
        var clicks = 0
        compose.setContent {
            FactuGestTheme {
                PrimaryButton(
                    text = "Guardar",
                    onClick = {
                        clicks++
                        loading.value = true
                    },
                    isLoading = loading.value
                )
            }
        }
        compose.onNodeWithText("Guardar").performClick().assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun searchClearsExternalValueAndHidesClearButton() {
        val value = mutableStateOf("")
        val clear = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.clear_search)
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                FactuGestSearchBar(value.value, { value.value = it }, placeholder = "Buscar clientes")
            }
        }
        compose.onNodeWithContentDescription(clear).assertDoesNotExist()
        compose.onNodeWithContentDescription("Buscar clientes").performTextInput("Ana")
        compose.runOnIdle { assertEquals("Ana", value.value) }
        compose.onNodeWithContentDescription(clear).performClick()
        compose.runOnIdle { assertEquals("", value.value) }
        compose.onNodeWithContentDescription(clear).assertDoesNotExist()
    }

    @Test
    fun textFieldOnlyShowsMessageWhileErrorIsActive() {
        val invalid = mutableStateOf(true)
        compose.setContent {
            FactuGestTheme {
                FactuGestTextField("", {}, isError = invalid.value, errorMessage = "Falta el nombre")
            }
        }
        compose.onNodeWithText("Falta el nombre").assertExists()
        compose.runOnIdle { invalid.value = false }
        compose.onNodeWithText("Falta el nombre").assertDoesNotExist()
    }

    @Test
    fun headerInvokesActionAndSecondaryButtonRespectsDisabledState() {
        var clicks = 0
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                Column {
                    SectionHeader("Clientes", actionText = "Ver todos", onClick = { clicks++ })
                    SecondaryButton("Cancelar", {}, enabled = false)
                }
            }
        }
        compose.onNodeWithText("Cancelar").assertIsNotEnabled()
        compose.onNodeWithText("Ver todos").performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }
}
