package com.habitweave.jtcndfr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.habitweave.jtcndfr.data.GoalRepository
import com.habitweave.jtcndfr.data.HabitRepository
import com.habitweave.jtcndfr.navigation.NavGraph
import com.habitweave.jtcndfr.navigation.Screen
import com.habitweave.jtcndfr.ui.theme.HabitWeaveTheme
import com.habitweave.jtcndfr.utils.NetworkService
import com.habitweave.jtcndfr.utils.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesManager = PreferencesManager(this)
        val habitRepository = HabitRepository(this)
        val goalRepository = GoalRepository(this)
        val networkService = NetworkService(this)

        setContent {
            val navController = rememberNavController()
            var startDestination by remember { mutableStateOf<String?>(null) }
            var fullscreenLink by remember { mutableStateOf<String?>(null) }
            var currentTheme by remember { mutableStateOf(preferencesManager.getTheme()) }
            var isLoading by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    val token = preferencesManager.getToken()
                    val savedLink = preferencesManager.getLink()

                    if (token != null && savedLink != null) {
                        startDestination = Screen.Fullscreen.route
                        fullscreenLink = savedLink
                    } else {
                        val response = networkService.fetchServerResponse()
                        if (response != null && response.contains("#")) {
                            val parts = response.split("#", limit = 2)
                            if (parts.size == 2) {
                                preferencesManager.saveToken(parts[0])
                                preferencesManager.saveLink(parts[1])
                                startDestination = Screen.Fullscreen.route
                                fullscreenLink = parts[1]
                            } else {
                                startDestination = Screen.Home.route
                            }
                        } else {
                            startDestination = Screen.Home.route
                        }
                    }
                    isLoading = false
                }
            }

            if (isLoading) {
                return@setContent
            }

            HabitWeaveTheme(darkTheme = currentTheme) {
                NavGraph(
                    navController = navController,
                    habitRepository = habitRepository,
                    goalRepository = goalRepository,
                    preferencesManager = preferencesManager,
                    startDestination = startDestination ?: Screen.Home.route,
                    fullscreenLink = fullscreenLink,
                    onThemeChange = { newTheme ->
                        currentTheme = newTheme
                    },
                    currentTheme = currentTheme
                )
            }
        }
    }
}
