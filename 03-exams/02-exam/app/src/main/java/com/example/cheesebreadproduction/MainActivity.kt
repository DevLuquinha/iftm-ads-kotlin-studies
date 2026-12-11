package com.example.cheesebreadproduction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cheesebreadproduction.controller.BranchController
import com.example.cheesebreadproduction.controller.CheeseBreadController
import com.example.cheesebreadproduction.view.navigation.AppNavigation
import com.example.cheesebreadproduction.view.theme.CheeseBreadProductionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val branchController = BranchController()
        val cheeseBreadController = CheeseBreadController()

        setContent {
            CheeseBreadProductionTheme {
                AppNavigation(
                    branchController = branchController,
                    cheeseBreadController = cheeseBreadController
                )
            }
        }
    }
}
