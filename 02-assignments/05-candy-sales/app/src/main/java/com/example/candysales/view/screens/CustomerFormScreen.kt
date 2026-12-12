package com.example.candysales.view.screens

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
import com.example.candysales.controller.CustomerController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.FirestoreProperties
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.CnpjVisualTransformation
import com.example.candysales.view.components.FormTextField
import com.example.candysales.view.components.PhoneVisualTransformation
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedCustomer

@Composable
fun CustomerFormScreen(navController: NavController, customerController: CustomerController) {
    val context = LocalContext.current

    val customerToEdit = SelectedCustomer.customer
    val isEditing = customerToEdit != null

    var cnpj by remember { mutableStateOf(customerToEdit?.cnpj ?: "") }
    var name by remember { mutableStateOf(customerToEdit?.name ?: "") }
    var phone by remember { mutableStateOf(customerToEdit?.phone ?: "") }
    var whatsapp by remember { mutableStateOf(customerToEdit?.whatsapp ?: "") }
    var instagram by remember { mutableStateOf(customerToEdit?.instagram ?: "") }
    var address by remember { mutableStateOf(customerToEdit?.address ?: "") }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isSaving by remember { mutableStateOf(false) }

    fun save() {
        val customer = Customer(
            cnpj = cnpj.trim(),
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim(),
            instagram = instagram.trim(),
            whatsapp = whatsapp.trim()
        )

        errors = customerController.validate(customer)
        if (errors.isNotEmpty()) {
            return
        }

        val onSuccess: () -> Unit = {
            isSaving = false
            val message = if (isEditing) "Customer updated" else "Customer registered"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            navController.popBackStack(Routes.CUSTOMER_LIST, inclusive = false)
        }
        val onError: (Exception) -> Unit = { error ->
            isSaving = false
            Toast.makeText(context, error.message ?: "Could not save the customer", Toast.LENGTH_LONG).show()
        }

        isSaving = true
        if (isEditing) {
            customerController.update(customer, onSuccess, onError)
        } else {
            customerController.insert(customer, onSuccess, onError)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditing) "Edit customer" else "New customer",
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
                label = "CNPJ",
                value = cnpj,
                onValueChange = { typed -> cnpj = typed.filter { it.isDigit() }.take(14) },
                errorMessage = errors[FirestoreProperties.FIELD_CNPJ],
                helperText = if (isEditing) "The CNPJ cannot be changed" else "Only numbers (14 digits)",
                keyboardType = KeyboardType.Number,
                enabled = !isEditing,
                visualTransformation = CnpjVisualTransformation()
            )

            FormTextField(
                label = "Name",
                value = name,
                onValueChange = { name = it },
                errorMessage = errors[FirestoreProperties.FIELD_NAME]
            )

            FormTextField(
                label = "Phone (optional)",
                value = phone,
                onValueChange = { typed -> phone = typed.filter { it.isDigit() }.take(11) },
                errorMessage = errors[FirestoreProperties.FIELD_PHONE],
                helperText = "Area code + number, only digits",
                keyboardType = KeyboardType.Phone,
                visualTransformation = PhoneVisualTransformation()
            )

            FormTextField(
                label = "WhatsApp (optional)",
                value = whatsapp,
                onValueChange = { typed -> whatsapp = typed.filter { it.isDigit() }.take(11) },
                errorMessage = errors[FirestoreProperties.FIELD_WHATSAPP],
                helperText = "Area code + number, only digits",
                keyboardType = KeyboardType.Phone,
                visualTransformation = PhoneVisualTransformation()
            )

            FormTextField(
                label = "Instagram (optional)",
                value = instagram,
                onValueChange = { instagram = it },
                errorMessage = errors[FirestoreProperties.FIELD_INSTAGRAM]
            )

            FormTextField(
                label = "Address (optional)",
                value = address,
                onValueChange = { address = it },
                errorMessage = errors[FirestoreProperties.FIELD_ADDRESS]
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
