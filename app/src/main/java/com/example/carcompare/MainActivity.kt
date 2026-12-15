package com.example.carcompare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carcompare.data.repository.CarRepository
import com.example.carcompare.ui.auth.AuthScreen
import com.example.carcompare.ui.auth.AuthViewModel
import com.example.carcompare.ui.compare.CompareScreen
import com.example.carcompare.ui.compare.CompareViewModel
import com.example.carcompare.ui.detail.DetailScreen
import com.example.carcompare.ui.home.HomeScreen
import com.example.carcompare.ui.theme.CarCompareTheme
import com.example.carcompare.ui.deals.ShowroomPricesScreen
import com.example.carcompare.ui.deals.ShowroomDealsDirectoryScreen
import com.example.carcompare.ui.wishlist.WishlistScreen
import com.example.carcompare.ui.wishlist.WishlistViewModel
import com.example.carcompare.ui.admin.AdminPricesScreen
import com.example.carcompare.ui.alerts.PriceAlertsScreen

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val compareViewModel: CompareViewModel by viewModels()
    private val wishlistViewModel: WishlistViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CarCompareTheme {
                val authUiState by authViewModel.uiState.collectAsState()
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = when {
                        authUiState.userSession?.isAdmin == true -> "admin"
                        authUiState.userSession?.isAuthenticated == true -> "home"
                        else -> "auth"
                    }
                ) {
                    composable("auth") {
                        AuthScreen(
                            viewModel = authViewModel,
                            onAuthSuccess = {
                                navController.navigate(if (authViewModel.uiState.value.userSession?.isAdmin == true) "admin" else "home") {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            userSession = authUiState.userSession,
                            wishlistViewModel = wishlistViewModel,
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("auth") {
                                    popUpTo("home") { inclusive = true }
                                }
                            },
                            onNavigateToDetail = { carId ->
                                compareViewModel.setupComparisonForCar(carId)
                                navController.navigate("detail/$carId")
                            },
                            onNavigateToWishlist = {
                                navController.navigate("wishlist")
                            },
                            onNavigateToDeals = { carId -> navController.navigate("showroom/$carId") },
                            onNavigateToDealsDirectory = { navController.navigate("deals") },
                            onNavigateToAlerts = { navController.navigate("alerts") },
                            onNavigateToAdmin = { navController.navigate("admin") }
                        )
                    }

                    composable(
                        route = "detail/{carId}",
                        arguments = listOf(navArgument("carId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val carId = backStackEntry.arguments?.getInt("carId") ?: 1
                        DetailScreen(
                            carId = carId,
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onNavigateToCompareWith = { primaryId, rivalId ->
                                compareViewModel.setupPair(primaryId, rivalId)
                                navController.navigate("compare")
                            },
                            onNavigateToDeals = { id -> navController.navigate("showroom/$id") }
                        )
                    }

                    composable("wishlist") {
                        WishlistScreen(
                            viewModel = wishlistViewModel,
                            onNavigateToHome = {
                                navController.navigate("home") {
                                    popUpTo("wishlist") { inclusive = true }
                                }
                            },
                            onNavigateToCompare = { carIds ->
                                compareViewModel.setupComparisonForCars(carIds)
                                navController.navigate("compare")
                            },
                            onNavigateToDetail = { carId ->
                                compareViewModel.setupComparisonForCar(carId)
                                navController.navigate("detail/$carId")
                            },
                            onNavigateToDeals = { carId -> navController.navigate("showroom/$carId") },
                            onNavigateToDealsDirectory = { navController.navigate("deals") },
                            userId = authUiState.userSession?.id ?: "guest_local",
                            onNavigateToAlerts = { navController.navigate("alerts") }
                        )
                    }

                    composable("compare") {
                        CompareScreen(
                            viewModel = compareViewModel,
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onNavigateToDeals = { carId -> navController.navigate("showroom/$carId") }
                        )
                    }

                    composable("deals") {
                        ShowroomDealsDirectoryScreen(
                            onBack = { navController.popBackStack() },
                            onSelectCar = { carId -> navController.navigate("showroom/$carId") }
                        )
                    }

                    composable("showroom/{carId}", arguments = listOf(navArgument("carId") { type = NavType.IntType })) { entry ->
                        val car = CarRepository.getCarById(entry.arguments?.getInt("carId") ?: 1)
                        if (car != null) ShowroomPricesScreen(
                            car = car,
                            userId = authUiState.userSession?.id ?: "guest_local",
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("alerts") {
                        PriceAlertsScreen(
                            userId = authUiState.userSession?.id ?: "guest_local",
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("admin") {
                        AdminPricesScreen(
                            onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("auth") { popUpTo("admin") { inclusive = true } }
                            }
                        )
                    }
                }
            }
        }
    }
}
