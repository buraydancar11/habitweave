package com.habitweave.jtcndfr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitweave.jtcndfr.data.HabitRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(habitRepository: HabitRepository, modifier: Modifier = Modifier) {
    val habits = habitRepository.getAllHabits()
    val totalHabits = habits.size
    val totalStreak = habits.sumOf { it.streak }
    val completedToday = habits.count { habit ->
        habit.lastCompletedDate != null && isToday(habit.lastCompletedDate!!)
    }
    val longestStreak = habits.maxOfOrNull { it.streak } ?: 0

    BackHandler(enabled = true) {
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        if (totalHabits == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No statistics yet.\nAdd habits to see your progress!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                StatCard(
                    title = "Total Habits",
                    value = totalHabits.toString(),
                    description = "Active habits tracked"
                )

                StatCard(
                    title = "Total Streak",
                    value = totalStreak.toString(),
                    description = "Combined streak days",
                    modifier = Modifier.padding(top = 16.dp)
                )

                StatCard(
                    title = "Completed Today",
                    value = completedToday.toString(),
                    description = "Habits completed today",
                    modifier = Modifier.padding(top = 16.dp)
                )

                StatCard(
                    title = "Longest Streak",
                    value = longestStreak.toString(),
                    description = "Your best streak record",
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

fun isToday(timestamp: Long): Boolean {
    val today = System.currentTimeMillis()
    val calToday = java.util.Calendar.getInstance().apply { timeInMillis = today }
    val calTimestamp = java.util.Calendar.getInstance().apply { timeInMillis = timestamp }
    return calToday.get(java.util.Calendar.YEAR) == calTimestamp.get(java.util.Calendar.YEAR) &&
            calToday.get(java.util.Calendar.DAY_OF_YEAR) == calTimestamp.get(java.util.Calendar.DAY_OF_YEAR)
}

