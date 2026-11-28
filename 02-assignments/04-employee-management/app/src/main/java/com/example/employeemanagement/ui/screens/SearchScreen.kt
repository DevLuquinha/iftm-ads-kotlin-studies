package com.example.employeemanagement.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.ui.components.EmployeeCard
import com.example.employeemanagement.ui.components.SectorSelector
import com.example.employeemanagement.viewmodel.EmployeeViewModel

// The 3 types of search the assignment asks for
enum class SearchType(val label: String) {
    CPF("CPF"),
    NAME("Name"),
    SECTOR("Sector")
}

@Composable
fun SearchScreen(navController: NavController, viewModel: EmployeeViewModel) {
    var searchType by remember { mutableStateOf(SearchType.CPF) }
    var searchText by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("") }

    var results by remember { mutableStateOf<List<Employee>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Clears the old search when the user changes the type of search
    fun changeSearchType(type: SearchType) {
        searchType = type
        searchText = ""
        results = emptyList()
        hasSearched = false
        errorMessage = null
    }

    // Receives the answer of any of the 3 searches
    fun showResults(employees: List<Employee>) {
        results = employees.sortedBy { it.name }
        hasSearched = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Search", style = MaterialTheme.typography.headlineSmall)

        // Type of search
        Row(verticalAlignment = Alignment.CenterVertically) {
            SearchType.entries.forEach { type ->
                RadioButton(
                    selected = searchType == type,
                    onClick = { changeSearchType(type) }
                )
                Text(text = type.label)
            }
        }

        // Sector = pick from the menu / CPF and name = type
        if (searchType == SearchType.SECTOR) {
            SectorSelector(
                selectedSector = sector,
                onSectorSelected = { sector = it },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            OutlinedTextField(
                value = searchText,
                onValueChange = { typed ->
                    searchText = if (searchType == SearchType.CPF) {
                        typed.filter { it.isDigit() }.take(11)
                    } else {
                        typed
                    }
                },
                label = { Text(text = if (searchType == SearchType.CPF) "CPF" else "Name (or part of it)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (searchType == SearchType.CPF) KeyboardType.Number else KeyboardType.Text
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        errorMessage?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                errorMessage = null

                when (searchType) {
                    SearchType.CPF -> {
                        if (searchText.isBlank()) {
                            errorMessage = "Type a CPF to search."
                        } else {
                            // The CPF is unique -> one employee or null
                            viewModel.findByCpf(searchText) { employee ->
                                showResults(listOfNotNull(employee))
                            }
                        }
                    }

                    SearchType.NAME -> {
                        if (searchText.isBlank()) {
                            errorMessage = "Type a name to search."
                        } else {
                            viewModel.findByName(searchText.trim()) { showResults(it) }
                        }
                    }

                    SearchType.SECTOR -> {
                        if (sector.isBlank()) {
                            errorMessage = "Select a sector to search."
                        } else {
                            viewModel.findBySector(sector) { showResults(it) }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Search")
        }

        if (hasSearched && results.isEmpty()) {
            Text(text = "No employee found.")
        }

        if (results.size > 1) {
            Text(text = "${results.size} employees found:")
        }

        // Results (cards without the Edit/Delete buttons)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(results) { employee ->
                EmployeeCard(employee = employee)
            }
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}
