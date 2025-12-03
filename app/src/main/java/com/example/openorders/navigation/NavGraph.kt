package com.example.openorders.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.openorders.data.model.ProductDetails
import com.example.openorders.presentation.screen.ProductDetailsFormScreen
import com.example.openorders.presentation.screen.ProductSearchScreen
import com.example.openorders.presentation.screen.SuccessAnimationScreen
import com.google.gson.Gson
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val route: String) {
    object ProductSearch : Screen("product_search")
    object ProductDetailsForm : Screen("product_details_form/{productJson}") {
        fun createRoute(productDetails: ProductDetails): String {
            val json = Gson().toJson(productDetails)
            val encodedJson = URLEncoder.encode(json, StandardCharsets.UTF_8.toString())
            return "product_details_form/$encodedJson"
        }
    }
    object SuccessAnimation : Screen("success_animation")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.ProductSearch.route
    ) {
        composable(Screen.ProductSearch.route) {
            ProductSearchScreen(
                onNavigateToForm = { productDetails ->
                    val route = Screen.ProductDetailsForm.createRoute(productDetails)
                    navController.navigate(route)
                }
            )
        }
        
        composable(
            route = "product_details_form/{productJson}",
            arguments = listOf(
                navArgument("productJson") { type = NavType.StringType }
            )
                ) { backStackEntry ->
                    val productJson = backStackEntry.arguments?.getString("productJson")
                    val decodedJson = java.net.URLDecoder.decode(productJson, StandardCharsets.UTF_8.toString())
                    val productDetails = Gson().fromJson(decodedJson, ProductDetails::class.java)
            
            ProductDetailsFormScreen(
                initialProduct = productDetails,
                onSubmit = { product ->
                    navController.navigate(Screen.SuccessAnimation.route) {
                        popUpTo(Screen.ProductSearch.route) { inclusive = false }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.SuccessAnimation.route) {
            SuccessAnimationScreen(
                onComplete = {
                    navController.navigate(Screen.ProductSearch.route) {
                        popUpTo(Screen.ProductSearch.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

