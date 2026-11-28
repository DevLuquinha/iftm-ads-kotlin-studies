package com.example.employeemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.employeemanagement.repository.BackupRepository
import com.example.employeemanagement.repository.EmployeeRepository
import com.example.employeemanagement.ui.navigation.AppNavigation
import com.example.employeemanagement.ui.theme.EmployeeManagementTheme
import com.example.employeemanagement.viewmodel.EmployeeViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: EmployeeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Firestore (main database) and the backup file, each one with its repository
        val database = Firebase.firestore
        val employeeRepository = EmployeeRepository(database)
        val backupRepository = BackupRepository(applicationContext)
        viewModel = EmployeeViewModel(employeeRepository, backupRepository)

        setContent {
            EmployeeManagementTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
