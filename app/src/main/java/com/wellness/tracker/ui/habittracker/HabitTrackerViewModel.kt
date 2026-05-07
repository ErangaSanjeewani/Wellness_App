package com.wellness.tracker.ui.habittracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wellness.tracker.data.Habit
import com.wellness.tracker.data.HabitManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * UI state data class for the Habit Tracker screen.
 * Contains all the data needed to display the habit tracking interface.
 */
data class HabitTrackerUiState(
    val habits: List<Habit> = emptyList(),           // List of habits for today
    val isLoading: Boolean = false,                  // Loading state indicator
    val completedCount: Int = 0,                    // Number of completed habits
    val totalCount: Int = 0,                        // Total number of habits
    val progressPercentage: Int = 0                 // Completion percentage (0-100)
)

/**
 * ViewModel for the Habit Tracker feature.
 * Manages habit data and business logic for the habit tracking screen.
 * Uses SharedPreferences for data persistence as required by the assignment.
 */
class HabitTrackerViewModel(application: Application) : AndroidViewModel(application) {

    // Singleton instance of HabitManager for data persistence
    private val habitManager = HabitManager.getInstance(application)
    
    // Date formatter for consistent date handling
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Mutable state flow for UI state management
    private val _uiState = MutableStateFlow(HabitTrackerUiState())
    val uiState: StateFlow<HabitTrackerUiState> = _uiState.asStateFlow()

    init {
        // Load habits for today when ViewModel is created
        loadHabitsForToday()
    }

    /**
     * Loads all habits for today and calculates progress statistics.
     * This method updates the UI state with current habit data.
     */
    fun loadHabitsForToday() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val today = dateFormat.format(Date())
            val habits = habitManager.getHabitsForDate(today)
            
            // Calculate progress statistics
            val totalCount = habits.size
            val completedCount = habits.count { it.isCompleted }
            val progressPercentage = if (totalCount > 0) {
                (completedCount * 100) / totalCount
            } else {
                0
            }
            
            _uiState.value = _uiState.value.copy(
                habits = habits,
                isLoading = false,
                completedCount = completedCount,
                totalCount = totalCount,
                progressPercentage = progressPercentage
            )
        }
    }

    /**
     * Adds a new habit for today.
     * @param title The title of the habit
     * @param description Optional description of the habit
     */
    fun addHabit(title: String, description: String) {
        viewModelScope.launch {
            val today = dateFormat.format(Date())
            val newHabit = Habit(
                id = habitManager.generateId(),
                title = title,
                description = description,
                isCompleted = false,
                date = today
            )
            
            habitManager.addHabit(newHabit)
            loadHabitsForToday() // Refresh the UI
        }
    }

    /**
     * Toggles the completion status of a habit.
     * @param habit The habit to toggle
     */
    fun toggleHabitCompletion(habit: Habit) {
        viewModelScope.launch {
            habitManager.toggleHabitCompletion(habit.id)
            loadHabitsForToday() // Refresh the UI
        }
    }

    /**
     * Deletes a habit from the list.
     * @param habit The habit to delete
     */
    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitManager.deleteHabit(habit.id)
            loadHabitsForToday() // Refresh the UI
        }
    }
}
