package com.example.candysales.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.CnpjVisualTransformation
import com.example.candysales.view.components.CustomerCard
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedCustomer

@Composable
fun CustomerListScreen(
    navController: NavController,
    customerController: CustomerController,
    orderController: OrderController
) {
    val context = LocalContext.current

    var customers by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchCnpj by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<List<Customer>?>(null) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }
    var orderCountToDelete by remember { mutableIntStateOf(0) }
    var isDeleting by remember { mutableStateOf(false) }

    fun loadCustomers() {
        customerController.findAll(
            onSuccess = { result ->
                customers = result.sortedBy { it.name }
                isLoading = false
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading customers: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun search() {
        if (searchCnpj.length != 14) {
            Toast.makeText(context, "Type the 14 digits of the CNPJ", Toast.LENGTH_SHORT).show()
            return
        }

        customerController.findByCnpj(
            searchCnpj,
            onSuccess = { customer ->
                searchResult = if (customer == null) listOf() else listOf(customer)
            },
            onError = { error ->
                Toast.makeText(context, "Error searching: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    LaunchedEffect(Unit) {
        loadCustomers()
    }

    val shownCustomers = searchResult ?: customers

    Scaffold(
        topBar = { AppTopBar(title = "Customers", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    SelectedCustomer.customer = null
                    navController.navigate(Routes.CUSTOMER_FORM)
                }
            ) {
                Text(text = "Add customer")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchCnpj,
                    onValueChange = { typed -> searchCnpj = typed.filter { it.isDigit() }.take(14) },
                    label = { Text(text = "Search by CNPJ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = CnpjVisualTransformation(),
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { search() }) {
                    Text(text = "Search")
                }
            }

            if (searchResult != null) {
                TextButton(
                    onClick = {
                        searchResult = null
                        searchCnpj = ""
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(text = "Show all customers")
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> CircularProgressIndicator()

                    shownCustomers.isEmpty() -> Text(
                        text = if (searchResult != null) {
                            "No customer found with this CNPJ"
                        } else {
                            "No customers registered yet"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(shownCustomers) { customer ->
                            CustomerCard(
                                customer = customer,
                                onEdit = {
                                    SelectedCustomer.customer = customer
                                    navController.navigate(Routes.CUSTOMER_FORM)
                                },
                                onDelete = {
                                    orderController.findByCustomer(
                                        customer.cnpj,
                                        onSuccess = { orders ->
                                            orderCountToDelete = orders.size
                                            customerToDelete = customer
                                        },
                                        onError = { error ->
                                            Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    customerToDelete?.let { customer ->
        val orderWord = if (orderCountToDelete == 1) "order" else "orders"
        val message = if (orderCountToDelete > 0) {
            "${customer.name} has $orderCountToDelete $orderWord. They will be deleted too."
        } else {
            "Do you really want to delete ${customer.name}?"
        }

        AlertDialog(
            onDismissRequest = { if (!isDeleting) customerToDelete = null },
            title = { Text(text = "Delete customer") },
            text = { Text(text = message) },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        customerController.delete(
                            customer.cnpj,
                            onSuccess = {
                                isDeleting = false
                                customerToDelete = null
                                searchResult = null
                                Toast.makeText(context, "Customer deleted", Toast.LENGTH_SHORT).show()
                                loadCustomers()
                            },
                            onError = { error ->
                                isDeleting = false
                                customerToDelete = null
                                Toast.makeText(context, "Error deleting: ${error.message}", Toast.LENGTH_LONG).show()
                                loadCustomers()
                            }
                        )
                    }
                ) {
                    Text(
                        text = if (isDeleting) "Deleting..." else "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(enabled = !isDeleting, onClick = { customerToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
