package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.factugest.R
import com.example.factugest.util.formatStock
import java.math.BigDecimal

internal val DefaultMinimumQuantity = BigDecimal("0.001")
private val quantityPattern = Regex("[0-9]*([,.][0-9]{0,3})?")

// Sin separador de miles para que el punto del teclado también sea decimal.
private fun BigDecimal.editableText() = stripTrailingZeros().toPlainString().replace('.', ',')

internal fun parseQuantity(text: String): BigDecimal? =
    if (quantityPattern.matches(text)) text.replace(',', '.').toBigDecimalOrNull() else null

@Composable
fun QuantitySelector(
    value: BigDecimal,
    onValueChange: (BigDecimal) -> Unit,
    unit: String,
    modifier: Modifier = Modifier,
    step: BigDecimal = BigDecimal.ONE,
    minimum: BigDecimal = DefaultMinimumQuantity,
    enabled: Boolean = true,
    maximum: BigDecimal? = null,
    onValidityChange: (Boolean) -> Unit = {}
) {
    require(step.signum() > 0 && step.stripTrailingZeros().scale() <= 3)
    require(minimum.signum() >= 0 && minimum.stripTrailingZeros().scale() <= 3)
    require(maximum == null || (maximum >= minimum && maximum.stripTrailingZeros().scale() <= 3))

    fun exceedsMaximum(number: BigDecimal) = maximum != null && number > maximum

    // El borrador conserva el campo vacío, la coma final y los ceros al escribir.
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    var draftValue by rememberSaveable { mutableStateOf(value) }
    val text = draft?.takeIf { draftValue.compareTo(value) == 0 } ?: value.editableText()
    LaunchedEffect(value) {
        if (draftValue.compareTo(value) != 0) draft = null
    }
    val parsed = parseQuantity(text)
    val error = when {
        text.isEmpty() -> stringResource(R.string.quantity_required)
        parsed == null -> stringResource(R.string.quantity_invalid)
        parsed < minimum -> stringResource(R.string.quantity_minimum, minimum.formatStock(), unit)
        maximum != null && parsed > maximum ->
            stringResource(R.string.quantity_maximum, maximum.formatStock(), unit)
        else -> null
    }
    LaunchedEffect(error == null) { onValidityChange(error == null) }

    fun changeBy(delta: BigDecimal) {
        val next = (value + delta).max(minimum)
        if (exceedsMaximum(next)) return
        draft = null
        onValueChange(next.setScale(next.scale().coerceIn(0, 3)))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuantityButton(
            symbol = stringResource(R.string.quantity_minus),
            description = stringResource(R.string.quantity_decrease),
            enabled = enabled && error == null && value > minimum,
            onClick = { changeBy(-step) }
        )
        FactuGestTextField(
            value = text,
            onValueChange = { input ->
                draft = input
                val number = parseQuantity(input)
                draftValue = number?.takeIf { it >= minimum && !exceedsMaximum(it) } ?: value
                if (draftValue.compareTo(value) != 0) onValueChange(draftValue)
            },
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.quantity_label, unit),
            isError = error != null,
            errorMessage = error,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        QuantityButton(
            symbol = stringResource(R.string.quantity_plus),
            description = stringResource(R.string.quantity_increase),
            enabled = enabled && error == null && !exceedsMaximum(value + step),
            onClick = { changeBy(step) }
        )
    }
}

@Composable
private fun QuantityButton(symbol: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description }
        )
    }
}
