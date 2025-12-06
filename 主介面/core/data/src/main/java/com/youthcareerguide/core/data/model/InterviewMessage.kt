package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interview_messages")
data class InterviewMessage(
    @PrimaryKey val id: String,
    val logId: String,
    val role: String,        // system/interviewer/user/ai/advice
    val content: String,
    val timestamp: Long
)



