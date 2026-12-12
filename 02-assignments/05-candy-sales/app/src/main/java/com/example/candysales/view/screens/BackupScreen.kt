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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.candysales.controller.BackupController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.firestore.Product
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.CustomerCard
import com.example.candysales.view.components.OrderCard
import com.example.candysales.view.components.ProductCard
import com.example.candysales.view.components.StatCard

@Composable
fun BackupScreen(navController: NavController, backupController: BackupController) {
    val context = LocalContext.current

    var customers by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isBackingUp by remember { mutableStateOf(false) }

    fun readBackup() {
        isLoading = true
        backupController.readBackup(
            onSuccess = { customerResult, productResult, orderResult ->
                customers = customerResult.sortedBy { it.name }
                products = productResult.sortedBy { it.candyType }
                orders = orderResult.sortedByDescending { it.orderDate }
                isLoading = false
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error reading the backup: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun makeBackup() {
        isBackingUp = true
        backupController.backup(
            onSuccess = {
                isBackingUp = false
                Toast.makeText(context, "Backup saved in the phone", Toast.LENGTH_SHORT).show()
                readBackup()
            },
            onError = { error ->
                isBackingUp = false
                Toast.makeText(context, "Error making the backup: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    LaunchedEffect(Unit) {
        readBackup()
    }

    fun customerName(cnpj: String): String? {
        return customers.find { it.cnpj == cnpj }?.name
    }

    Scaffold(
        topBar = { AppTopBar(title = "Backup", onBack = { navController.popBackStack() }) }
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "Firebase to Room", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "The backup copies every customer, product and order from Firebase into " +
                            "the SQLite database of this phone (Room). A new backup replaces the old one.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = { makeBackup() },
                enabled = !isBackingUp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (isBackingUp) "Making the backup..." else "Make backup now")
            }

            if (isLoading || isBackingUp) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Text(text = "Data saved in the backup", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(value = customers.size.toString(), label = "Customers", modifier = Modifier.weight(1f))
                StatCard(value = products.size.toString(), label = "Products", modifier = Modifier.weight(1f))
                StatCard(value = orders.size.toString(), label = "Orders", modifier = Modifier.weight(1f))
            }

            if (!isLoading && customers.isEmpty() && products.isEmpty() && orders.isEmpty()) {
                Text(
                    text = "The backup is empty. Tap \"Make backup now\" to create it.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (customers.isNotEmpty()) {
                Text(
                    text = "Customers",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                for (customer in customers) {
                    CustomerCard(customer = customer)
                }
            }

            if (products.isNotEmpty()) {
                Text(
                    text = "Products",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                for (product in products) {
                    ProductCard(product = product)
                }
            }

            if (orders.isNotEmpty()) {
                Text(
                    text = "Orders",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                for (order in orders) {
                    OrderCard(order = order, customerName = customerName(order.customerCnpj))
                }
            }
        }
    }
}
