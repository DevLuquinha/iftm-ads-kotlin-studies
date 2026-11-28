package com.example.employeemanagement.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.employeemanagement.data.Employee
import java.util.Locale

// Formats a salary as money, e.g. 1500.5 -> "R$ 1500.50"
fun formatSalary(salary: Double): String {
    return "R$ %.2f".format(Locale.US, salary)
}

// Card that shows all the data of one employee.
// onEdit and onDelete are optional: when null, the button is not shown
// (useful to reuse this card on the search screen).
@Composable
fun EmployeeCard(
    employee: Employee,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = employee.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "CPF: ${employee.cpf}")
            Text(text = "Age: ${employee.age}")
            Text(text = "Salary: ${formatSalary(employee.salary)}")
            Text(text = "Sector: ${employee.sector.ifBlank { "-" }}")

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
