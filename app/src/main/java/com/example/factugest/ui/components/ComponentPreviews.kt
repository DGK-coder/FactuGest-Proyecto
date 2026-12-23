package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.ui.theme.FactuGestTheme

@Composable
private fun PreviewColumn(content: @Composable () -> Unit) {
    FactuGestTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ButtonsPreview() {
    PreviewColumn {
        val save = stringResource(R.string.save)
        val cancel = stringResource(R.string.cancel)
        PrimaryButton(save, {}, Modifier.fillMaxWidth())
        PrimaryButton(save, {}, Modifier.fillMaxWidth(), isLoading = true)
        PrimaryButton(save, {}, Modifier.fillMaxWidth(), enabled = false)
        SecondaryButton(cancel, {}, Modifier.fillMaxWidth())
        SecondaryButton(cancel, {}, Modifier.fillMaxWidth(), enabled = false)
    }
}

@PreviewLightDark
@Composable
private fun TextFieldsPreview() {
    PreviewColumn {
        val name = stringResource(R.string.client_name)
        val sample = stringResource(R.string.app_name)
        FactuGestTextField(
            value = "",
            onValueChange = {},
            label = name,
            placeholder = stringResource(R.string.client_name_hint)
        )
        FactuGestTextField(
            value = "",
            onValueChange = {},
            label = name,
            isError = true,
            errorMessage = stringResource(R.string.client_name_required)
        )
        FactuGestTextField(sample, {}, label = name, readOnly = true)
        FactuGestTextField(sample, {}, label = name, enabled = false)
    }
}

@PreviewLightDark
@Composable
private fun SearchBarPreview() {
    PreviewColumn {
        FactuGestSearchBar("", {}, placeholder = stringResource(R.string.search_clients))
        FactuGestSearchBar(stringResource(R.string.app_name), {})
    }
}

@PreviewLightDark
@Composable
private fun SectionHeaderPreview() {
    PreviewColumn {
        SectionHeader(title = stringResource(R.string.screen_home))
        SectionHeader(
            title = stringResource(R.string.screen_clients),
            actionText = stringResource(R.string.see_all),
            onClick = {}
        )
        SectionHeader(
            title = stringResource(R.string.screen_invoices),
            description = stringResource(R.string.invoices_placeholder)
        )
    }
}
