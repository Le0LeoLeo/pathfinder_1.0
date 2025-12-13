package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.Certificate
import kotlinx.coroutines.flow.Flow

/**
 * 證書資料存取物件
 */
@Dao
interface CertificateDao {
    
    @Query("SELECT * FROM certificates WHERE userId = :userId ORDER BY issueDate DESC")
    fun getCertificatesByUserFlow(userId: String): Flow<List<Certificate>>
    
    @Query("SELECT * FROM certificates WHERE userId = :userId ORDER BY issueDate DESC")
    suspend fun getCertificatesByUser(userId: String): List<Certificate>
    
    @Query("SELECT * FROM certificates WHERE id = :id")
    suspend fun getCertificateById(id: String): Certificate?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: Certificate)
    
    @Update
    suspend fun updateCertificate(certificate: Certificate)
    
    @Delete
    suspend fun deleteCertificate(certificate: Certificate)
    
    @Query("DELETE FROM certificates WHERE id = :id")
    suspend fun deleteCertificateById(id: String)
    
    @Query("DELETE FROM certificates WHERE userId = :userId")
    suspend fun deleteAllCertificatesByUserId(userId: String)
    
    @Query("SELECT COUNT(*) FROM certificates WHERE userId = :userId")
    suspend fun getCertificateCount(userId: String): Int
}
