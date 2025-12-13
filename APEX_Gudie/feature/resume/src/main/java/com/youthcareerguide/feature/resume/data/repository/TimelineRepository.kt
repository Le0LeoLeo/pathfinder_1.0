package com.youthcareerguide.feature.resume.data.repository

import com.youthcareerguide.feature.resume.data.dao.TimelineEventDao
import com.youthcareerguide.feature.resume.data.entity.TimelineEventEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimelineRepository @Inject constructor(
    private val eventDao: TimelineEventDao
) {
    // ==================== 事件 CRUD ====================
    
    suspend fun createEvent(event: TimelineEventEntity): Long = withContext(Dispatchers.IO) {
        eventDao.insertEvent(event)
    }
    
    suspend fun updateEvent(event: TimelineEventEntity): Unit = withContext(Dispatchers.IO) {
        eventDao.updateEvent(event)
    }
    
    suspend fun deleteEvent(eventId: String): Unit = withContext(Dispatchers.IO) {
        eventDao.deleteEventById(eventId)
    }
    
    fun getAllEvents(userId: String): Flow<List<TimelineEventEntity>> {
        return eventDao.getAllEvents(userId)
    }
}
