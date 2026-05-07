package com.wellness.tracker.data

data class MoodEntry(
    val id: Long,
    val moodEmoji: String, // Store the emoji as a String, e.g., "😊"
    val note: String, // Optional note
    val dateTime: String // Use a String in "yyyy-MM-dd HH:mm" format
)
