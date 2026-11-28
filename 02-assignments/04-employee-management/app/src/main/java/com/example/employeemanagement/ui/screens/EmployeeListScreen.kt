package com.example.employeemanagement.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.ui.components.EmployeeCard
import com.example.employeemanagement.ui.navigation.Routes
import com.example.employeemanagement.ui.navigation.SelectedEmployee
import com.example.employeemanagement.viewmodel.EmployeeViewModel

@Composable
fun EmployeeListScreen(navController: NavController, viewModel: EmployeeViewModel) {
    val context = LocalContext.current

    var employees by remember { mutableStateOf<List<Employee>>(emptyList()) }

    // true = still waiting for the first answer from Firestore
    var isLoading by remember { mutableStateOf(true) }

    // Employee waiting for delete confirmation (null = dialog closed)
    var employeeToDelete by remember { mutableStateOf<Employee?>(null) }

    // Loads the list every time this screen is shown (also when coming back from the edit form)
    LaunchedEffect(Unit) {
        viewModel.findAll {
            employees = it.sortedBy { employee -> employee.name }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Employee list", style = MaterialTheme.typography.headlineSmall)

        if (isLoading) {
            Text(text = "Loading...")
        } else if (employees.isEmpty()) {
            Text(text = "No employees registered yet.")
        }

        // LazyColumn only draws the items visible on the screen (like RecyclerView)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(employees) { employee ->
                EmployeeCard(
                    employee = employee,
                    onEdit = {
                        SelectedEmployee.employee = employee
                        navController.navigate(Routes.EMPLOYEE_FORM)
                    },
                    onDelete = { employeeToDelete = employee }
                )
            }
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }

    // Confirmation dialog before deleting
    employeeToDelete?.let { employee ->
        AlertDialog(
            onDismissRequest = { employeeToDelete = null },
            title = { Text(text = "Delete employee") },
            text = { Text(text = "Do you really want to delete ${employee.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(employee.cpf) { success ->
                            val message = if (success) "Employee deleted!" else "Could not delete. Check your connection."
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            employeeToDelete = null
                            viewModel.findAll { employees = it.sortedBy { item -> item.name } }
                        }
                    }
                ) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { employeeToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
