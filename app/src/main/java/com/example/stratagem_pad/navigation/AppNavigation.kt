package com.example.stratagem_pad.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stratagem_pad.screens.StratagemPadScreen

object Routes {
    const val STRATAGEM_PAD = "stratagem_pad"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.STRATAGEM_PAD
    ) {
        composable(route = Routes.STRATAGEM_PAD) {
            StratagemPadScreen()
        }
    }
}