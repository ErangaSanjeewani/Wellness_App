package com.wellness.tracker.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MoodManager private constructor(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "wellness_tracker_mood_prefs"
        private const val KEY_MOODS = "mood_entries"

        @Volatile
        private var instance: MoodManager? = null

        fun getInstance(context: Context): MoodManager {
            return instance ?: synchronized(this) {
                instance ?: MoodManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Get all mood entries stored in SharedPreferences
     */
    private fun getAllMoodEntries(): MutableList<MoodEntry> {
        val moodsJson = sharedPreferences.getString(KEY_MOODS, null)
        return if (moodsJson != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            gson.fromJson(moodsJson, type)
        } else {
            mutableListOf()
        }
    }

    /**
     * Save all mood entries to SharedPreferences
     */
    private fun saveAllMoodEntries(moods: List<MoodEntry>) {
        val moodsJson = gson.toJson(moods)
        sharedPreferences.edit().putString(KEY_MOODS, moodsJson).apply()
    }

    /**
     * Get all mood entries sorted by date/time (newest first)
     */
    fun getAllMoods(): List<MoodEntry> {
        return getAllMoodEntries().sortedByDescending { it.dateTime }
    }

    /**
     * Add a new mood entry
     */
    fun addMoodEntry(moodEntry: MoodEntry) {
        val moods = getAllMoodEntries()
        moods.add(moodEntry)
        saveAllMoodEntries(moods)
    }

    /**
     * Update an existing mood entry
     */
    fun updateMoodEntry(updatedMood: MoodEntry) {
        val moods = getAllMoodEntries()
        val index = moods.indexOfFirst { it.id == updatedMood.id }
        if (index != -1) {
            moods[index] = updatedMood
            saveAllMoodEntries(moods)
        }
    }

    /**
     * Delete a mood entry by id
     */
    fun deleteMoodEntry(moodId: Long) {
        val moods = getAllMoodEntries()
        moods.removeAll { it.id == moodId }
        saveAllMoodEntries(moods)
    }

    /**
     * Get a mood entry by id
     */
    fun getMoodById(moodId: Long): MoodEntry? {
        return getAllMoodEntries().find { it.id == moodId }
    }

    /**
     * Generate a unique ID for a new mood entry
     */
    fun generateId(): Long {
        return System.currentTimeMillis()
    }

    /**
     * Get mood entries for a specific date
     */
    fun getMoodsForDate(date: String): List<MoodEntry> {
        return getAllMoodEntries().filter { it.dateTime.startsWith(date) }
            .sortedByDescending { it.dateTime }
    }
}
