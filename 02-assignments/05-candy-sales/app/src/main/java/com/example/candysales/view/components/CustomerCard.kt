package com.example.candysales.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.candysales.model.firestore.Customer

fun formatCnpj(cnpj: String): String {
    if (cnpj.length != 14) {
        return cnpj
    }

    return cnpj.substring(0, 2) + "." + cnpj.substring(2, 5) + "." + cnpj.substring(5, 8) +
        "/" + cnpj.substring(8, 12) + "-" + cnpj.substring(12, 14)
}

fun showOrEmpty(value: String): String {
    return value.ifBlank { "Not informed" }
}

@Composable
fun CustomerCard(
    customer: Customer,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = customer.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "CNPJ: ${formatCnpj(customer.cnpj)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = "Phone: ${showOrEmpty(customer.phone)}")
            Text(text = "WhatsApp: ${showOrEmpty(customer.whatsapp)}")
            Text(text = "Instagram: ${showOrEmpty(customer.instagram)}")
            Text(text = "Address: ${showOrEmpty(customer.address)}")

            if (onEdit != null || onDelete != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (onEdit != null) {
                        TextButton(onClick = onEdit) {
                            Text(text = "Edit")
                        }
                    }
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
