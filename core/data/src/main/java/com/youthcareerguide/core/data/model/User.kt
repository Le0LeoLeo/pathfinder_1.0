package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 用戶資料模型
 */
@Entity(tableName = "users")
@Parcelize
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int, // 年齡
    val grade: Int, // 年級
    val email: String = "", // 電子郵件
    val phone: String = "", // 電話
    val city: String = "", // 城市
    val postalCode: String = "", // 郵遞區號
    val interests: String = "", // 興趣列表
    val dreamUniversity: String = "", // 理想大學
    val dreamMajor: String = "", // 理想學科/專業
    val universityBudget: String = "", // 預估大學預算
    val financialCapability: String = "", // 家庭經濟能力
    val avatar: String? = null,
    val isProfileComplete: Boolean = false, // 資料是否完整
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

/**
 * 用戶偏好設定
 */
@Entity(tableName = "user_preferences")
@Parcelize
data class UserPreferences(
    @PrimaryKey val userId: String,
    val theme: String = "system", // light, dark, system
    val language: String = "zh_TW",
    val notifications: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val userMode: String = UserMode.EXPLORE.value // 用戶模式：sprint (衝刺) 或 explore (探索)
) : Parcelable {
    /**
     * 獲取用戶模式
     */
    fun getUserMode(): UserMode {
        return UserMode.fromValue(userMode)
    }
}
