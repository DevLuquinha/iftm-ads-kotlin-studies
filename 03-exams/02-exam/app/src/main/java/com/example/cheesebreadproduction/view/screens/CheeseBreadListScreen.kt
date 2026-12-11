package com.example.cheesebreadproduction.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.controller.CheeseBreadController
import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.CheeseBread
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.components.CheeseBreadCard
import com.example.cheesebreadproduction.view.navigation.Routes
import com.example.cheesebreadproduction.view.navigation.SelectedCheeseBread

@Composable
fun CheeseBreadListScreen(
    navController: NavController,
    cheeseBreadController: CheeseBreadController,
    branchController: BranchController
) {
    val context = LocalContext.current

    var cheeseBreads by remember { mutableStateOf<List<CheeseBread>>(emptyList()) }
    var branches by remember { mutableStateOf<List<Branch>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var cheeseBreadToDelete by remember { mutableStateOf<CheeseBread?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    fun showError(error: Exception) {
        isLoading = false
        Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
    }

    fun loadData() {
        branchController.findAll(
            onSuccess = { branchResult ->
                branches = branchResult
                cheeseBreadController.findAll(
                    onSuccess = { cheeseBreadResult ->
                        cheeseBreads = cheeseBreadResult.sortedBy { it.name }
                        isLoading = false
                    },
                    onError = { error -> showError(error) }
                )
            },
            onError = { error -> showError(error) }
        )
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    Scaffold(
        topBar = { AppTopBar(title = "Cheese breads", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    SelectedCheeseBread.cheeseBread = null
                    navController.navigate(Routes.CHEESE_BREAD_FORM)
                }
            ) {
                Text(text = "Add cheese bread")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator()

                cheeseBreads.isEmpty() -> Text(
                    text = "No cheese breads registered yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cheeseBreads) { cheeseBread ->
                        CheeseBreadCard(
                            cheeseBread = cheeseBread,
                            branchName = branches.find { it.branchId == cheeseBread.branchId }?.cityName,
                            onEdit = {
                                SelectedCheeseBread.cheeseBread = cheeseBread
                                navController.navigate(Routes.CHEESE_BREAD_FORM)
                            },
                            onDelete = { cheeseBreadToDelete = cheeseBread }
                        )
                    }
                }
            }
        }
    }

    cheeseBreadToDelete?.let { cheeseBread ->
        AlertDialog(
            onDismissRequest = { if (!isDeleting) cheeseBreadToDelete = null },
            title = { Text(text = "Delete cheese bread") },
            text = { Text(text = "Do you really want to delete ${cheeseBread.name}?") },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        cheeseBreadController.delete(
                            cheeseBread.cheeseBreadId,
                            onSuccess = {
                                isDeleting = false
                                cheeseBreadToDelete = null
                                Toast.makeText(context, "Cheese bread deleted", Toast.LENGTH_SHORT).show()
                                loadData()
                            },
                            onError = { error ->
                                isDeleting = false
                                cheeseBreadToDelete = null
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
                TextButton(enabled = !isDeleting, onClick = { cheeseBreadToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
