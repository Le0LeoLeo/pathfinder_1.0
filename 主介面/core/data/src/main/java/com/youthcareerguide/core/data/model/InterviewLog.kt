package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 面試記錄（本地）
 * 在開始面試介面點擊啟動時即建立一筆記錄
 */
@Entity(tableName = "interview_logs")
data class InterviewLog(
	@PrimaryKey val id: String,
	val userId: String?,
	val mode: String,           // InterviewMode：TEST / REAL
	val startedAt: Long,        // 建立時間（毫秒）
	val status: String = "STARTED", // 初始狀態
	val notes: String? = null
)





