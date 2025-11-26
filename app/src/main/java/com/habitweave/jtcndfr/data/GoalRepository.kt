package com.habitweave.jtcndfr.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class GoalRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "HabitWeaveGoals",
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    fun getAllGoals(): List<Goal> {
        val json = prefs.getString(KEY_GOALS, null) ?: return emptyList()
        val type = object : TypeToken<List<Goal>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveGoal(goal: Goal) {
        val goals = getAllGoals().toMutableList()
        val index = goals.indexOfFirst { it.id == goal.id }
        if (index >= 0) {
            goals[index] = goal
        } else {
            goals.add(goal)
        }
        saveAllGoals(goals)
    }

    fun deleteGoal(goalId: String) {
        val goals = getAllGoals().toMutableList()
        goals.removeAll { it.id == goalId }
        saveAllGoals(goals)
    }

    fun markGoalCompleted(goalId: String) {
        val goals = getAllGoals().toMutableList()
        val index = goals.indexOfFirst { it.id == goalId }
        if (index >= 0) {
            val goal = goals[index]
            val today = System.currentTimeMillis()
            val lastCompleted = goal.completedAt

            val newCompletedDays = if (lastCompleted != null && isSameDay(lastCompleted, today)) {
                goal.completedDays
            } else {
                goal.completedDays + 1
            }

            val isCompleted = newCompletedDays >= goal.targetDays

            goals[index] = goal.copy(
                completedDays = newCompletedDays,
                isCompleted = isCompleted,
                completedAt = if (isCompleted && goal.completedAt == null) today else goal.completedAt
            )
            saveAllGoals(goals)
        }
    }

    fun clearAllGoals() {
        try {
            val goals = getAllGoals()
            goals.forEach { goal ->
                try {
                    goal.imagePath?.let { path ->
                        com.habitweave.jtcndfr.utils.ImageUtils.deleteImageFile(path)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            prefs.edit().remove(KEY_GOALS).apply()
        } catch (e: Exception) {
            e.printStackTrace()
            prefs.edit().remove(KEY_GOALS).apply()
        }
    }

    private fun saveAllGoals(goals: List<Goal>) {
        val json = gson.toJson(goals)
        prefs.edit().putString(KEY_GOALS, json).apply()
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }

    companion object {
        private const val KEY_GOALS = "goals"
    }
}

