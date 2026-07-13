package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val email: String,
    val name: String,
    val preferredModel: String = "gemini-3.5-flash",
    val temperature: Float = 0.7f,
    val systemInstruction: String = "You are a helpful AI assistant.",
    val avatarColorHex: String = "#6750A4",
    val bio: String = "AI Explorer",
    val createdAt: Long = System.currentTimeMillis()
)
