package com.example.factugest.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.example.factugest.R
import com.example.factugest.ui.FactuGestApp
import com.example.factugest.ui.navigation.FactuGestDestination
import com.example.factugest.ui.theme.FactuGestTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun longTitleKeepsBackButtonAccessibleAndVisibilityIsExternal() {
        var clicks = 0
        val visible = mutableStateOf(true)
        compose.setContent {
            FactuGestTheme(darkTheme = true) {
                FactuGestTopBar(
                    title = "Detalle de la factura de un cliente con una razón social muy larga",
                    modifier = Modifier.width(280.dp),
                    showBackButton = visible.value,
                    onBackClick = { clicks++ }
                )
            }
        }
        val back = compose.onNodeWithContentDescription(context.getString(R.string.navigate_back))
        back.assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        compose.runOnIdle {
            assertEquals(1, clicks)
            visible.value = false
        }
        back.assertDoesNotExist()
    }

    @Test
    fun bottomBarOnlyRequestsSelectionUntilParentUpdatesIt() {
        val selected = mutableStateOf(FactuGestDestination.Home)
        val events = mutableListOf<FactuGestDestination>()
        compose.setContent {
            FactuGestTheme {
                FactuGestBottomBar(
                    destinations = listOf(FactuGestDestination.Home, FactuGestDestination.Clients),
                    selectedDestination = selected.value,
                    onDestinationSelected = { events.add(it) }
                )
            }
        }
        val clients = compose.onNodeWithText(context.getString(R.string.screen_clients))
        clients.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        compose.onNodeWithText(context.getString(R.string.screen_home)).assertIsSelected()
        compose.runOnIdle {
            assertEquals(listOf(FactuGestDestination.Clients), events)
            selected.value = events.single()
        }
        clients.assertIsSelected()
    }

    @Test
    fun appShowsContentBetweenBarsAndSystemBackReturnsHome() {
        compose.setContent { FactuGestTheme { FactuGestApp() } }
        fun tab(id: Int) = compose.onNode(hasText(context.getString(id)) and hasClickAction())
        tab(R.string.screen_home).assertIsSelected()
        tab(R.string.screen_clients).performClick()
        compose.waitForIdle()
        val clients = tab(R.string.screen_clients).assertIsSelected().fetchSemanticsNode()
        val content = compose.onNodeWithText(context.getString(R.string.clients_placeholder))
            .assertIsDisplayed().fetchSemanticsNode()
        val titles = compose.onAllNodes(
            hasText(context.getString(R.string.screen_clients)) and !hasClickAction()
        ).fetchSemanticsNodes()
        // El título de la barra y el encabezado del contenido tienen el mismo texto.
        assertEquals(2, titles.size)
        val (barTitle, sectionTitle) = titles.sortedBy { it.boundsInRoot.top }
        assertTrue(barTitle.boundsInRoot.bottom <= sectionTitle.boundsInRoot.top)
        assertTrue(sectionTitle.boundsInRoot.bottom <= content.boundsInRoot.top)
        assertTrue(content.boundsInRoot.bottom <= clients.boundsInRoot.top)
        Espresso.pressBack()
        compose.waitForIdle()
        tab(R.string.screen_home).assertIsSelected()
        compose.onNodeWithText(context.getString(R.string.home_placeholder)).assertIsDisplayed()
    }
}
