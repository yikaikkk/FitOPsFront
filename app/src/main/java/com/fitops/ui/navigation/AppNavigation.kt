package com.fitops.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fitops.ui.screens.analysis.AnalyticsScreen
import com.fitops.ui.screens.auth.LoginScreen
import com.fitops.ui.screens.auth.RegisterScreen
import com.fitops.ui.screens.history.HistoryScreen
import com.fitops.ui.screens.history.WorkoutDetailScreen
import com.fitops.ui.screens.profile.EditProfileScreen
import com.fitops.ui.screens.profile.ProfileScreen
import com.fitops.ui.screens.profile.SettingsScreen
import com.fitops.ui.screens.workout.TrainingScreen

@Composable
fun AppNavigation(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Training.route,
        modifier = modifier
    ) {
        composable(NavRoutes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                }
            )
        }
        composable(NavRoutes.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack(NavRoutes.Profile.route, inclusive = false)
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(NavRoutes.Training.route) {
            TrainingScreen()
        }
        composable(NavRoutes.History.route) {
            HistoryScreen(
                onNavigateToDetail = { workoutId ->
                    navController.navigate(NavRoutes.WorkoutDetail.createRoute(workoutId))
                }
            )
        }
        composable(NavRoutes.Analysis.route) {
            AnalyticsScreen()
        }
        composable(NavRoutes.Profile.route) {
            ProfileScreen(
                onNavigateToEditProfile = {
                    navController.navigate(NavRoutes.EditProfile.route)
                },
                onNavigateToSettings = {
                    navController.navigate(NavRoutes.Settings.route)
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.Login.route)
                }
            )
        }
        composable(NavRoutes.EditProfile.route) {
            EditProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(NavRoutes.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = NavRoutes.WorkoutDetail.route,
            arguments = listOf(
                navArgument("workoutId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val workoutId = backStackEntry.arguments?.getLong("workoutId") ?: 0L
            WorkoutDetailScreen(
                workoutId = workoutId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onDeleteSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}
