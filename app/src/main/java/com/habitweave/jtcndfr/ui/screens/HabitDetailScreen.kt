package com.habitweave.jtcndfr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.habitweave.jtcndfr.data.Habit
import com.habitweave.jtcndfr.data.HabitRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habitId: String?,
    habitRepository: HabitRepository,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    var habit by remember(habitId) { mutableStateOf(habitId?.let { habitRepository.getAllHabits().find { it.id == habitId } }) }
    var title by remember { mutableStateOf(habit?.title ?: "") }
    var description by remember { mutableStateOf(habit?.description ?: "") }
    var color by remember { mutableStateOf(habit?.color ?: 0xFF6200EE) }

    LaunchedEffect(habitId) {
        habit = habitId?.let { habitRepository.getAllHabits().find { it.id == habitId } }
        title = habit?.title ?: ""
        description = habit?.description ?: ""
        color = habit?.color ?: 0xFF6200EE
    }

    val currentHabit = habit
    val isCompletedToday = currentHabit?.let { h ->
        h.lastCompletedDate != null && isToday(h.lastCompletedDate!!)
    } ?: false

    BackHandler(enabled = true) {
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (habitId == null) "New Habit" else "Edit Habit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (habitId != null) {
                        IconButton(onClick = {
                            habit?.let { habitRepository.deleteHabit(it.id) }
                            onBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Habit Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                minLines = 3,
                maxLines = 5
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(color).copy(alpha = 0.1f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(color)
                    )
                    currentHabit?.let { h ->
                        Text(
                            text = "Streak: ${h.streak} days",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            if (habitId != null && currentHabit != null) {
                Button(
                    onClick = {
                        habitRepository.completeHabit(habitId)
                        habit = habitRepository.getAllHabits().find { it.id == habitId }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    enabled = !isCompletedToday
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Text(
                        if (isCompletedToday) "Already Completed Today" else "Mark as Completed",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val newHabit = if (habitId != null && currentHabit != null) {
                        currentHabit.copy(title = title, description = description, color = color)
                    } else {
                        Habit(title = title, description = description, color = color)
                    }
                    habitRepository.saveHabit(newHabit)
                    habit = newHabit
                    onSave()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("Save Habit")
            }
        }
    }
}

