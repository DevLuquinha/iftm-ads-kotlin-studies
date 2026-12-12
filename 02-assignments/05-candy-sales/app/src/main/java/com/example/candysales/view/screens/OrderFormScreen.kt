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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.controller.ProductController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.FirestoreProperties
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.firestore.OrderItem
import com.example.candysales.model.firestore.Product
import com.example.candysales.utils.DateUtils
import com.example.candysales.utils.ReportUtils
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.DropdownSelector
import com.example.candysales.view.components.FormTextField
import com.example.candysales.view.components.formatCnpj
import com.example.candysales.view.components.formatPrice
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedOrder

@Composable
fun OrderFormScreen(
    navController: NavController,
    orderController: OrderController,
    customerController: CustomerController,
    productController: ProductController
) {
    val context = LocalContext.current

    val orderToEdit = SelectedOrder.order
    val isEditing = orderToEdit != null

    var customerCnpj by remember { mutableStateOf(orderToEdit?.customerCnpj ?: "") }
    var items by remember { mutableStateOf(orderToEdit?.items ?: listOf()) }

    var customers by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var quantity by remember { mutableStateOf("") }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        customerController.findAll(
            onSuccess = { customerResult ->
                customers = customerResult.sortedBy { it.name }
                productController.findAll(
                    onSuccess = { productResult ->
                        products = productResult.sortedBy { it.candyType }
                        isLoading = false
                    },
                    onError = { error ->
                        isLoading = false
                        Toast.makeText(context, "Error loading products: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                )
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading customers: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun addItem() {
        val product = selectedProduct
        if (product == null) {
            Toast.makeText(context, "Select a product", Toast.LENGTH_SHORT).show()
            return
        }

        val typedQuantity = quantity.toIntOrNull() ?: 0
        if (typedQuantity <= 0) {
            Toast.makeText(context, "The quantity must be greater than zero", Toast.LENGTH_SHORT).show()
            return
        }

        if (items.any { it.candyId == product.candyId }) {
            Toast.makeText(context, "This product is already in the order", Toast.LENGTH_SHORT).show()
            return
        }

        val newItem = OrderItem(
            candyId = product.candyId,
            candyType = product.candyType,
            quantity = typedQuantity,
            unitPrice = product.price
        )
        items = items + newItem

        selectedProduct = null
        quantity = ""
    }

    fun changeQuantity(candyId: String, change: Int) {
        items = items.map {
            if (it.candyId == candyId && it.quantity + change > 0) {
                it.copy(quantity = it.quantity + change)
            } else {
                it
            }
        }
    }

    fun removeItem(candyId: String) {
        items = items.filter { it.candyId != candyId }
    }

    fun save() {
        val order = Order(
            orderId = orderToEdit?.orderId ?: "",
            customerCnpj = customerCnpj,
            orderDate = orderToEdit?.orderDate ?: "",
            items = items
        )

        errors = orderController.validate(order)
        if (errors.isNotEmpty()) {
            return
        }

        val onError: (Exception) -> Unit = { error ->
            isSaving = false
            Toast.makeText(context, error.message ?: "Could not save the order", Toast.LENGTH_LONG).show()
        }

        isSaving = true
        if (isEditing) {
            orderController.update(
                order,
                onSuccess = {
                    isSaving = false
                    Toast.makeText(context, "Order updated", Toast.LENGTH_SHORT).show()
                    navController.popBackStack(Routes.ORDER_LIST, inclusive = false)
                },
                onError = onError
            )
        } else {
            orderController.insert(
                order,
                onSuccess = { orderId ->
                    isSaving = false
                    Toast.makeText(context, "Order $orderId saved", Toast.LENGTH_SHORT).show()
                    navController.popBackStack(Routes.ORDER_LIST, inclusive = false)
                },
                onError = onError
            )
        }
    }

    val hasNoData = !isLoading && (customers.isEmpty() || products.isEmpty())
    val itemsError = errors[FirestoreProperties.FIELD_ITEMS] ?: errors[FirestoreProperties.FIELD_QUANTITY]

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditing) "Edit order" else "New order",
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
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (hasNoData) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text(
                        text = "You need at least one customer and one product to create an order.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (orderToEdit != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Order ${orderToEdit.orderId}", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Date: ${DateUtils.format(orderToEdit.orderDate)}")
                    }
                }
            }

            Text(text = "Customer", style = MaterialTheme.typography.titleMedium)

            DropdownSelector(
                label = "Customer",
                options = customers,
                selectedOption = customers.find { it.cnpj == customerCnpj },
                optionLabel = { customer -> "${customer.name} (${formatCnpj(customer.cnpj)})" },
                onOptionSelected = { customer -> customerCnpj = customer.cnpj },
                errorMessage = errors[FirestoreProperties.FIELD_CUSTOMER_CNPJ],
                enabled = !isEditing && customers.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )
            if (isEditing) {
                Text(
                    text = "The customer of an order cannot be changed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Add item", style = MaterialTheme.typography.titleMedium)

            DropdownSelector(
                label = "Product",
                options = products,
                selectedOption = selectedProduct,
                optionLabel = { product ->
                    "${product.candyType} - ${product.candyId} (${formatPrice(product.price)})"
                },
                onOptionSelected = { product -> selectedProduct = product },
                enabled = products.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )

            FormTextField(
                label = "Quantity",
                value = quantity,
                onValueChange = { typed -> quantity = typed.filter { it.isDigit() } },
                errorMessage = null,
                keyboardType = KeyboardType.Number
            )

            OutlinedButton(
                onClick = { addItem() },
                enabled = products.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Add item")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Items (${items.size})", style = MaterialTheme.typography.titleMedium)

            if (itemsError != null) {
                Text(
                    text = itemsError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (items.isEmpty()) {
                Text(
                    text = "No items yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            for (item in items) {
                OrderItemRow(
                    item = item,
                    onDecrease = { changeQuantity(item.candyId, -1) },
                    onIncrease = { changeQuantity(item.candyId, 1) },
                    onRemove = { removeItem(item.candyId) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Total", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatPrice(ReportUtils.orderTotal(Order(items = items))),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { save() },
                enabled = !isSaving && !hasNoData,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isSaving) "Saving..." else "Save order")
            }
        }
    }
}

@Composable
private fun OrderItemRow(
    item: OrderItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "${item.candyType} (${item.candyId})", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${item.quantity} x ${formatPrice(item.unitPrice)} = ${formatPrice(item.quantity * item.unitPrice)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDecrease) {
                    Text(text = "-1")
                }
                TextButton(onClick = onIncrease) {
                    Text(text = "+1")
                }
                TextButton(onClick = onRemove) {
                    Text(text = "Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
