package com.wellness.tracker.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.wellness.tracker.widget.WellnessWidgetProvider

/**
 * Singleton class responsible for managing habit data persistence using SharedPreferences.
 * This class demonstrates the use of SharedPreferences for data persistence as required
 * by the assignment specifications.
 * 
 * Features:
 * - CRUD operations for habits
 * - JSON serialization using Gson
 * - Automatic widget updates when data changes
 * - Thread-safe singleton pattern
 */
class HabitManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val sharedPreferences: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "wellness_tracker_prefs"
        private const val KEY_HABITS = "habits"

        @Volatile
        private var instance: HabitManager? = null

        /**
         * Gets the singleton instance of HabitManager.
         * Uses double-checked locking for thread safety.
         * @param context Application context
         * @return HabitManager instance
         */
        fun getInstance(context: Context): HabitManager {
            return instance ?: synchronized(this) {
                instance ?: HabitManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Retrieves all habits from SharedPreferences.
     * Uses Gson for JSON deserialization.
     * @return Mutable list of all stored habits
     */
    private fun getAllHabits(): MutableList<Habit> {
        val habitsJson = sharedPreferences.getString(KEY_HABITS, null)
        return if (habitsJson != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            gson.fromJson(habitsJson, type)
        } else {
            mutableListOf()
        }
    }

    /**
     * Saves all habits to SharedPreferences and triggers widget update.
     * Uses Gson for JSON serialization.
     * @param habits List of habits to save
     */
    private fun saveAllHabits(habits: List<Habit>) {
        val habitsJson = gson.toJson(habits)
        sharedPreferences.edit().putString(KEY_HABITS, habitsJson).apply()
        
        // Trigger widget update to reflect changes
        WellnessWidgetProvider.updateWidget(appContext)
    }

    /**
     * Retrieves habits for a specific date.
     * @param date Date string in "yyyy-MM-dd" format
     * @return List of habits for the specified date
     */
    fun getHabitsForDate(date: String): List<Habit> {
        return getAllHabits().filter { it.date == date }
    }

    /**
     * Adds a new habit to the storage.
     * @param habit The habit to add
     */
    fun addHabit(habit: Habit) {
        val habits = getAllHabits()
        habits.add(habit)
        saveAllHabits(habits)
    }

    /**
     * Updates an existing habit in the storage.
     * @param updatedHabit The habit with updated information
     */
    fun updateHabit(updatedHabit: Habit) {
        val habits = getAllHabits()
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            saveAllHabits(habits)
        }
    }

    /**
     * Deletes a habit by its ID.
     * @param habitId The ID of the habit to delete
     */
    fun deleteHabit(habitId: Long) {
        val habits = getAllHabits()
        habits.removeAll { it.id == habitId }
        saveAllHabits(habits)
    }

    /**
     * Retrieves a specific habit by its ID.
     * @param habitId The ID of the habit to retrieve
     * @return The habit if found, null otherwise
     */
    fun getHabitById(habitId: Long): Habit? {
        return getAllHabits().find { it.id == habitId }
    }

    /**
     * Generates a unique ID for a new habit.
     * Uses current timestamp for uniqueness.
     * @return Unique long ID
     */
    fun generateId(): Long {
        return System.currentTimeMillis()
    }

    /**
     * Toggles the completion status of a habit.
     * @param habitId The ID of the habit to toggle
     */
    fun toggleHabitCompletion(habitId: Long) {
        val habit = getHabitById(habitId)
        if (habit != null) {
            val updatedHabit = habit.copy(isCompleted = !habit.isCompleted)
            updateHabit(updatedHabit)
        }
    }
}
