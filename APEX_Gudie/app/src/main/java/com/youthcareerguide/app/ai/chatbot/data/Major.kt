package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "majors")
data class Major(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String? = null,
    val category: String? = null,
    val university: String? = null,
    val requirements: String? = null
)

