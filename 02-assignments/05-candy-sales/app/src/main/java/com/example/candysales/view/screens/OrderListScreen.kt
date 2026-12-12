package com.example.candysales.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.DropdownSelector
import com.example.candysales.view.components.OrderCard
import com.example.candysales.view.components.formatCnpj
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedOrder

@Composable
fun OrderListScreen(
    navController: NavController,
    orderController: OrderController,
    customerController: CustomerController
) {
    val context = LocalContext.current

    var customers by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var orderToDelete by remember { mutableStateOf<Order?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    fun loadOrders() {
        isLoading = true
        val customer = selectedCustomer

        val onSuccess: (List<Order>) -> Unit = { result ->
            orders = result.sortedByDescending { it.orderDate }
            isLoading = false
        }
        val onError: (Exception) -> Unit = { error ->
            isLoading = false
            Toast.makeText(context, "Error loading orders: ${error.message}", Toast.LENGTH_LONG).show()
        }

        if (customer == null) {
            orderController.findAll(onSuccess, onError)
        } else {
            orderController.findByCustomer(customer.cnpj, onSuccess, onError)
        }
    }

    LaunchedEffect(Unit) {
        customerController.findAll(
            onSuccess = { result ->
                customers = result.sortedBy { it.name }
                loadOrders()
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading customers: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun customerName(cnpj: String): String? {
        return customers.find { it.cnpj == cnpj }?.name
    }

    Scaffold(
        topBar = { AppTopBar(title = "Orders", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    SelectedOrder.order = null
                    navController.navigate(Routes.ORDER_FORM)
                }
            ) {
                Text(text = "New order")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DropdownSelector(
                label = "Filter by customer",
                options = customers,
                selectedOption = selectedCustomer,
                optionLabel = { customer -> "${customer.name} (${formatCnpj(customer.cnpj)})" },
                onOptionSelected = { customer ->
                    selectedCustomer = customer
                    loadOrders()
                },
                enabled = customers.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )

            if (selectedCustomer != null) {
                TextButton(
                    onClick = {
                        selectedCustomer = null
                        loadOrders()
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(text = "Show all orders")
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> CircularProgressIndicator()

                    orders.isEmpty() -> Text(
                        text = if (selectedCustomer != null) {
                            "This customer has no orders"
                        } else {
                            "No orders registered yet"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orders) { order ->
                            OrderCard(
                                order = order,
                                customerName = customerName(order.customerCnpj),
                                onEdit = {
                                    SelectedOrder.order = order
                                    navController.navigate(Routes.ORDER_FORM)
                                },
                                onDelete = { orderToDelete = order }
                            )
                        }
                    }
                }
            }
        }
    }

    orderToDelete?.let { order ->
        AlertDialog(
            onDismissRequest = { if (!isDeleting) orderToDelete = null },
            title = { Text(text = "Delete order") },
            text = { Text(text = "Do you really want to delete the order ${order.orderId}?") },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        orderController.delete(
                            order.orderId,
                            onSuccess = {
                                isDeleting = false
                                orderToDelete = null
                                Toast.makeText(context, "Order deleted", Toast.LENGTH_SHORT).show()
                                loadOrders()
                            },
                            onError = { error ->
                                isDeleting = false
                                orderToDelete = null
                                Toast.makeText(context, "Error deleting: ${error.message}", Toast.LENGTH_LONG).show()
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
                TextButton(enabled = !isDeleting, onClick = { orderToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
