package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "USER" or "SHIVA"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val moodName: String = "PYAAR",
    val actionTag: String? = null,
    val imageUri: String? = null,
    val isError: Boolean = false
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "Note", // Profile, Habit, Preference, Note
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String,
    val status: String = "CHALU",
    val timestamp: Long = System.currentTimeMillis()
)
