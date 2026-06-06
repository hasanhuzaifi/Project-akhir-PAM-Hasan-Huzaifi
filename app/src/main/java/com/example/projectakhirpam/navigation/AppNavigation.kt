package com.example.projectakhirpam.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.ui.auth.AuthScreen
import com.example.projectakhirpam.ui.detail.DetailScreen
import com.example.projectakhirpam.ui.form.FormScreen
import com.example.projectakhirpam.ui.home.HomeScreen
import com.example.projectakhirpam.ui.home.HomeViewModel
import com.example.projectakhirpam.ui.profile.ProfileScreen
import com.example.projectakhirpam.ui.theme.seeder.SeederScreen

object Routes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val DETAIL = "detail/{wishlistId}"
    const val FORM_ADD = "form/add"
    const val FORM_EDIT = "form/edit/{wishlistId}"
    const val PROFILE = "profile"
    const val SEEDER = "seeder"

    fun detail(id: String) = "detail/$id"
    fun formEdit(id: String) = "form/edit/$id"
}

@Composable
fun AppNavigation(repository: WishlistRepository) {
    val navController = rememberNavController()
    val startDestination = if (repository.isLoggedIn()) Routes.HOME else Routes.AUTH

    // HomeViewModel dibuat satu kali di sini agar bisa di-refresh dari mana saja
    val homeViewModel = remember { HomeViewModel(repository) }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.AUTH) {
            AuthScreen(
                repository = repository,
                onLoginSuccess = {
                    homeViewModel.loadWishlists()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                repository = repository,
                viewModel = homeViewModel,
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onAddClick = { navController.navigate(Routes.FORM_ADD) },
                onProfileClick = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("wishlistId") { type = NavType.StringType })
        ) { backStackEntry ->
            val wishlistId = backStackEntry.arguments?.getString("wishlistId") ?: ""
            DetailScreen(
                wishlistId = wishlistId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.formEdit(id)) },
                onDeleted = {
                    homeViewModel.loadWishlists()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }

        composable(Routes.FORM_ADD) {
            FormScreen(
                wishlistId = null,
                repository = repository,
                onBack = { navController.popBackStack() },
                onSaved = {
                    homeViewModel.loadWishlists()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.FORM_EDIT,
            arguments = listOf(navArgument("wishlistId") { type = NavType.StringType })
        ) { backStackEntry ->
            val wishlistId = backStackEntry.arguments?.getString("wishlistId") ?: ""
            FormScreen(
                wishlistId = wishlistId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onSaved = {
                    homeViewModel.loadWishlists()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onSeederClick = { navController.navigate(Routes.SEEDER) },
                onLogout = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SEEDER) {
            SeederScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}