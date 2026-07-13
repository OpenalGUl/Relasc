package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "planner_events")
data class PlannerEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dateStr: String, // "YYYY-MM-DD"
    val timeStr: String, // "HH:MM AM/PM"
    val isCompleted: Boolean = false,
    val category: String = "General" // "Work", "Personal", "Health", "Study", "General"
)
