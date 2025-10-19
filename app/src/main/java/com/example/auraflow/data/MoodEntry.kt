package com.example.auraflow.data

// This class represents a single mood entry that the user creates
// It stores the mood emoji, when it was created, and any notes
data class MoodEntry(
    val id: Long,           // Unique identifier for this mood entry
    val emoji: String,      // The mood emoji (😄, 😊, 😐, 😢, 😠)
    val timestamp: Long,    // When this mood was recorded (in milliseconds)
    val note: String        // Optional note the user wrote about their mood
)
