package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_entries")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val featureId: String, // "chat", "essay", "image", "translator", "summarizer", "coding", "homework", "presentation", "research", "voice", "planner", "email", "search", "deep_search"
    val title: String,
    val input: String,
    val output: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null
)
