package com.example.candysales.view.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.candysales.controller.BackupController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.controller.ProductController
import com.example.candysales.view.screens.BackupScreen
import com.example.candysales.view.screens.CustomerFormScreen
import com.example.candysales.view.screens.CustomerListScreen
import com.example.candysales.view.screens.HomeScreen
import com.example.candysales.view.screens.OrderFormScreen
import com.example.candysales.view.screens.OrderListScreen
import com.example.candysales.view.screens.ProductFormScreen
import com.example.candysales.view.screens.ProductListScreen
import com.example.candysales.view.screens.ReportsScreen

object Routes {
    const val HOME = "home"
    const val CUSTOMER_LIST = "customer_list"
    const val CUSTOMER_FORM = "customer_form"
    const val PRODUCT_LIST = "product_list"
    const val PRODUCT_FORM = "product_form"
    const val ORDER_LIST = "order_list"
    const val ORDER_FORM = "order_form"
    const val REPORTS = "reports"
    const val BACKUP = "backup"
}

@Composable
fun AppNavigation(
    customerController: CustomerController,
    productController: ProductController,
    orderController: OrderController,
    backupController: BackupController
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                navController = navController,
                customerController = customerController,
                productController = productController,
                orderController = orderController
            )
        }

        composable(Routes.CUSTOMER_LIST) {
            CustomerListScreen(
                navController = navController,
                customerController = customerController,
                orderController = orderController
            )
        }
        composable(Routes.CUSTOMER_FORM) {
            CustomerFormScreen(navController = navController, customerController = customerController)
        }
        composable(Routes.PRODUCT_LIST) {
            ProductListScreen(navController = navController, productController = productController)
        }
        composable(Routes.PRODUCT_FORM) {
            ProductFormScreen(navController = navController, productController = productController)
        }
        composable(Routes.ORDER_LIST) {
            OrderListScreen(
                navController = navController,
                orderController = orderController,
                customerController = customerController
            )
        }
        composable(Routes.ORDER_FORM) {
            OrderFormScreen(
                navController = navController,
                orderController = orderController,
                customerController = customerController,
                productController = productController
            )
        }
        composable(Routes.REPORTS) {
            ReportsScreen(
                navController = navController,
                customerController = customerController,
                orderController = orderController
            )
        }
        composable(Routes.BACKUP) {
            BackupScreen(navController = navController, backupController = backupController)
        }
    }
}
