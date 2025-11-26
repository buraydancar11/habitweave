package com.habitweave.jtcndfr.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "HabitWeaveData",
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    fun getAllHabits(): List<Habit> {
        val json = prefs.getString(KEY_HABITS, null) ?: return emptyList()
        val type = object : TypeToken<List<Habit>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveHabit(habit: Habit) {
        val habits = getAllHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index >= 0) {
            habits[index] = habit
        } else {
            habits.add(habit)
        }
        saveAllHabits(habits)
    }

    fun deleteHabit(habitId: String) {
        val habits = getAllHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveAllHabits(habits)
    }

    fun completeHabit(habitId: String) {
        val habits = getAllHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habitId }
        if (index >= 0) {
            val habit = habits[index]
            val today = System.currentTimeMillis()
            val lastCompleted = habit.lastCompletedDate

            val newStreak = if (lastCompleted != null && isSameDay(lastCompleted, today)) {
                habit.streak
            } else if (lastCompleted != null && isConsecutiveDay(lastCompleted, today)) {
                habit.streak + 1
            } else if (lastCompleted == null) {
                1
            } else {
                1
            }

            habits[index] = habit.copy(
                streak = newStreak,
                lastCompletedDate = today
            )
            saveAllHabits(habits)
        }
    }

    fun clearAllHabits() {
        prefs.edit().remove(KEY_HABITS).apply()
    }

    private fun saveAllHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString(KEY_HABITS, json).apply()
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }

    private fun isConsecutiveDay(time1: Long, time2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }
        cal1.add(java.util.Calendar.DAY_OF_YEAR, 1)
        return isSameDay(cal1.timeInMillis, time2)
    }

    companion object {
        private const val KEY_HABITS = "habits"
    }
}

