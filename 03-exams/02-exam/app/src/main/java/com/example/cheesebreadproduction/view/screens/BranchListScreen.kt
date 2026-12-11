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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.components.BranchCard
import com.example.cheesebreadproduction.view.navigation.Routes
import com.example.cheesebreadproduction.view.navigation.SelectedBranch

@Composable
fun BranchListScreen(
    navController: NavController,
    branchController: BranchController,
    cheeseBreadController: CheeseBreadController
) {
    val context = LocalContext.current

    var branches by remember { mutableStateOf<List<Branch>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var branchToDelete by remember { mutableStateOf<Branch?>(null) }
    var cheeseBreadCountToDelete by remember { mutableIntStateOf(0) }
    var isDeleting by remember { mutableStateOf(false) }

    fun loadBranches() {
        branchController.findAll(
            onSuccess = { result ->
                branches = result.sortedBy { it.cityName }
                isLoading = false
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading branches: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    LaunchedEffect(Unit) {
        loadBranches()
    }

    Scaffold(
        topBar = { AppTopBar(title = "Branches", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    SelectedBranch.branch = null
                    navController.navigate(Routes.BRANCH_FORM)
                }
            ) {
                Text(text = "Add branch")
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

                branches.isEmpty() -> Text(
                    text = "No branches registered yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(branches) { branch ->
                        BranchCard(
                            branch = branch,
                            onEdit = {
                                SelectedBranch.branch = branch
                                navController.navigate(Routes.BRANCH_FORM)
                            },
                            onDelete = {
                                cheeseBreadController.findByBranch(
                                    branch.branchId,
                                    onSuccess = { cheeseBreads ->
                                        cheeseBreadCountToDelete = cheeseBreads.size
                                        branchToDelete = branch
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

    branchToDelete?.let { branch ->
        val cheeseBreadWord = if (cheeseBreadCountToDelete == 1) "cheese bread" else "cheese breads"
        val message = if (cheeseBreadCountToDelete > 0) {
            "The branch of ${branch.cityName} has $cheeseBreadCountToDelete $cheeseBreadWord. " +
                "They will be deleted too."
        } else {
            "Do you really want to delete the branch of ${branch.cityName}?"
        }

        AlertDialog(
            onDismissRequest = { if (!isDeleting) branchToDelete = null },
            title = { Text(text = "Delete branch") },
            text = { Text(text = message) },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        isDeleting = true
                        branchController.delete(
                            branch.branchId,
                            onSuccess = {
                                isDeleting = false
                                branchToDelete = null
                                Toast.makeText(context, "Branch deleted", Toast.LENGTH_SHORT).show()
                                loadBranches()
                            },
                            onError = { error ->
                                isDeleting = false
                                branchToDelete = null
                                Toast.makeText(context, "Error deleting: ${error.message}", Toast.LENGTH_LONG).show()
                                loadBranches()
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
                TextButton(enabled = !isDeleting, onClick = { branchToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
