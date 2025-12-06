package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interview_suggestions")
data class InterviewSuggestion(
    @PrimaryKey val id: String,
    val logId: String,
    val type: String,      // REALTIME or FINAL
    val content: String,
    val createdAt: Long
)



