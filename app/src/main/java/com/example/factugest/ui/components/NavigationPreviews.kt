package com.example.factugest.ui.components

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.factugest.R
import com.example.factugest.ui.navigation.FactuGestDestination
import com.example.factugest.ui.theme.FactuGestTheme

@PreviewLightDark
@Composable
private fun MainTopBarPreview() {
    FactuGestTheme {
        FactuGestTopBar(title = stringResource(R.string.screen_home))
    }
}

@PreviewLightDark
@Composable
private fun SecondaryTopBarPreview() {
    FactuGestTheme {
        FactuGestTopBar(
            title = stringResource(R.string.screen_invoices),
            onBackClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun BottomBarPreview() {
    FactuGestTheme {
        FactuGestBottomBar(
            destinations = FactuGestDestination.entries,
            selectedDestination = FactuGestDestination.Clients,
            onDestinationSelected = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun BackButtonPreview() {
    FactuGestTheme {
        Surface {
            BackButton(onClick = {})
        }
    }
}
