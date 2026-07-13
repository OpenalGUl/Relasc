package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspace_documents")
data class WorkspaceDocument(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workspaceId: String,
    val title: String,
    val contentType: String, // "Document", "Presentation", "Code"
    val contentText: String,
    val authorEmail: String,
    val authorName: String,
    val timestamp: Long = System.currentTimeMillis()
)
