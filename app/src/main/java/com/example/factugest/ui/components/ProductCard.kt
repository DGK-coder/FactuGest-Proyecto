package com.example.factugest.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.factugest.R
import com.example.factugest.domain.model.Product
import com.example.factugest.util.formatEuros
import com.example.factugest.util.formatStock
import com.example.factugest.util.formatVat

@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    DetailCard(R.drawable.ic_product, product.name, modifier, onClick) {
        CardDetail(stringResource(R.string.card_product_code, product.code))
        Text(
            text = stringResource(R.string.card_price, product.price.formatEuros(), product.unit),
            style = MaterialTheme.typography.bodyLarge
        )
        CardDetail(stringResource(R.string.card_vat, product.vatRate.formatVat()))
        CardDetail(stringResource(R.string.card_stock, product.stock.formatStock(), product.unit))
    }
}
