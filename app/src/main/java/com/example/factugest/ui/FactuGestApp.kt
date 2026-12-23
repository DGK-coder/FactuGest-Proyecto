package com.example.factugest.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.factugest.ui.components.FactuGestBottomBar
import com.example.factugest.ui.components.FactuGestTopBar
import com.example.factugest.ui.navigation.FactuGestDestination
import com.example.factugest.ui.navigation.FactuGestNavHost
import com.example.factugest.ui.theme.FactuGestTheme

@Composable
fun FactuGestApp(modifier: Modifier = Modifier) {
    var currentDestination by rememberSaveable { mutableStateOf(FactuGestDestination.Home) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            FactuGestTopBar(title = stringResource(currentDestination.titleRes))
        },
        bottomBar = {
            FactuGestBottomBar(
                destinations = FactuGestDestination.entries,
                selectedDestination = currentDestination,
                onDestinationSelected = { currentDestination = it }
            )
        }
    ) { innerPadding ->
        FactuGestNavHost(
            currentDestination = currentDestination,
            onBack = { currentDestination = FactuGestDestination.Home },
            // Las pantallas reciben el espacio útil sin volver a aplicar los márgenes.
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FactuGestAppPreview() {
    FactuGestTheme {
        FactuGestApp()
    }
}
