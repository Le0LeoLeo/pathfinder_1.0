package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val id: String,
    val name: String? = null,
    val email: String? = null,
    val interests: String? = null, // Store as comma-separated string
    val academicLevel: String? = null,
    val preferredMajors: String? = null, // Store as comma-separated string
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

