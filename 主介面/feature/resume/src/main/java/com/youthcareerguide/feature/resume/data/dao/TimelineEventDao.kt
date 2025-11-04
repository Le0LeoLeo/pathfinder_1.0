package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.TimelineEventEntity
import kotlinx.coroutines.flow.Flow

/**
 * 事件类型统计数据类
 */
data class EventTypeCount(
    val eventType: String,
    val count: Int
)

/**
 * 学年统计数据类
 */
data class AcademicYearCount(
    val academicYear: String,
    val count: Int
)

/**
 * 時間軸事件 DAO
 */
@Dao
interface TimelineEventDao {
    
    // ========== 基本 CRUD ==========
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: TimelineEventEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<TimelineEventEntity>): List<Long>
    
    @Update
    suspend fun updateEvent(event: TimelineEventEntity)
    
    @Delete
    suspend fun deleteEvent(event: TimelineEventEntity)
    
    @Query("DELETE FROM timeline_events WHERE eventId = :eventId")
    suspend fun deleteEventById(eventId: String)
    
    @Query("DELETE FROM timeline_events WHERE userId = :userId")
    suspend fun deleteAllEventsByUser(userId: String)
    
    // ========== 查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE eventId = :eventId")
    suspend fun getEventById(eventId: String): TimelineEventEntity?
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId ORDER BY eventDate DESC, displayOrder ASC")
    fun getAllEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId ORDER BY eventDate DESC, displayOrder ASC")
    suspend fun getAllEventsOnce(userId: String): List<TimelineEventEntity>
    
    // ========== 按學年查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND academicYear = :year ORDER BY eventDate DESC, displayOrder ASC")
    fun getEventsByYear(userId: String, year: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND academicYear = :year")
    suspend fun getEventsByYearOnce(userId: String, year: String): List<TimelineEventEntity>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND academicYear IN (:years) ORDER BY academicYear DESC, eventDate DESC")
    fun getEventsByYears(userId: String, years: List<String>): Flow<List<TimelineEventEntity>>
    
    // ========== 按學期查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND academicYear = :year AND semester = :semester ORDER BY eventDate DESC")
    fun getEventsBySemester(userId: String, year: String, semester: String): Flow<List<TimelineEventEntity>>
    
    // ========== 按事件類型查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventType = :type ORDER BY eventDate DESC")
    fun getEventsByType(userId: String, type: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventType IN (:types) ORDER BY eventDate DESC")
    fun getEventsByTypes(userId: String, types: List<String>): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventCategory = :category ORDER BY eventDate DESC")
    fun getEventsByCategory(userId: String, category: String): Flow<List<TimelineEventEntity>>
    
    // ========== 按重要性查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND importance = :importance ORDER BY eventDate DESC")
    fun getEventsByImportance(userId: String, importance: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND importance = 'high' ORDER BY eventDate DESC")
    fun getHighImportanceEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND isHighlight = 1 ORDER BY eventDate DESC")
    fun getHighlightEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND isFeatured = 1 ORDER BY eventDate DESC")
    fun getFeaturedEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    // ========== 按日期查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventDate >= :startDate AND eventDate <= :endDate ORDER BY eventDate DESC")
    fun getEventsByDateRange(userId: String, startDate: Long, endDate: Long): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventDate >= :timestamp ORDER BY eventDate ASC")
    fun getUpcomingEvents(userId: String, timestamp: Long = System.currentTimeMillis()): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND eventDate < :timestamp ORDER BY eventDate DESC")
    fun getPastEvents(userId: String, timestamp: Long = System.currentTimeMillis()): Flow<List<TimelineEventEntity>>
    
    // ========== 按狀態查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND status = :status ORDER BY eventDate DESC")
    fun getEventsByStatus(userId: String, status: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND status = 'active' ORDER BY eventDate DESC")
    fun getActiveEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    // ========== 驗證查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND isVerified = 1 ORDER BY eventDate DESC")
    fun getVerifiedEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND isVerified = 0 ORDER BY eventDate DESC")
    fun getUnverifiedEvents(userId: String): Flow<List<TimelineEventEntity>>
    
    // ========== 標籤查詢 ==========
    
    @Query("SELECT * FROM timeline_events WHERE userId = :userId AND tags LIKE '%' || :tag || '%' ORDER BY eventDate DESC")
    fun getEventsByTag(userId: String, tag: String): Flow<List<TimelineEventEntity>>
    
    // ========== 複合查詢（三年完整履歷） ==========
    
    @Query("""
        SELECT * FROM timeline_events 
        WHERE userId = :userId 
        AND academicYear IN ('高一', '高二', '高三')
        AND importance IN ('high', 'medium')
        AND status = 'active'
        ORDER BY academicYear DESC, eventDate DESC
    """)
    fun getThreeYearResume(userId: String): Flow<List<TimelineEventEntity>>
    
    @Query("""
        SELECT * FROM timeline_events 
        WHERE userId = :userId 
        AND academicYear = :year
        AND isFeatured = 1
        ORDER BY importance DESC, eventDate DESC
    """)
    fun getFeaturedEventsByYear(userId: String, year: String): Flow<List<TimelineEventEntity>>
    
    // ========== 統計 ==========
    
    @Query("SELECT COUNT(*) FROM timeline_events WHERE userId = :userId")
    suspend fun getEventCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM timeline_events WHERE userId = :userId AND academicYear = :year")
    suspend fun getEventCountByYear(userId: String, year: String): Int
    
    @Query("SELECT COUNT(*) FROM timeline_events WHERE userId = :userId AND eventType = :type")
    suspend fun getEventCountByType(userId: String, type: String): Int
    
    @Query("SELECT COUNT(*) FROM timeline_events WHERE userId = :userId AND importance = 'high'")
    suspend fun getHighImportanceCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM timeline_events WHERE userId = :userId AND isVerified = 1")
    suspend fun getVerifiedCount(userId: String): Int
    
    @Query("""
        SELECT eventType, COUNT(*) as count 
        FROM timeline_events 
        WHERE userId = :userId 
        GROUP BY eventType
    """)
    suspend fun getEventTypeDistribution(userId: String): List<EventTypeCount>
    
    @Query("""
        SELECT academicYear, COUNT(*) as count 
        FROM timeline_events 
        WHERE userId = :userId 
        GROUP BY academicYear 
        ORDER BY academicYear
    """)
    suspend fun getEventCountByAcademicYear(userId: String): List<AcademicYearCount>
    
    // ========== 更新操作 ==========
    
    @Query("UPDATE timeline_events SET importance = :importance, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateImportance(eventId: String, importance: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET isHighlight = :isHighlight, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateHighlight(eventId: String, isHighlight: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET isFeatured = :isFeatured, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateFeatured(eventId: String, isFeatured: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET isVerified = :isVerified, verificationDocument = :document, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateVerification(eventId: String, isVerified: Boolean, document: String?, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET status = :status, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateStatus(eventId: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET displayOrder = :order, updatedAt = :timestamp WHERE eventId = :eventId")
    suspend fun updateDisplayOrder(eventId: String, order: Int, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET viewCount = viewCount + 1 WHERE eventId = :eventId")
    suspend fun incrementViewCount(eventId: String)
    
    @Query("UPDATE timeline_events SET exportCount = exportCount + 1 WHERE eventId = :eventId")
    suspend fun incrementExportCount(eventId: String)
    
    // ========== 搜尋 ==========
    
    @Query("""
        SELECT * FROM timeline_events 
        WHERE userId = :userId 
        AND (title LIKE '%' || :query || '%' 
            OR description LIKE '%' || :query || '%'
            OR detailedContent LIKE '%' || :query || '%'
            OR achievement LIKE '%' || :query || '%'
            OR tags LIKE '%' || :query || '%')
        ORDER BY eventDate DESC
    """)
    fun searchEvents(userId: String, query: String): Flow<List<TimelineEventEntity>>
    
    // ========== 批量操作 ==========
    
    @Query("DELETE FROM timeline_events WHERE eventId IN (:eventIds)")
    suspend fun deleteEventsByIds(eventIds: List<String>)
    
    @Query("UPDATE timeline_events SET academicYear = :year, updatedAt = :timestamp WHERE eventId IN (:eventIds)")
    suspend fun updateAcademicYearBatch(eventIds: List<String>, year: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET importance = :importance, updatedAt = :timestamp WHERE eventId IN (:eventIds)")
    suspend fun updateImportanceBatch(eventIds: List<String>, importance: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE timeline_events SET status = 'archived', updatedAt = :timestamp WHERE eventId IN (:eventIds)")
    suspend fun archiveEvents(eventIds: List<String>, timestamp: Long = System.currentTimeMillis())
}

