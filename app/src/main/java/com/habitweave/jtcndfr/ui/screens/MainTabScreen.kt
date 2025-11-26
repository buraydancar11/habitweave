package com.habitweave.jtcndfr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.habitweave.jtcndfr.data.GoalRepository
import com.habitweave.jtcndfr.data.HabitRepository
import com.habitweave.jtcndfr.utils.PreferencesManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabScreen(
    habitRepository: HabitRepository,
    goalRepository: GoalRepository,
    preferencesManager: PreferencesManager,
    currentTheme: Boolean?,
    onThemeChange: (Boolean?) -> Unit,
    onAddHabit: () -> Unit,
    onHabitClick: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    BackHandler(enabled = true) {
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Star, contentDescription = "Goal") },
                    label = { Text("Goal") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Statistics") },
                    label = { Text("Statistics") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 }
                )
            }
        }
    ) { paddingValues ->
        when (selectedTab) {
            0 -> HomeScreen(
                habitRepository = habitRepository,
                onAddHabit = onAddHabit,
                onHabitClick = onHabitClick,
                onSettingsClick = { selectedTab = 3 },
                modifier = Modifier.padding(paddingValues)
            )
            1 -> GoalScreen(
                goalRepository = goalRepository,
                modifier = Modifier.padding(paddingValues)
            )
            2 -> StatisticsScreen(
                habitRepository = habitRepository,
                modifier = Modifier.padding(paddingValues)
            )
            3 -> SettingsScreen(
                preferencesManager = preferencesManager,
                habitRepository = habitRepository,
                goalRepository = goalRepository,
                currentTheme = currentTheme,
                onThemeChange = onThemeChange,
                onBack = { selectedTab = 0 },
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

