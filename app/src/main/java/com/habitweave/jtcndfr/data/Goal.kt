package com.habitweave.jtcndfr.data

data class Goal(
    val id: String = java.util.UUID.randomUUID().toString(),
    val description: String,
    val targetDays: Int,
    val completedDays: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val imagePath: String? = null
)

