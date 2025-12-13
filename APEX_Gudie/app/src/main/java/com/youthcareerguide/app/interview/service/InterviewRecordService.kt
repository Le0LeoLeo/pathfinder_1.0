package com.youthcareerguide.app.interview.service

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.app.interview.data.InterviewRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class InterviewRecordService(context: Context) {

    private val appContext = context.applicationContext
    private val sharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val recordType = object : TypeToken<List<InterviewRecord>>() {}.type

    suspend fun getAllRecords(): List<InterviewRecord> = withContext(Dispatchers.IO) {
        readRecords()
    }

    suspend fun saveRecord(
        score: Int,
        durationMillis: Long,
        notes: String = "",
        partScores: Map<String, Int> = emptyMap()
    ): Result<InterviewRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val currentRecords = readRecords().toMutableList()
            val record = InterviewRecord(
                id = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                overallScore = score,
                durationMillis = durationMillis,
                notes = notes,
                partScores = partScores
            )
            currentRecords.add(record)
            writeRecords(currentRecords)
            record
        }
    }
    
    /**
     * 获取上次有分数的记录（用于0分对比）
     * 返回最近一次 overallScore > 0 的记录
     */
    suspend fun getLastNonZeroRecord(): InterviewRecord? = withContext(Dispatchers.IO) {
        readRecords()
            .filter { it.overallScore > 0 }
            .maxByOrNull { it.timestamp }
    }
    
    /**
     * 获取最近一次记录（用于正常对比）
     */
    suspend fun getLastRecord(): InterviewRecord? = withContext(Dispatchers.IO) {
        readRecords()
            .maxByOrNull { it.timestamp }
    }

    suspend fun overwriteRecords(records: List<InterviewRecord>): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching { writeRecords(records) }
        }

    suspend fun clearRecords(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            sharedPreferences.edit().remove(KEY_RECORDS).apply()
        }
    }

    private fun readRecords(): List<InterviewRecord> {
        val json = sharedPreferences.getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            gson.fromJson<List<InterviewRecord>>(json, recordType)
        }.getOrElse {
            emptyList()
        }
    }

    private fun writeRecords(records: List<InterviewRecord>) {
        val json = gson.toJson(records, recordType)
        sharedPreferences.edit()
            .putString(KEY_RECORDS, json)
            .apply()
    }

    private companion object {
        private const val PREFS_NAME = "interview_records_store"
        private const val KEY_RECORDS = "records"
    }
}


