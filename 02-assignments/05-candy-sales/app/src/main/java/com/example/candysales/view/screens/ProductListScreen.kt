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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.ProductController
import com.example.candysales.model.firestore.Product
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.ProductCard
import com.example.candysales.view.navigation.Routes
import com.example.candysales.view.navigation.SelectedProduct

@Composable
fun ProductListScreen(navController: NavController, productController: ProductController) {
    val context = LocalContext.current

    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchCandyId by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<List<Product>?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    fun loadProducts() {
        productController.findAll(
            onSuccess = { result ->
                products = result.sortedBy { it.candyType }
                isLoading = false
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading products: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun search() {
        if (searchCandyId.isBlank()) {
            Toast.makeText(context, "Type the candy ID", Toast.LENGTH_SHORT).show()
            return
        }

        productController.findByCandyId(
            searchCandyId.trim(),
            onSuccess = { product ->
                searchResult = if (product == null) listOf() else listOf(product)
            },
            onError = { error ->
                Toast.makeText(context, "Error searching: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    LaunchedEffect(Unit) {
        loadProducts()
    }

    val shownProducts = searchResult ?: products

    Scaffold(
        topBar = { AppTopBar(title = "Products", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    SelectedProduct.product = null
                    navController.navigate(Routes.PRODUCT_FORM)
                }
            ) {
                Text(text = "Add product")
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
                    value = searchCandyId,
                    onValueChange = { searchCandyId = it },
                    label = { Text(text = "Search by candy ID") },
                    singleLine = true,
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
                        searchCandyId = ""
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(text = "Show all products")
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> CircularProgressIndicator()

                    shownProducts.isEmpty() -> Text(
                        text = if (searchResult != null) {
                            "No product found with this candy ID"
                        } else {
                            "No products registered yet"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(shownProducts) { product ->
                            ProductCard(
                                product = product,
                                onEdit = {
                                    SelectedProduct.product = product
                                    navController.navigate(Routes.PRODUCT_FORM)
                                },
                                onDelete = { productToDelete = product }
                            )
                        }
                    }
                }
            }
        }
    }

    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { if (!isDeleting) productToDelete = null },
            title = { Text(text = "Delete product") },
            text = { Text(text = "Do you really want to delete the product ${product.candyId} (${product.candyType})?") },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        productController.delete(
                            product.candyId,
                            onSuccess = {
                                isDeleting = false
                                productToDelete = null
                                searchResult = null
                                Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                                loadProducts()
                            },
                            onError = { error ->
                                isDeleting = false
                                productToDelete = null
                                Toast.makeText(context, error.message ?: "Could not delete", Toast.LENGTH_LONG).show()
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
                TextButton(enabled = !isDeleting, onClick = { productToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
