package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户基本信息实体
 */
@Entity(tableName = "user_basic_info")
data class UserBasicInfoEntity(
    @PrimaryKey
    val userId: String,
    val userName: String,
    val email: String,
    val phone: String,
    val city: String,
    val postalCode: String
)


