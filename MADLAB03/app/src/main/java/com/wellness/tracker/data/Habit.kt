package com.wellness.tracker.data

data class Habit(
    val id: Long,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val date: String // Use a simple String in "yyyy-MM-dd" format for simplicity
)
