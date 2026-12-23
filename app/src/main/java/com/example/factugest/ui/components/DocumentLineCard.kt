package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.util.formatEuros
import com.example.factugest.util.formatStock
import com.example.factugest.util.formatVat
import java.math.BigDecimal

// DECIMAL(10,3) admite siete cifras enteras y tres decimales.
private val MaximumLineQuantity = BigDecimal("9999999.999")

@Composable
fun DocumentLineCard(
    productName: String,
    quantity: BigDecimal,
    unit: String,
    unitPrice: BigDecimal,
    vatRate: BigDecimal,
    lineAmount: BigDecimal,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    onQuantityChange: ((BigDecimal) -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    step: BigDecimal = BigDecimal.ONE,
    minimum: BigDecimal = DefaultMinimumQuantity,
    onValidityChange: (Boolean) -> Unit = {}
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(productName, style = MaterialTheme.typography.titleMedium)
            CardDetail(stringResource(R.string.card_price, unitPrice.formatEuros(), unit))
            CardDetail(stringResource(R.string.card_vat, vatRate.formatVat()))
            if (!readOnly && onQuantityChange != null) {
                QuantitySelector(
                    value = quantity,
                    onValueChange = onQuantityChange,
                    unit = unit,
                    step = step,
                    minimum = minimum,
                    maximum = MaximumLineQuantity,
                    onValidityChange = onValidityChange
                )
            } else {
                CardDetail(stringResource(R.string.quantity_display, quantity.formatStock(), unit))
            }
            Text(
                text = stringResource(R.string.line_amount, lineAmount.formatEuros()),
                style = MaterialTheme.typography.bodyLarge
            )
            if (!readOnly && onRemove != null) {
                SecondaryButton(text = stringResource(R.string.line_remove), onClick = onRemove)
            }
        }
    }
}
