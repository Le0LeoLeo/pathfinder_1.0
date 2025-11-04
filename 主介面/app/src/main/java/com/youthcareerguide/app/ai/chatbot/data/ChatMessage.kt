package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT,
    QUICK_ACTION,
    PROFESSIONAL_INFO
}

data class ProfessionalInfo(
    val name: String,
    val university: String,
    val location: String, // "澳门" or "内地"
    val description: String,
    val requirements: List<String>,
    val careerProspects: List<String>,
    val salaryRange: String,
    val difficulty: String // "容易", "中等", "困难"
)

