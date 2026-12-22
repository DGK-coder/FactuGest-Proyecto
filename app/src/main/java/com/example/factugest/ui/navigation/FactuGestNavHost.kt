package com.example.factugest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.factugest.ui.screens.clients.ClientsScreen
import com.example.factugest.ui.screens.home.HomeScreen
import com.example.factugest.ui.screens.documents.InvoicesScreen
import com.example.factugest.ui.screens.settings.SettingsScreen

@Composable
fun FactuGestNavHost(
    currentDestination: FactuGestDestination,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Cada pestaña conserva su estado y sus ViewModels mientras se muestra otra.
    val tabEntries = FactuGestDestination.entries.associateWith { destination ->
        rememberDecoratedNavEntries(
            backStack = listOf(destination),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key -> NavEntry(key) { FactuGestScreen(it) } }
        )
    }

    val home = FactuGestDestination.Home
    val entries = if (currentDestination == home) tabEntries.getValue(home)
        else tabEntries.getValue(home) + tabEntries.getValue(currentDestination)
    NavDisplay(entries = entries, onBack = onBack, modifier = modifier)
}

@Composable
private fun FactuGestScreen(destination: FactuGestDestination) {
    when (destination) {
        FactuGestDestination.Home -> HomeScreen()
        FactuGestDestination.Invoices -> InvoicesScreen()
        FactuGestDestination.Clients -> ClientsScreen()
        FactuGestDestination.Settings -> SettingsScreen()
    }
}
