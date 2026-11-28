package com.example.employeemanagement.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.ui.components.formatSalary
import com.example.employeemanagement.ui.navigation.Routes
import com.example.employeemanagement.ui.navigation.SelectedEmployee
import com.example.employeemanagement.viewmodel.EmployeeViewModel
import java.util.Locale

@Composable
fun HomeScreen(navController: NavController, viewModel: EmployeeViewModel) {
    val context = LocalContext.current

    // Statistics shown on the card
    var count by remember { mutableIntStateOf(0) }
    var averageAge by remember { mutableStateOf<Double?>(null) }
    var highestSalary by remember { mutableStateOf<Employee?>(null) }

    // true = the "restore backup" confirmation dialog is open
    var showRestoreDialog by remember { mutableStateOf(false) }

    // true = waiting for Firestore (disables the backup buttons to avoid double taps)
    var isWorking by remember { mutableStateOf(false) }

    // Asks the ViewModel for the 3 statistics again
    fun loadStatistics() {
        viewModel.countEmployees { count = it }
        viewModel.averageAge { averageAge = it }
        viewModel.highestSalary { highestSalary = it }
    }

    // Runs every time this screen is shown (also when coming back from another screen)
    LaunchedEffect(Unit) {
        loadStatistics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Employee Management", style = MaterialTheme.typography.headlineMedium)

        // Statistics card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Statistics", style = MaterialTheme.typography.titleMedium)

                Text(text = "Employees in the company: $count")

                val averageText = averageAge?.let { "%.1f years".format(Locale.US, it) } ?: "no data"
                Text(text = "Average age: $averageText")

                val salaryText = highestSalary?.let { "${formatSalary(it.salary)} (${it.name})" } ?: "no data"
                Text(text = "Highest salary: $salaryText")
            }
        }

        Button(
            onClick = {
                SelectedEmployee.employee = null // empty form = register a new employee
                navController.navigate(Routes.EMPLOYEE_FORM)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Register employee")
        }

        Button(
            onClick = { navController.navigate(Routes.EMPLOYEE_LIST) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Employee list")
        }

        Button(
            onClick = { navController.navigate(Routes.SEARCH) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Search (CPF, name or sector)")
        }

        HorizontalDivider()

        Text(text = "Backup (text file on this phone)", style = MaterialTheme.typography.titleMedium)

        OutlinedButton(
            onClick = {
                isWorking = true
                viewModel.backup { success ->
                    isWorking = false
                    val message = if (success) {
                        "Backup done!"
                    } else {
                        "Backup failed (no employees or no connection)."
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            },
            enabled = !isWorking,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Make backup")
        }

        OutlinedButton(
            onClick = { showRestoreDialog = true },
            enabled = !isWorking,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Restore backup")
        }
    }

    // Confirmation dialog before restoring
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text(text = "Restore backup") },
            text = {
                Text(
                    text = "The employees saved in the backup will be sent to the database again. " +
                        "Their current data will be replaced by the backup data."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreDialog = false
                        isWorking = true
                        viewModel.restore { success ->
                            isWorking = false
                            val message = if (success) {
                                "Backup restored!"
                            } else {
                                "Restore failed (no backup or no connection)."
                            }
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            loadStatistics()
                        }
                    }
                ) {
                    Text(text = "Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
