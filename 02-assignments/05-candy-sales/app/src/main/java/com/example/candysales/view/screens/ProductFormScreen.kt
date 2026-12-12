package com.example.candysales.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.ProductController
import com.example.candysales.model.firestore.FirestoreProperties
import com.example.candysales.model.firestore.Product
import com.example.candysales.model.types.CandyTypes
import com.example.candysales.model.types.FlavorStrengths
import com.example.candysales.model.types.PackagingTypes
import com.example.candysales.model.types.Textures
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.DropdownSelector
import com.example.candysales.view.components.FormTextField
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedProduct

@Composable
fun ProductFormScreen(navController: NavController, productController: ProductController) {
    val context = LocalContext.current

    val productToEdit = SelectedProduct.product
    val isEditing = productToEdit != null

    var candyId by remember { mutableStateOf(productToEdit?.candyId ?: "") }
    var candyType by remember { mutableStateOf(productToEdit?.candyType ?: "") }
    var flavorStrength by remember { mutableStateOf(productToEdit?.flavorStrength ?: "") }
    var texture by remember { mutableStateOf(productToEdit?.texture ?: "") }
    var packagingType by remember { mutableStateOf(productToEdit?.packagingType ?: "") }
    var price by remember { mutableStateOf(productToEdit?.price?.toString() ?: "") }
    var forExport by remember { mutableStateOf(productToEdit?.forExport ?: false) }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isSaving by remember { mutableStateOf(false) }

    fun save() {
        val product = Product(
            candyId = candyId.trim(),
            candyType = candyType,
            flavorStrength = flavorStrength,
            texture = texture,
            packagingType = packagingType,
            price = price.replace(',', '.').toDoubleOrNull() ?: 0.0,
            forExport = forExport
        )

        errors = productController.validate(product)
        if (errors.isNotEmpty()) {
            return
        }

        val onSuccess: () -> Unit = {
            isSaving = false
            val message = if (isEditing) "Product updated" else "Product registered"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            navController.popBackStack(Routes.PRODUCT_LIST, inclusive = false)
        }
        val onError: (Exception) -> Unit = { error ->
            isSaving = false
            Toast.makeText(context, error.message ?: "Could not save the product", Toast.LENGTH_LONG).show()
        }

        isSaving = true
        if (isEditing) {
            productController.update(product, onSuccess, onError)
        } else {
            productController.insert(product, onSuccess, onError)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditing) "Edit product" else "New product",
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
            FormTextField(
                label = "Candy ID",
                value = candyId,
                onValueChange = { candyId = it },
                errorMessage = errors[FirestoreProperties.FIELD_CANDY_ID],
                helperText = if (isEditing) "The candy ID cannot be changed" else null,
                enabled = !isEditing
            )

            DropdownSelector(
                label = "Candy type",
                options = CandyTypes.ALL,
                selectedOption = candyType.ifBlank { null },
                optionLabel = { it },
                onOptionSelected = { candyType = it },
                errorMessage = errors[FirestoreProperties.FIELD_CANDY_TYPE],
                modifier = Modifier.fillMaxWidth()
            )

            DropdownSelector(
                label = "Flavor strength",
                options = FlavorStrengths.ALL,
                selectedOption = flavorStrength.ifBlank { null },
                optionLabel = { it },
                onOptionSelected = { flavorStrength = it },
                errorMessage = errors[FirestoreProperties.FIELD_FLAVOR_STRENGTH],
                modifier = Modifier.fillMaxWidth()
            )

            DropdownSelector(
                label = "Texture",
                options = Textures.ALL,
                selectedOption = texture.ifBlank { null },
                optionLabel = { it },
                onOptionSelected = { texture = it },
                errorMessage = errors[FirestoreProperties.FIELD_TEXTURE],
                modifier = Modifier.fillMaxWidth()
            )

            DropdownSelector(
                label = "Packaging type",
                options = PackagingTypes.ALL,
                selectedOption = packagingType.ifBlank { null },
                optionLabel = { it },
                onOptionSelected = { packagingType = it },
                errorMessage = errors[FirestoreProperties.FIELD_PACKAGING_TYPE],
                modifier = Modifier.fillMaxWidth()
            )

            FormTextField(
                label = "Price (R$)",
                value = price,
                onValueChange = { typed -> price = typed.filter { it.isDigit() || it == '.' || it == ',' } },
                errorMessage = errors[FirestoreProperties.FIELD_PRICE],
                keyboardType = KeyboardType.Decimal
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Product for export",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = forExport,
                    onCheckedChange = { forExport = it }
                )
            }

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
