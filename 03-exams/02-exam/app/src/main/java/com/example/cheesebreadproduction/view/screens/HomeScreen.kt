package com.example.cheesebreadproduction.view.screens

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
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.controller.CheeseBreadController
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.components.StatCard
import com.example.cheesebreadproduction.view.navigation.Routes

@Composable
fun HomeScreen(
    navController: NavController,
    branchController: BranchController,
    cheeseBreadController: CheeseBreadController
) {
    val context = LocalContext.current

    var branchCount by remember { mutableStateOf<Int?>(null) }
    var cheeseBreadCount by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        branchController.findAll(
            onSuccess = { branches -> branchCount = branches.size },
            onError = { error ->
                Toast.makeText(context, "Error loading branches: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        cheeseBreadController.findAll(
            onSuccess = { cheeseBreads -> cheeseBreadCount = cheeseBreads.size },
            onError = { error ->
                Toast.makeText(context, "Error loading cheese breads: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Cheese Bread Production") }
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
                    Text(text = "Tradição de Minas Gerais", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Production control of the cheese breads of every branch",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text(text = "In the database", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    value = branchCount?.toString() ?: "...",
                    label = "Branches",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = cheeseBreadCount?.toString() ?: "...",
                    label = "Cheese breads",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(text = "Menu", style = MaterialTheme.typography.titleMedium)
            HomeMenuItem(
                title = "Branches",
                description = "Register, edit and delete the production branches",
                onClick = { navController.navigate(Routes.BRANCH_LIST) }
            )
            HomeMenuItem(
                title = "Cheese breads",
                description = "Register the cheese breads with their ratings and prices",
                onClick = { navController.navigate(Routes.CHEESE_BREAD_LIST) }
            )
            HomeMenuItem(
                title = "Reports",
                description = "Most expensive, best flavor, average price and more",
                onClick = { navController.navigate(Routes.REPORTS) }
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
