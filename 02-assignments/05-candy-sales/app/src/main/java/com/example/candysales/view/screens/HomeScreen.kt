package com.example.candysales.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.controller.ProductController
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.StatCard
import com.example.candysales.view.navigation.Routes

@Composable
fun HomeScreen(
    navController: NavController,
    customerController: CustomerController,
    productController: ProductController,
    orderController: OrderController
) {
    val context = LocalContext.current

    var customerCount by remember { mutableStateOf<Int?>(null) }
    var productCount by remember { mutableStateOf<Int?>(null) }
    var orderCount by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        customerController.findAll(
            onSuccess = { customers -> customerCount = customers.size },
            onError = { error ->
                Toast.makeText(context, "Error loading customers: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        productController.findAll(
            onSuccess = { products -> productCount = products.size },
            onError = { error ->
                Toast.makeText(context, "Error loading products: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        orderController.findAll(
            onSuccess = { orders -> orderCount = orders.size },
            onError = { error ->
                Toast.makeText(context, "Error loading orders: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Candy Sales") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "Doces Caseiros Inconfidência", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "High-end homemade sweets from Minas Gerais",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text(text = "In the database", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    value = customerCount?.toString() ?: "...",
                    label = "Customers",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = productCount?.toString() ?: "...",
                    label = "Products",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = orderCount?.toString() ?: "...",
                    label = "Orders",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(text = "Menu", style = MaterialTheme.typography.titleMedium)
            HomeMenuItem(
                title = "Customers",
                description = "Supermarket owners who buy our sweets",
                onClick = { navController.navigate(Routes.CUSTOMER_LIST) }
            )
            HomeMenuItem(
                title = "Products",
                description = "Our homemade sweets with their prices",
                onClick = { navController.navigate(Routes.PRODUCT_LIST) }
            )
            HomeMenuItem(
                title = "Orders",
                description = "Sell several products to a customer",
                onClick = { navController.navigate(Routes.ORDER_LIST) }
            )
            HomeMenuItem(
                title = "Reports",
                description = "Best buyers, monthly ranking, average ticket and more",
                onClick = { navController.navigate(Routes.REPORTS) }
            )
            HomeMenuItem(
                title = "Backup",
                description = "Copy all the data from Firebase to Room and read it",
                onClick = { navController.navigate(Routes.BACKUP) }
            )
        }
    }
}

@Composable
private fun HomeMenuItem(title: String, description: String, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
