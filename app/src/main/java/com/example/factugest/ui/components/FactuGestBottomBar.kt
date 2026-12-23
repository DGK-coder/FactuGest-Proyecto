package com.example.factugest.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.ui.navigation.FactuGestDestination
import com.example.factugest.ui.theme.LocalTextColors

@Composable
fun FactuGestBottomBar(
    destinations: List<FactuGestDestination>,
    selectedDestination: FactuGestDestination,
    onDestinationSelected: (FactuGestDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(modifier = modifier) {
        destinations.forEach { destination ->
            val selected = destination == selectedDestination
            NavigationBarItem(
                selected = selected,
                modifier = Modifier.padding(4.dp).background(
                    color = if (selected) colors.primaryContainer else Color.Transparent,
                    shape = CircleShape
                ),
                onClick = { onDestinationSelected(destination) },
                icon = {
                    // La etiqueta ya identifica la pestaña para el lector de pantalla.
                    Icon(painterResource(destination.iconRes()), contentDescription = null)
                },
                label = {
                    Text(
                        text = stringResource(destination.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent,
                    selectedIconColor = colors.primary,
                    selectedTextColor = LocalTextColors.current.selectedNavigation,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
        }
    }
}

@DrawableRes
private fun FactuGestDestination.iconRes(): Int = when (this) {
    FactuGestDestination.Home -> R.drawable.ic_home
    FactuGestDestination.Invoices -> R.drawable.ic_document
    FactuGestDestination.Clients -> R.drawable.ic_client
    FactuGestDestination.Settings -> R.drawable.ic_settings
}
