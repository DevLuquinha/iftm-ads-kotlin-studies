package com.example.employeemanagement.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.ui.components.SectorSelector
import com.example.employeemanagement.ui.navigation.SelectedEmployee
import com.example.employeemanagement.viewmodel.EmployeeViewModel

@Composable
fun EmployeeFormScreen(navController: NavController, viewModel: EmployeeViewModel) {
    val context = LocalContext.current

    // Employee chosen on the list screen (null = register a new employee)
    val employeeToEdit = SelectedEmployee.employee
    val isEditing = employeeToEdit != null

    // One state for each field of the form (filled with the employee's data when editing)
    var cpf by remember { mutableStateOf(employeeToEdit?.cpf ?: "") }
    var name by remember { mutableStateOf(employeeToEdit?.name ?: "") }
    var age by remember { mutableStateOf(employeeToEdit?.age?.toString() ?: "") }
    var salary by remember { mutableStateOf(employeeToEdit?.salary?.toString() ?: "") }
    var sector by remember { mutableStateOf(employeeToEdit?.sector ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // true = waiting for Firestore (disables the Save button to avoid saving twice)
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isEditing) "Edit employee" else "Register employee",
            style = MaterialTheme.typography.headlineSmall
        )

        // The CPF is the ID of the document, so it can't be changed when editing.
        // Only digits are accepted, up to 11.
        FormField(
            label = "CPF (11 digits)",
            value = cpf,
            onValueChange = { typed -> cpf = typed.filter { it.isDigit() }.take(11) },
            keyboardType = KeyboardType.Number,
            enabled = !isEditing
        )

        // ";" is removed because it separates the fields in the backup file
        FormField(
            label = "Name",
            value = name,
            onValueChange = { name = it.replace(";", "") }
        )

        FormField(
            label = "Age",
            value = age,
            onValueChange = { typed -> age = typed.filter { it.isDigit() }.take(3) },
            keyboardType = KeyboardType.Number
        )

        FormField(
            label = "Salary (e.g. 2500.50)",
            value = salary,
            onValueChange = { salary = it.replace(";", "") },
            keyboardType = KeyboardType.Decimal
        )

        SectorSelector(
            selectedSector = sector,
            onSectorSelected = { sector = it },
            modifier = Modifier.fillMaxWidth()
        )

        errorMessage?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                val ageNumber = age.toIntOrNull()
                // Accepts both "2500.50" and "2500,50"
                val salaryNumber = salary.replace(',', '.').toDoubleOrNull()

                // Checks every field before talking to Firestore
                errorMessage = when {
                    cpf.length != 11 -> "The CPF must have 11 digits."
                    name.isBlank() -> "Type the employee's name."
                    ageNumber == null || ageNumber <= 0 -> "Type a valid age."
                    salaryNumber == null || salaryNumber < 0 -> "Type a valid salary."
                    sector.isBlank() -> "Select a sector."
                    else -> null
                }

                if (errorMessage == null && ageNumber != null && salaryNumber != null) {
                    val employee = Employee(
                        cpf = cpf,
                        name = name.trim(),
                        age = ageNumber,
                        salary = salaryNumber,
                        sector = sector
                    )

                    isSaving = true

                    if (isEditing) {
                        viewModel.update(employee) { success ->
                            isSaving = false
                            if (success) {
                                Toast.makeText(context, "Employee updated!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            } else {
                                errorMessage = "Could not update. Check your connection."
                            }
                        }
                    } else {
                        viewModel.insert(employee) { success ->
                            isSaving = false
                            if (success) {
                                Toast.makeText(context, "Employee registered!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            } else {
                                errorMessage = "This CPF is already registered or the connection failed."
                            }
                        }
                    }
                }
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = if (isSaving) "Saving..." else "Save")
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}

// Reusable text field, so we don't repeat the same OutlinedTextField 4 times
@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}
