package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.domain.model.DocumentTotals
import com.example.factugest.util.formatEuros
import com.example.factugest.util.formatVat
import java.math.BigDecimal

@Composable
fun DocumentSummary(totals: DocumentTotals, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AmountRow(stringResource(R.string.taxable_base), totals.taxableBase)
            // Se respetan las bases, cuotas y el orden del desglose recibido.
            totals.vatBreakdown.forEach { group ->
                AmountRow(
                    label = stringResource(
                        R.string.vat_breakdown,
                        group.vatRate.formatVat(),
                        group.taxableBase.formatEuros()
                    ),
                    amount = group.vatAmount,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            HorizontalDivider()
            AmountRow(stringResource(R.string.vat_total), totals.totalVat)
        }
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            AmountRow(
                label = stringResource(R.string.document_total),
                amount = totals.total,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun AmountRow(
    label: String,
    amount: BigDecimal,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge
) {
    FlowRow(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = style, modifier = Modifier.padding(end = 8.dp))
        Text(text = amount.formatEuros(), style = style)
    }
}
