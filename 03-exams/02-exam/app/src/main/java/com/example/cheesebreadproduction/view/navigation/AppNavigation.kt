package com.example.cheesebreadproduction.view.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.controller.CheeseBreadController
import com.example.cheesebreadproduction.view.screens.BranchFormScreen
import com.example.cheesebreadproduction.view.screens.BranchListScreen
import com.example.cheesebreadproduction.view.screens.CheeseBreadFormScreen
import com.example.cheesebreadproduction.view.screens.CheeseBreadListScreen
import com.example.cheesebreadproduction.view.screens.HomeScreen
import com.example.cheesebreadproduction.view.screens.ReportsScreen

object Routes {
    const val HOME = "home"
    const val BRANCH_LIST = "branch_list"
    const val BRANCH_FORM = "branch_form"
    const val CHEESE_BREAD_LIST = "cheese_bread_list"
    const val CHEESE_BREAD_FORM = "cheese_bread_form"
    const val REPORTS = "reports"
}

@Composable
fun AppNavigation(branchController: BranchController, cheeseBreadController: CheeseBreadController) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                navController = navController,
                branchController = branchController,
                cheeseBreadController = cheeseBreadController
            )
        }

        composable(Routes.BRANCH_LIST) {
            BranchListScreen(
                navController = navController,
                branchController = branchController,
                cheeseBreadController = cheeseBreadController
            )
        }
        composable(Routes.BRANCH_FORM) {
            BranchFormScreen(navController = navController, branchController = branchController)
        }
        composable(Routes.CHEESE_BREAD_LIST) {
            CheeseBreadListScreen(
                navController = navController,
                cheeseBreadController = cheeseBreadController,
                branchController = branchController
            )
        }
        composable(Routes.CHEESE_BREAD_FORM) {
            CheeseBreadFormScreen(
                navController = navController,
                cheeseBreadController = cheeseBreadController,
                branchController = branchController
            )
        }
        composable(Routes.REPORTS) {
            ReportsScreen(
                navController = navController,
                branchController = branchController,
                cheeseBreadController = cheeseBreadController
            )
        }
    }
}
