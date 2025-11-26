package com.habitweave.jtcndfr.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.habitweave.jtcndfr.data.GoalRepository
import com.habitweave.jtcndfr.data.HabitRepository
import com.habitweave.jtcndfr.ui.screens.FullscreenScreen
import com.habitweave.jtcndfr.ui.screens.HabitDetailScreen
import com.habitweave.jtcndfr.ui.screens.MainTabScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Settings : Screen("settings")
    object HabitDetail : Screen("habit_detail/{habitId}") {
        fun createRoute(habitId: String?) = "habit_detail/$habitId"
    }
    object Fullscreen : Screen("fullscreen")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    habitRepository: HabitRepository,
    goalRepository: GoalRepository,
    preferencesManager: com.habitweave.jtcndfr.utils.PreferencesManager,
    startDestination: String,
    fullscreenLink: String?,
    onThemeChange: (Boolean?) -> Unit,
    currentTheme: Boolean?
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Fullscreen.route) {
            FullscreenScreen(
                link = fullscreenLink ?: "",
                onBackPressed = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            MainTabScreen(
                habitRepository = habitRepository,
                goalRepository = goalRepository,
                preferencesManager = preferencesManager,
                currentTheme = currentTheme,
                onThemeChange = onThemeChange,
                onAddHabit = {
                    navController.navigate(Screen.HabitDetail.createRoute(null))
                },
                onHabitClick = { habitId ->
                    navController.navigate(Screen.HabitDetail.createRoute(habitId))
                }
            )
        }

        composable(Screen.HabitDetail.route) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getString("habitId")
            HabitDetailScreen(
                habitId = habitId,
                habitRepository = habitRepository,
                onBack = {
                    navController.popBackStack()
                },
                onSave = {
                    navController.popBackStack()
                }
            )
        }
    }
}

