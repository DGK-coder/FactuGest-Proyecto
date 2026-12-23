package com.example.factugest.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.factugest.R
import com.example.factugest.domain.model.Client

@Composable
fun ClientCard(
    client: Client,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    DetailCard(R.drawable.ic_client, client.name, modifier, onClick) {
        CardDetail(stringResource(R.string.card_tax_id, client.taxId))
        client.city?.trim()?.takeIf { it.isNotEmpty() }?.let { CardDetail(it) }
    }
}
