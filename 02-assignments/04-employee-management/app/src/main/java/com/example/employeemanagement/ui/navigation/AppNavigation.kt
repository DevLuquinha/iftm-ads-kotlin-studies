package com.example.employeemanagement.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.employeemanagement.ui.screens.EmployeeFormScreen
import com.example.employeemanagement.ui.screens.EmployeeListScreen
import com.example.employeemanagement.ui.screens.HomeScreen
import com.example.employeemanagement.ui.screens.SearchScreen
import com.example.employeemanagement.viewmodel.EmployeeViewModel

// Names of the routes (screens) of the app
object Routes {
    const val HOME = "home"
    const val EMPLOYEE_FORM = "employee_form"
    const val EMPLOYEE_LIST = "employee_list"
    const val SEARCH = "search"
}

@Composable
fun AppNavigation(viewModel: EmployeeViewModel, modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.EMPLOYEE_FORM) {
            EmployeeFormScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.EMPLOYEE_LIST) {
            EmployeeListScreen(navController = navController, viewModel = viewModel)
        }
        composable(Routes.SEARCH) {
            SearchScreen(navController = navController, viewModel = viewModel)
        }
    }
}
