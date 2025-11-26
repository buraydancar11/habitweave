package com.habitweave.jtcndfr.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitweave.jtcndfr.data.Goal
import com.habitweave.jtcndfr.data.GoalRepository
import com.habitweave.jtcndfr.utils.ImageUtils
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalScreen(
    goalRepository: GoalRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val goalsFlow = remember { MutableStateFlow(goalRepository.getAllGoals()) }
    val goals by goalsFlow.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var goalText by remember { mutableStateOf("") }
    var targetDays by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            selectedImageBitmap = ImageUtils.getBitmapFromUri(context, it)
        }
    }

    BackHandler(enabled = true) {
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Goals") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { 
                selectedImageUri = null
                selectedImageBitmap = null
                showAddDialog = true 
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
            }
        },
        modifier = modifier
    ) { paddingValues ->
        if (goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No goals yet.\nTap + to add your first goal!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(goals) { goal ->
                    GoalCard(
                        goal = goal,
                        onComplete = {
                            goalRepository.markGoalCompleted(goal.id)
                            goalsFlow.value = goalRepository.getAllGoals()
                        },
                        onDelete = {
                            ImageUtils.deleteImageFile(goal.imagePath)
                            goalRepository.deleteGoal(goal.id)
                            goalsFlow.value = goalRepository.getAllGoals()
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        GoalDialog(
            goalText = goalText,
            targetDays = targetDays,
            selectedImageBitmap = selectedImageBitmap,
            onGoalTextChange = { goalText = it },
            onTargetDaysChange = { targetDays = it },
            onImageClick = { imagePickerLauncher.launch("image/*") },
            onRemoveImage = {
                selectedImageUri = null
                selectedImageBitmap = null
            },
            onSave = {
                if (goalText.isNotEmpty() && targetDays.isNotEmpty()) {
                    val targetDaysInt = targetDays.toIntOrNull() ?: 0
                    if (targetDaysInt > 0) {
                        val newGoalId = java.util.UUID.randomUUID().toString()
                        val imagePath = selectedImageBitmap?.let {
                            ImageUtils.saveImageToInternalStorage(context, it, newGoalId)
                        }
                        val newGoal = Goal(
                            id = newGoalId,
                            description = goalText,
                            targetDays = targetDaysInt,
                            imagePath = imagePath
                        )
                        goalRepository.saveGoal(newGoal)
                        goalsFlow.value = goalRepository.getAllGoals()
                        goalText = ""
                        targetDays = ""
                        selectedImageUri = null
                        selectedImageBitmap = null
                        showAddDialog = false
                    }
                }
            },
            onDismiss = {
                goalText = ""
                targetDays = ""
                selectedImageUri = null
                selectedImageBitmap = null
                showAddDialog = false
            }
        )
    }
}

@Composable
fun GoalCard(
    goal: Goal,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (goal.targetDays > 0) {
        goal.completedDays.toFloat() / goal.targetDays.toFloat()
    } else {
        0f
    }

    val imageBitmap = remember(goal.imagePath) {
        goal.imagePath?.let { ImageUtils.loadBitmapFromPath(it) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (goal.isCompleted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap.asImageBitmap(),
                    contentDescription = "Goal image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (imageBitmap != null) 16.dp else 0.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }

            Text(
                text = "${goal.completedDays} / ${goal.targetDays} days",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = if (goal.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )

            if (!goal.isCompleted) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Text("Mark as Completed Today", modifier = Modifier.padding(start = 8.dp))
                }
            } else {
                Text(
                    text = "Goal Completed!",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
fun GoalDialog(
    goalText: String,
    targetDays: String,
    selectedImageBitmap: android.graphics.Bitmap?,
    onGoalTextChange: (String) -> Unit,
    onTargetDaysChange: (String) -> Unit,
    onImageClick: () -> Unit,
    onRemoveImage: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Goal") },
        text = {
            Column {
                if (selectedImageBitmap != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = selectedImageBitmap.asImageBitmap(),
                            contentDescription = "Selected image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = onRemoveImage,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove image")
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onImageClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("Add Photo", modifier = Modifier.padding(start = 8.dp))
                    }
                }

                OutlinedTextField(
                    value = goalText,
                    onValueChange = onGoalTextChange,
                    label = { Text("Goal Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    minLines = 2,
                    maxLines = 4,
                    placeholder = { Text("Example: Exercise 30 minutes daily") }
                )
                OutlinedTextField(
                    value = targetDays,
                    onValueChange = onTargetDaysChange,
                    label = { Text("Target Days") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    placeholder = { Text("Example: 30") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = goalText.isNotEmpty() && targetDays.isNotEmpty() && targetDays.toIntOrNull() != null && targetDays.toIntOrNull()!! > 0
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
