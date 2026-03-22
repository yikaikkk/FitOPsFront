package com.fitops.ui.navigation

sealed class NavRoutes(val route: String) {
    object Login : NavRoutes("login")
    object Register : NavRoutes("register")
    object Training : NavRoutes("training")
    object History : NavRoutes("history")
    object Analysis : NavRoutes("analysis")
    object Profile : NavRoutes("profile")
    object EditProfile : NavRoutes("edit_profile")
    object Settings : NavRoutes("settings")
    object WorkoutDetail : NavRoutes("workout_detail/{workoutId}") {
        fun createRoute(workoutId: Long) = "workout_detail/$workoutId"
    }
}
