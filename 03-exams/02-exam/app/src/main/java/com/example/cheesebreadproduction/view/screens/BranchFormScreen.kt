package com.example.cheesebreadproduction.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.FirestoreProperties
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.navigation.Routes
import com.example.cheesebreadproduction.view.navigation.SelectedBranch

@Composable
fun BranchFormScreen(navController: NavController, branchController: BranchController) {
    val context = LocalContext.current

    val branchToEdit = SelectedBranch.branch
    val isEditing = branchToEdit != null

    var branchId by remember { mutableStateOf(branchToEdit?.branchId ?: "") }
    var cityName by remember { mutableStateOf(branchToEdit?.cityName ?: "") }
    var employeeCount by remember { mutableStateOf(branchToEdit?.employeeCount?.toString() ?: "") }
    var dailyProduction by remember { mutableStateOf(branchToEdit?.dailyProductionKg?.toString() ?: "") }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isSaving by remember { mutableStateOf(false) }

    fun save() {
        val branch = Branch(
            branchId = branchId.trim(),
            cityName = cityName.trim(),
            employeeCount = employeeCount.toIntOrNull() ?: 0,
            dailyProductionKg = dailyProduction.replace(',', '.').toFloatOrNull() ?: 0f
        )

        errors = branchController.validate(branch)
        if (errors.isNotEmpty()) {
            return
        }

        val onSuccess: () -> Unit = {
            isSaving = false
            val message = if (isEditing) "Branch updated" else "Branch registered"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            navController.popBackStack(Routes.BRANCH_LIST, inclusive = false)
        }
        val onError: (Exception) -> Unit = { error ->
            isSaving = false
            Toast.makeText(context, error.message ?: "Could not save the branch", Toast.LENGTH_LONG).show()
        }

        isSaving = true
        if (isEditing) {
            branchController.update(branch, onSuccess, onError)
        } else {
            branchController.insert(branch, onSuccess, onError)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditing) "Edit branch" else "New branch",
                onBack = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FormField(
                label = "Branch ID",
                value = branchId,
                onValueChange = { branchId = it },
                errorMessage = errors[FirestoreProperties.FIELD_BRANCH_ID],
                helperText = if (isEditing) "The ID cannot be changed" else null,
                enabled = !isEditing
            )

            FormField(
                label = "City",
                value = cityName,
                onValueChange = { cityName = it },
                errorMessage = errors[FirestoreProperties.FIELD_CITY_NAME]
            )

            FormField(
                label = "Number of employees",
                value = employeeCount,
                onValueChange = { typed -> employeeCount = typed.filter { it.isDigit() } },
                errorMessage = errors[FirestoreProperties.FIELD_EMPLOYEE_COUNT],
                keyboardType = KeyboardType.Number
            )

            FormField(
                label = "Daily production (kg)",
                value = dailyProduction,
                onValueChange = { typed ->
                    dailyProduction = typed.filter { it.isDigit() || it == '.' || it == ',' }
                },
                errorMessage = errors[FirestoreProperties.FIELD_DAILY_PRODUCTION_KG],
                keyboardType = KeyboardType.Decimal
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { save() },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isSaving) "Saving..." else "Save")
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    errorMessage: String?,
    helperText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    val supportingMessage = errorMessage ?: helperText

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        isError = errorMessage != null,
        supportingText = if (supportingMessage != null) {
            { Text(text = supportingMessage) }
        } else {
            null
        },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}
