package com.example.rescuerafael.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rescuerafael.ui.screens.CatalogScreen
import com.example.rescuerafael.ui.screens.CreateReportScreen
import com.example.rescuerafael.ui.screens.FavoritesScreen
import com.example.rescuerafael.ui.screens.HomeScreen
import com.example.rescuerafael.ui.screens.LoginScreen
import com.example.rescuerafael.ui.screens.MyReportsScreen
import com.example.rescuerafael.ui.screens.NearbyPetsScreen
import com.example.rescuerafael.ui.screens.PetDetailScreen
import com.example.rescuerafael.ui.screens.ReportDetailScreen
import com.example.rescuerafael.ui.screens.SplashScreen
import com.example.rescuerafael.ui.viewmodel.PetViewModel

@Composable
fun AppNavigation(viewModel: PetViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavRoutes = listOf("home", "catalog", "favorites", "my_reports")

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") },
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Pets, contentDescription = "Catálogo") },
                        label = { Text("Catálogo") },
                        selected = currentRoute == "catalog",
                        onClick = {
                            navController.navigate("catalog") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
                        label = { Text("Favoritos") },
                        selected = currentRoute == "favorites",
                        onClick = {
                            navController.navigate("favorites") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Assignment, contentDescription = "Mis Reportes") },
                        label = { Text("Reportes") },
                        selected = currentRoute == "my_reports",
                        onClick = {
                            navController.navigate("my_reports") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("splash") {
                SplashScreen(
                    onTimeout = {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToCatalog = { navController.navigate("catalog") },
                    onNavigateToReport = { navController.navigate("create_report") },
                    onNavigateToNearby = { navController.navigate("nearby") },
                    onNavigateToFavorites = { navController.navigate("favorites") },
                    onNavigateToMyReports = { navController.navigate("my_reports") },
                    onNavigateToDetail = { petId -> navController.navigate("pet_detail/$petId") },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            composable("catalog") {
                CatalogScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onPetClick = { petId -> navController.navigate("pet_detail/$petId") }
                )
            }

            composable(
                route = "pet_detail/{petId}",
                arguments = listOf(navArgument("petId") { type = NavType.IntType })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getInt("petId") ?: -1
                PetDetailScreen(
                    petId = petId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("favorites") {
                FavoritesScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onPetClick = { petId -> navController.navigate("pet_detail/$petId") }
                )
            }

            composable("nearby") {
                NearbyPetsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onPetClick = { petId -> navController.navigate("pet_detail/$petId") }
                )
            }

            composable("create_report") {
                CreateReportScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onReportCreatedSuccess = {
                        navController.navigate("my_reports") {
                            popUpTo("create_report") { inclusive = true }
                        }
                    }
                )
            }

            composable("my_reports") {
                MyReportsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onReportClick = { reportId -> navController.navigate("report_detail/$reportId") }
                )
            }

            composable(
                route = "report_detail/{reportId}",
                arguments = listOf(navArgument("reportId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reportId = backStackEntry.arguments?.getInt("reportId") ?: -1
                ReportDetailScreen(
                    reportId = reportId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}