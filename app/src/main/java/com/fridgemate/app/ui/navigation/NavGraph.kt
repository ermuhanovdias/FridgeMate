package com.fridgemate.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fridgemate.app.ui.viewmodel.RecipeViewModel
import com.fridgemate.app.ui.screens.FavoritesScreen
import com.fridgemate.app.ui.screens.HomeScreen
import com.fridgemate.app.ui.screens.LoginScreen
import com.fridgemate.app.ui.screens.ProfileScreen
import com.fridgemate.app.ui.screens.RandomRecipeScreen
import com.fridgemate.app.ui.screens.RecipeDetailScreen
import com.fridgemate.app.ui.screens.RegisterScreen
import com.fridgemate.app.ui.screens.SearchScreen
import com.fridgemate.app.ui.screens.ShoppingListScreen
import com.fridgemate.app.ui.screens.SplashScreen

// Top-level routes
private const val ROUTE_SPLASH = "splash"
private const val ROUTE_LOGIN = "login"
private const val ROUTE_REGISTER = "register"
private const val ROUTE_MAIN = "main"
private const val ROUTE_RECIPE_DETAIL = "recipe_detail/{recipeId}"
private const val ROUTE_RANDOM = "random"

fun navToRecipeDetail(recipeId: String) = "recipe_detail/$recipeId"

@Composable
fun FridgeMateNavGraph(
    navController: NavHostController,
    pendingRecipeId: String? = null
) {
    val recipeIdFromNotification = pendingRecipeId?.trim().orEmpty()

    fun openPendingRecipe() {
        if (recipeIdFromNotification.isNotEmpty()) {
            navController.navigate(navToRecipeDetail(recipeIdFromNotification)) {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH
    ) {
        // Splash
        composable(ROUTE_SPLASH) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                    }
                    openPendingRecipe()
                },
                onNavigateToLogin = {
                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                    }
                    openPendingRecipe()
                }
            )
        }

        // Login
        composable(ROUTE_LOGIN) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(ROUTE_REGISTER)
                }
            )
        }

        // Register
        composable(ROUTE_REGISTER) {
            RegisterScreen(
                onNavigateToHome = {
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(ROUTE_REGISTER) { inclusive = true }
                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Main app with bottom nav
        composable(ROUTE_MAIN) {
            MainApp(
                onRecipeClick = { recipeId ->
                    navController.navigate(navToRecipeDetail(recipeId))
                },
                onSignOut = {
                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(ROUTE_MAIN) { inclusive = true }
                    }
                }
            )
        }

        // Recipe detail (accessible from any tab)
        composable(ROUTE_RECIPE_DETAIL) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
            RecipeDetailScreen(
                recipeId = recipeId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MainApp(
    onRecipeClick: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val sharedRecipeViewModel: RecipeViewModel = viewModel()

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = bottomNavController)
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavItem.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home) {
                HomeScreen(
                    viewModel = sharedRecipeViewModel,
                    onRecipeClick = onRecipeClick,
                    onSearchClick = {
                        bottomNavController.navigate(BottomNavItem.Search) {
                            launchSingleTop = true
                        }
                    },
                    onRandomClick = {
                        bottomNavController.navigate(ROUTE_RANDOM) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(BottomNavItem.Search) {
                SearchScreen(
                    viewModel = sharedRecipeViewModel,
                    onRecipeClick = onRecipeClick,
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }

            composable(BottomNavItem.Favorites) {
                FavoritesScreen(onRecipeClick = onRecipeClick)
            }

            composable(BottomNavItem.Shopping) {
                ShoppingListScreen()
            }

            composable(BottomNavItem.Profile) {
                ProfileScreen(onSignOut = onSignOut)
            }

            composable(ROUTE_RANDOM) {
                RandomRecipeScreen(
                    viewModel = sharedRecipeViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onRecipeClick = onRecipeClick
                )
            }
        }
    }
}
