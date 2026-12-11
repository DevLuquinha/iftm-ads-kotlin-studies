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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.controller.CheeseBreadController
import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.CheeseBread
import com.example.cheesebreadproduction.model.CheeseBreadTypes
import com.example.cheesebreadproduction.model.FirestoreProperties
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.components.DropdownSelector
import com.example.cheesebreadproduction.view.components.FormTextField
import com.example.cheesebreadproduction.view.components.RatingSelector
import com.example.cheesebreadproduction.view.navigation.Routes
import com.example.cheesebreadproduction.view.navigation.SelectedCheeseBread

@Composable
fun CheeseBreadFormScreen(
    navController: NavController,
    cheeseBreadController: CheeseBreadController,
    branchController: BranchController
) {
    val context = LocalContext.current

    val cheeseBreadToEdit = SelectedCheeseBread.cheeseBread
    val isEditing = cheeseBreadToEdit != null

    var cheeseBreadId by remember { mutableStateOf(cheeseBreadToEdit?.cheeseBreadId ?: "") }
    var name by remember { mutableStateOf(cheeseBreadToEdit?.name ?: "") }
    var type by remember { mutableStateOf(cheeseBreadToEdit?.type ?: "") }
    var aroma by remember { mutableIntStateOf(cheeseBreadToEdit?.aroma ?: 0) }
    var appearance by remember { mutableIntStateOf(cheeseBreadToEdit?.appearance ?: 0) }
    var regularShape by remember { mutableIntStateOf(cheeseBreadToEdit?.regularShape ?: 0) }
    var flavor by remember { mutableIntStateOf(cheeseBreadToEdit?.flavor ?: 0) }
    var price by remember { mutableStateOf(cheeseBreadToEdit?.price?.toString() ?: "") }
    var branchId by remember { mutableStateOf(cheeseBreadToEdit?.branchId ?: "") }

    var branches by remember { mutableStateOf<List<Branch>>(emptyList()) }
    var isLoadingBranches by remember { mutableStateOf(true) }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isSaving by remember { mutableStateOf(false) }

    val hasNoBranches = !isLoadingBranches && branches.isEmpty()

    LaunchedEffect(Unit) {
        branchController.findAll(
            onSuccess = { result ->
                branches = result.sortedBy { it.cityName }
                isLoadingBranches = false
            },
            onError = { error ->
                isLoadingBranches = false
                Toast.makeText(context, "Error loading branches: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun save() {
        val cheeseBread = CheeseBread(
            cheeseBreadId = cheeseBreadId.trim(),
            name = name.trim(),
            type = type,
            aroma = aroma,
            appearance = appearance,
            regularShape = regularShape,
            flavor = flavor,
            price = price.replace(',', '.').toDoubleOrNull() ?: 0.0,
            branchId = branchId
        )

        errors = cheeseBreadController.validate(cheeseBread)
        if (errors.isNotEmpty()) {
            return
        }

        val onSuccess: () -> Unit = {
            isSaving = false
            val message = if (isEditing) "Cheese bread updated" else "Cheese bread registered"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            navController.popBackStack(Routes.CHEESE_BREAD_LIST, inclusive = false)
        }
        val onError: (Exception) -> Unit = { error ->
            isSaving = false
            Toast.makeText(context, error.message ?: "Could not save the cheese bread", Toast.LENGTH_LONG).show()
        }

        isSaving = true
        if (isEditing) {
            cheeseBreadController.update(cheeseBread, onSuccess, onError)
        } else {
            cheeseBreadController.insert(cheeseBread, onSuccess, onError)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditing) "Edit cheese bread" else "New cheese bread",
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
            if (hasNoBranches) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text(
                        text = "There are no branches yet. Register a branch first: " +
                            "every cheese bread must belong to one.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Text(text = "Product", style = MaterialTheme.typography.titleMedium)

            FormTextField(
                label = "Cheese bread ID",
                value = cheeseBreadId,
                onValueChange = { cheeseBreadId = it },
                errorMessage = errors[FirestoreProperties.FIELD_CHEESE_BREAD_ID],
                helperText = if (isEditing) "The ID cannot be changed" else null,
                enabled = !isEditing
            )

            FormTextField(
                label = "Name",
                value = name,
                onValueChange = { name = it },
                errorMessage = errors[FirestoreProperties.FIELD_NAME]
            )

            DropdownSelector(
                label = "Type",
                options = CheeseBreadTypes.ALL,
                selectedOption = type.ifBlank { null },
                optionLabel = { it },
                onOptionSelected = { type = it },
                errorMessage = errors[FirestoreProperties.FIELD_TYPE],
                modifier = Modifier.fillMaxWidth()
            )

            FormTextField(
                label = "Price (R$)",
                value = price,
                onValueChange = { typed -> price = typed.filter { it.isDigit() || it == '.' || it == ',' } },
                errorMessage = errors[FirestoreProperties.FIELD_PRICE],
                keyboardType = KeyboardType.Decimal
            )

            if (isLoadingBranches) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            DropdownSelector(
                label = "Branch",
                options = branches,
                selectedOption = branches.find { it.branchId == branchId },
                optionLabel = { branch -> "${branch.cityName} (${branch.branchId})" },
                onOptionSelected = { branch -> branchId = branch.branchId },
                errorMessage = errors[FirestoreProperties.FIELD_BRANCH_ID],
                enabled = branches.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Ratings (1 to 5)", style = MaterialTheme.typography.titleMedium)

            RatingSelector(
                label = "Aroma",
                rating = aroma,
                onRatingSelected = { aroma = it },
                errorMessage = errors[FirestoreProperties.FIELD_AROMA]
            )
            RatingSelector(
                label = "Appearance",
                rating = appearance,
                onRatingSelected = { appearance = it },
                errorMessage = errors[FirestoreProperties.FIELD_APPEARANCE]
            )
            RatingSelector(
                label = "Regular shape",
                rating = regularShape,
                onRatingSelected = { regularShape = it },
                errorMessage = errors[FirestoreProperties.FIELD_REGULAR_SHAPE]
            )
            RatingSelector(
                label = "Flavor",
                rating = flavor,
                onRatingSelected = { flavor = it },
                errorMessage = errors[FirestoreProperties.FIELD_FLAVOR]
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { save() },
                enabled = !isSaving && !hasNoBranches,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isSaving) "Saving..." else "Save")
            }
        }
    }
}
