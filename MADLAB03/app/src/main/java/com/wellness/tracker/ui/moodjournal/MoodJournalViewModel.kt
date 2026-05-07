package com.wellness.tracker.ui.moodjournal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wellness.tracker.data.MoodEntry
import com.wellness.tracker.data.MoodManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MoodJournalUiState(
    val moodEntries: List<MoodEntry> = emptyList(),
    val isLoading: Boolean = false
)

class MoodJournalViewModel(application: Application) : AndroidViewModel(application) {

    private val moodManager = MoodManager.getInstance(application)
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    private val _uiState = MutableStateFlow(MoodJournalUiState())
    val uiState: StateFlow<MoodJournalUiState> = _uiState.asStateFlow()

    init {
        loadMoodEntries()
    }

    fun loadMoodEntries() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val entries = moodManager.getAllMoods()
            
            _uiState.value = _uiState.value.copy(
                moodEntries = entries,
                isLoading = false
            )
        }
    }

    fun addMoodEntry(moodEmoji: String, note: String) {
        viewModelScope.launch {
            val currentDateTime = dateTimeFormat.format(Date())
            val newEntry = MoodEntry(
                id = moodManager.generateId(),
                moodEmoji = moodEmoji,
                note = note,
                dateTime = currentDateTime
            )
            
            moodManager.addMoodEntry(newEntry)
            loadMoodEntries()
        }
    }

    fun deleteMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            moodManager.deleteMoodEntry(moodEntry.id)
            loadMoodEntries()
        }
    }
}
