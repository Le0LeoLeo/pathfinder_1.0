package com.youthcareerguide.feature.home.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.youthcareerguide.feature.home.data.model.ExpandedContentEntity

@Dao
interface ExpandedContentDao {
    @Query("SELECT * FROM expanded_content WHERE detail_url = :url LIMIT 1")
    suspend fun getByUrl(url: String): ExpandedContentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ExpandedContentEntity)

    @Query("DELETE FROM expanded_content WHERE created_at < :expiredBefore")
    suspend fun deleteExpired(expiredBefore: Long)
}



















