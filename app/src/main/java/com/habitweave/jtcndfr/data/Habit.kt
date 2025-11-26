package com.habitweave.jtcndfr.data

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val color: Long = 0xFF6200EE,
    val streak: Int = 0,
    val lastCompletedDate: Long? = null
)

