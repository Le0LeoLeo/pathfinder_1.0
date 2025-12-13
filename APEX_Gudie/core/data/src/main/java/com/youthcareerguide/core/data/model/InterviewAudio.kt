package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interview_audio")
data class InterviewAudio(
    @PrimaryKey val id: String,
    val logId: String,
    val role: String,           // user / interviewer / ai
    val filePath: String,       // absolute path in app storage
    val startedAt: Long,        // recording start timestamp
    val durationMs: Long,       // duration in milliseconds
    val messageId: String? = null // linked InterviewMessage.id when available
)


