package com.example.tiffconverter.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tiffconverter.ui.convert.ConvertScreen
import com.example.tiffconverter.ui.settings.SettingsScreen

private const val ROUTE_CONVERT = "convert"
private const val ROUTE_SETTINGS = "settings"

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ROUTE_CONVERT) {
        composable(ROUTE_CONVERT) {
            ConvertScreen(
                onNavigateToSettings = { navController.navigate(ROUTE_SETTINGS) },
            )
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
