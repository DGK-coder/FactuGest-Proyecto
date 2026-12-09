package com.example.factugest.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.factugest.ui.navigation.FactuGestDestination
import com.example.factugest.ui.navigation.FactuGestNavHost
import com.example.factugest.ui.theme.FactuGestTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FactuGestApp(modifier: Modifier = Modifier) {
    var currentDestination by rememberSaveable { mutableStateOf(FactuGestDestination.Home) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(currentDestination.titleRes)) }) },
        bottomBar = {
            NavigationBar {
                FactuGestDestination.entries.forEach { destination ->
                    val title = stringResource(destination.titleRes)
                    NavigationBarItem(
                        selected = currentDestination == destination,
                        onClick = { currentDestination = destination },
                        // Inicial provisional hasta incorporar los iconos del diseño.
                        icon = { Text(title.take(1)) },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        FactuGestNavHost(
            currentDestination = currentDestination,
            onBack = { currentDestination = FactuGestDestination.Home },
            modifier = Modifier.padding(innerPadding)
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
