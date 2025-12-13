package com.youthcareerguide.app.ai.chatbot.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * 本地问答数据库实体
 */
@Entity(tableName = "local_qa")
data class LocalQA(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "question")
    val question: String,
    
    @ColumnInfo(name = "answer")
    val answer: String,
    
    @ColumnInfo(name = "keywords")
    val keywords: String, // 逗号分隔的关键词
    
    @ColumnInfo(name = "category")
    val category: String, // 分类：admission, tuition, dormitory, etc.
    
    @ColumnInfo(name = "priority")
    val priority: Int = 0, // 优先级：数字越大优先级越高
    
    @ColumnInfo(name = "match_type")
    val matchType: MatchType = MatchType.KEYWORD, // 匹配类型
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * 匹配类型枚举
 */
enum class MatchType {
    EXACT,      // 精确匹配
    KEYWORD,    // 关键词匹配
    FUZZY,      // 模糊匹配
    REGEX       // 正则表达式匹配
}

/**
 * 本地问答DAO
 */
@Dao
interface LocalQADao {
    
    @Query("SELECT * FROM local_qa WHERE is_active = 1 ORDER BY priority DESC")
    fun getAllActiveQA(): Flow<List<LocalQA>>
    
    @Query("SELECT * FROM local_qa WHERE question = :question AND is_active = 1 ORDER BY priority DESC LIMIT 1")
    suspend fun getExactMatch(question: String): LocalQA?
    
    @Query("""
        SELECT * FROM local_qa 
        WHERE is_active = 1 AND (
            question LIKE '%' || :keyword || '%' OR 
            keywords LIKE '%' || :keyword || '%'
        ) 
        ORDER BY priority DESC
    """)
    suspend fun getKeywordMatches(keyword: String): List<LocalQA>
    
    @Query("SELECT * FROM local_qa WHERE category = :category AND is_active = 1 ORDER BY priority DESC")
    suspend fun getByCategory(category: String): List<LocalQA>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQA(qa: LocalQA): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQAList(qaList: List<LocalQA>)
    
    @Update
    suspend fun updateQA(qa: LocalQA)
    
    @Delete
    suspend fun deleteQA(qa: LocalQA)
    
    @Query("DELETE FROM local_qa WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("UPDATE local_qa SET is_active = 0 WHERE id = :id")
    suspend fun deactivateQA(id: Long)
}

/**
 * 类型转换器
 */
class Converters {
    @TypeConverter
    fun fromMatchType(matchType: MatchType): String = matchType.name
    
    @TypeConverter
    fun toMatchType(matchType: String): MatchType = MatchType.valueOf(matchType)
}

