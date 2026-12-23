package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.util.formatEuros
import com.example.factugest.util.formatIssueDate
import java.math.BigDecimal
import java.time.LocalDate

@Composable
fun DeliveryNoteSelectionCard(
    number: String,
    issueDate: LocalDate,
    total: BigDecimal,
    selected: Boolean,
    available: Boolean,
    onSelectionChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().toggleable(
                value = selected,
                enabled = available,
                role = Role.Checkbox,
                onValueChange = onSelectionChange
            ).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // La fila recibe también los toques sobre la casilla.
            Checkbox(checked = selected, onCheckedChange = null, enabled = available)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.card_delivery_note, number),
                    style = MaterialTheme.typography.titleMedium
                )
                CardDetail(stringResource(R.string.card_issue_date, issueDate.formatIssueDate()))
                Text(
                    text = stringResource(R.string.card_total, total.formatEuros()),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = stringResource(if (available) R.string.note_available else R.string.note_unavailable),
                    color = if (available) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
