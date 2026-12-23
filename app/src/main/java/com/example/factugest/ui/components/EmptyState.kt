package com.example.factugest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EmptyState(
    icon: Painter,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    buttonText: String? = null,
    onClick: (() -> Unit)? = null
) {
    StateContent(icon, MaterialTheme.colorScheme.secondary, title, description, modifier, buttonText, onClick)
}

@Composable
internal fun StateContent(
    icon: Painter,
    iconTint: Color,
    title: String,
    description: String,
    modifier: Modifier,
    buttonText: String?,
    onClick: (() -> Unit)?
) {
    CenteredState(modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp), tint = iconTint)
        Text(
            text = title,
            modifier = Modifier.widthIn(max = 420.dp).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = description,
            modifier = Modifier.widthIn(max = 420.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!buttonText.isNullOrBlank() && onClick != null) {
            PrimaryButton(text = buttonText, onClick = onClick)
        }
    }
}

@Composable
internal fun CenteredState(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        // Si el contenedor ya permite desplazarse, evitamos otro scroll sin límite.
        val layout = if (constraints.hasBoundedHeight) {
            Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
        } else {
            Modifier
        }
        Column(
            modifier = layout.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            content()
        }
    }
}
