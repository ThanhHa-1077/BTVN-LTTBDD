package com.example.uthtodo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.uthtodo.model.AuthType
import com.example.uthtodo.model.TodoAppState
import com.example.uthtodo.screens.MainScreen
import com.example.uthtodo.screens.ProfileScreen
import com.example.uthtodo.screens.WelcomeScreen

object AppRoutes {
    const val WELCOME = "welcome"
    const val MAIN = "main"
    const val PROFILE = "profile"
}

object AppNavigator {
    fun goToMain(navController: NavHostController) {
        navController.navigate(AppRoutes.MAIN) {
            popUpTo(AppRoutes.WELCOME) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun goToWelcome(navController: NavHostController) {
        val startId = navController.graph.startDestinationId
        navController.navigate(AppRoutes.WELCOME) {
            popUpTo(startId) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun goToProfile(navController: NavHostController) {
        navController.navigate(AppRoutes.PROFILE) {
            launchSingleTop = true
        }
    }

    fun goBack(navController: NavHostController) {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    appState: TodoAppState = remember { TodoAppState() }
) {
    val startDestination = if (appState.authType != AuthType.NONE) {
        AppRoutes.MAIN
    } else {
        AppRoutes.WELCOME
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppRoutes.WELCOME) {
            WelcomeScreen(
                onGoogleLogin = {
                    appState.loginWithGoogle()
                    AppNavigator.goToMain(navController)
                },
                onGuestLogin = {
                    appState.loginAsGuest()
                    AppNavigator.goToMain(navController)
                }
            )
        }

        composable(AppRoutes.MAIN) {
            MainScreen(
                appState = appState,
                onOpenProfile = { AppNavigator.goToProfile(navController) },
                onLogout = {
                    appState.logout()
                    AppNavigator.goToWelcome(navController)
                }
            )
        }

        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                appState = appState,
                onBackToSettings = {
                    AppNavigator.goBack(navController)
                },
                onLogout = {
                    appState.logout()
                    AppNavigator.goToWelcome(navController)
                }
            )
        }
    }
}