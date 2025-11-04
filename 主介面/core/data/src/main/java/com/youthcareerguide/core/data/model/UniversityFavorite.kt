package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 大学收藏模型
 */
@Entity(tableName = "university_favorites")
@Parcelize
data class UniversityFavorite(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,  // 用户ID
    val universityId: Int,  // 大学ID
    val universityName: String,  // 大学名称
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

