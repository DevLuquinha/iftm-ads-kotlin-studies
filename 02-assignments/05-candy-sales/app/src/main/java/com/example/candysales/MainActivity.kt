package com.example.candysales

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.example.candysales.controller.BackupController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.controller.ProductController
import com.example.candysales.model.room.BackupDatabase
import com.example.candysales.view.navigation.AppNavigation
import com.example.candysales.view.theme.CandySalesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = Room.databaseBuilder(
            applicationContext,
            BackupDatabase::class.java,
            BackupDatabase.DB_NAME
        ).build()

        val customerController = CustomerController()
        val productController = ProductController()
        val orderController = OrderController()
        val backupController = BackupController(
            database.backupDao(),
            customerController,
            productController,
            orderController
        )

        setContent {
            CandySalesTheme {
                AppNavigation(
                    customerController = customerController,
                    productController = productController,
                    orderController = orderController,
                    backupController = backupController
                )
            }
        }
    }
}
