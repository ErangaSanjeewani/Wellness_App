package com.wellness.tracker.ui.settings

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.wellness.tracker.worker.HydrationReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

data class SettingsUiState(
    val hydrationReminderEnabled: Boolean = false,
    val hydrationIntervalMinutes: Int = 60
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPreferences: SharedPreferences =
        application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val workManager = WorkManager.getInstance(application)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    companion object {
        private const val PREFS_NAME = "wellness_settings"
        private const val KEY_HYDRATION_ENABLED = "hydration_reminder_enabled"
        private const val KEY_HYDRATION_INTERVAL = "hydration_interval_minutes"
    }

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val enabled = sharedPreferences.getBoolean(KEY_HYDRATION_ENABLED, false)
        val interval = sharedPreferences.getInt(KEY_HYDRATION_INTERVAL, 60)

        _uiState.value = SettingsUiState(
            hydrationReminderEnabled = enabled,
            hydrationIntervalMinutes = interval
        )
    }

    fun toggleHydrationReminder(enabled: Boolean) {
        sharedPreferences.edit { // FIXED: Using KTX extension
            putBoolean(KEY_HYDRATION_ENABLED, enabled)
        }

        _uiState.value = _uiState.value.copy(hydrationReminderEnabled = enabled)

        if (enabled) {
            scheduleHydrationReminder(_uiState.value.hydrationIntervalMinutes)
        } else {
            cancelHydrationReminder()
        }
    }

    fun setHydrationInterval(intervalMinutes: Int) {
        sharedPreferences.edit { // FIXED: Using KTX extension
            putInt(KEY_HYDRATION_INTERVAL, intervalMinutes)
        }

        _uiState.value = _uiState.value.copy(hydrationIntervalMinutes = intervalMinutes)

        // Reschedule if reminder is enabled
        if (_uiState.value.hydrationReminderEnabled) {
            scheduleHydrationReminder(intervalMinutes)
        }
    }

    private fun scheduleHydrationReminder(intervalMinutes: Int) {
        // Cancel any existing work first
        cancelHydrationReminder()

        // Create periodic work request
        val workRequest = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            intervalMinutes.toLong(),
            TimeUnit.MINUTES
        )
            .setInitialDelay(intervalMinutes.toLong(), TimeUnit.MINUTES)
            .build()

        // Enqueue the work with a unique name - FIXED: Using KEEP instead
        workManager.enqueueUniquePeriodicWork(
            HydrationReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // CHANGED: Using KEEP instead
            workRequest
        )
    }

    private fun cancelHydrationReminder() {
        workManager.cancelUniqueWork(HydrationReminderWorker.WORK_NAME)
    }
}