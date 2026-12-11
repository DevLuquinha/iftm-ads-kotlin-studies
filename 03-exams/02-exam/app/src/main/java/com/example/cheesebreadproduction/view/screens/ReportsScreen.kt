package com.example.cheesebreadproduction.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.cheesebreadproduction.utils.ReportUtils
import com.example.cheesebreadproduction.view.components.AppTopBar
import com.example.cheesebreadproduction.view.components.BranchCard
import com.example.cheesebreadproduction.view.components.CheeseBreadCard
import com.example.cheesebreadproduction.view.components.DropdownSelector
import com.example.cheesebreadproduction.view.components.RatingStars
import com.example.cheesebreadproduction.view.components.StatCard
import com.example.cheesebreadproduction.view.components.formatPrice

@Composable
fun ReportsScreen(
    navController: NavController,
    branchController: BranchController,
    cheeseBreadController: CheeseBreadController
) {
    val context = LocalContext.current

    var branches by remember { mutableStateOf<List<Branch>>(emptyList()) }
    var cheeseBreads by remember { mutableStateOf<List<CheeseBread>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedBranchId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        branchController.findAll(
            onSuccess = { branchResult ->
                branches = branchResult.sortedBy { it.cityName }
                cheeseBreadController.findAll(
                    onSuccess = { cheeseBreadResult ->
                        cheeseBreads = cheeseBreadResult
                        isLoading = false
                    },
                    onError = { error ->
                        isLoading = false
                        Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                )
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun branchName(branchId: String): String? {
        return branches.find { it.branchId == branchId }?.cityName
    }

    Scaffold(
        topBar = { AppTopBar(title = "Reports", onBack = { navController.popBackStack() }) }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ReportSection(title = "Items in the database") {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        StatCard(
                            value = branches.size.toString(),
                            label = "Branches",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = cheeseBreads.size.toString(),
                            label = "Cheese breads",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ReportSection(title = "Most expensive cheese bread") {
                    val mostExpensive = ReportUtils.mostExpensive(cheeseBreads)
                    CheeseBreadResult(cheeseBreads = mostExpensive, branchName = ::branchName)
                }

                ReportSection(title = "Ranking by flavor (highest to lowest)") {
                    val sortedByFlavor = ReportUtils.sortedByFlavor(cheeseBreads)
                    if (sortedByFlavor.isEmpty()) {
                        EmptyMessage(text = "No cheese breads registered yet")
                    }
                    sortedByFlavor.forEachIndexed { index, cheeseBread ->
                        FlavorRankingRow(
                            position = index + 1,
                            cheeseBread = cheeseBread,
                            branchName = branchName(cheeseBread.branchId)
                        )
                    }
                }

                ReportSection(title = "Average price of a branch") {
                    DropdownSelector(
                        label = "Branch",
                        options = branches,
                        selectedOption = branches.find { it.branchId == selectedBranchId },
                        optionLabel = { branch -> "${branch.cityName} (${branch.branchId})" },
                        onOptionSelected = { branch -> selectedBranchId = branch.branchId },
                        enabled = branches.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val branchId = selectedBranchId
                    if (branches.isEmpty()) {
                        EmptyMessage(text = "No branches registered yet")
                    } else if (branchId == null) {
                        EmptyMessage(text = "Select a branch to see the average price")
                    } else {
                        val averagePrice = ReportUtils.averagePriceOfBranch(cheeseBreads, branchId)
                        if (averagePrice == null) {
                            EmptyMessage(text = "This branch has no cheese breads")
                        } else {
                            val count = cheeseBreads.count { it.branchId == branchId }
                            val cheeseBreadWord = if (count == 1) "cheese bread" else "cheese breads"
                            StatCard(
                                value = formatPrice(averagePrice),
                                label = "Average of $count $cheeseBreadWord in ${branchName(branchId)}",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                ReportSection(title = "Most aromatic cheese bread") {
                    val mostAromatic = ReportUtils.mostAromatic(cheeseBreads)
                    CheeseBreadResult(cheeseBreads = mostAromatic, branchName = ::branchName)
                }

                ReportSection(title = "Branch with the most cheese breads with poor appearance (1 or 2)") {
                    val poorBranches = ReportUtils.branchesWithMostPoorAppearance(cheeseBreads, branches)
                    if (poorBranches.isEmpty()) {
                        EmptyMessage(text = "No cheese bread has an appearance rating of 1 or 2")
                    } else {
                        val poorCount = cheeseBreads.count {
                            it.branchId == poorBranches.first().branchId && it.appearance <= 2
                        }
                        val cheeseBreadWord = if (poorCount == 1) "cheese bread" else "cheese breads"
                        if (poorBranches.size > 1) {
                            TieMessage(text = "Tie: ${poorBranches.size} branches with $poorCount $cheeseBreadWord each")
                        } else {
                            TieMessage(text = "$poorCount $cheeseBreadWord with poor appearance")
                        }
                        poorBranches.forEach { branch ->
                            BranchCard(branch = branch)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CheeseBreadResult(cheeseBreads: List<CheeseBread>, branchName: (String) -> String?) {
    if (cheeseBreads.isEmpty()) {
        EmptyMessage(text = "No cheese breads registered yet")
        return
    }
    if (cheeseBreads.size > 1) {
        TieMessage(text = "Tie between ${cheeseBreads.size} cheese breads")
    }
    cheeseBreads.forEach { cheeseBread ->
        CheeseBreadCard(cheeseBread = cheeseBread, branchName = branchName(cheeseBread.branchId))
    }
}

@Composable
private fun FlavorRankingRow(position: Int, cheeseBread: CheeseBread, branchName: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$position.",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(36.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = cheeseBread.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${cheeseBread.type}  •  ${branchName ?: cheeseBread.branchId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RatingStars(rating = cheeseBread.flavor)
    }
}

@Composable
private fun TieMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.tertiary
    )
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
