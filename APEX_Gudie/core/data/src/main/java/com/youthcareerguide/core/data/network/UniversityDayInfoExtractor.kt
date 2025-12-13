package com.youthcareerguide.core.data.network

import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.database.dao.UniversityDao
import android.util.Log

/**
 * 大學日數信息提取器
 * 從生成的大學資訊中提取實際的日數信息
 */
class UniversityDayInfoExtractor(
    private val universityDao: UniversityDao
) {
    
    /**
     * 從大學資訊文本中提取日數信息
     * @param university 大學對象
     * @param infoText 包含日數信息的大學資訊文本
     * @return 提取的日數信息
     */
    suspend fun extractDayInfo(university: University, infoText: String): DayInfo? {
        return try {
            val dayInfo = DayInfo()
            
            // 提取建校年份
            val foundedYearPattern = Regex("建校於(\\d{4})年|建校(\\d{4})年|創立於(\\d{4})年|創立(\\d{4})年|成立於(\\d{4})年|成立(\\d{4})年")
            val foundedYearMatch = foundedYearPattern.find(infoText)
            if (foundedYearMatch != null) {
                val year = foundedYearMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (year != null && year in 1800..2025) {
                    dayInfo.foundedYear = year
                }
            }
            
            // 提取學制年數
            val academicYearsPattern = Regex("(\\d+)年制|(\\d+)年學制|(\\d+)年大學|(\\d+)年本科")
            val academicYearsMatch = academicYearsPattern.find(infoText)
            if (academicYearsMatch != null) {
                val years = academicYearsMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (years != null && years in 1..8) {
                    dayInfo.academicYears = years
                }
            }
            
            // 提取學期制度
            val semestersPattern = Regex("(\\d+)學期制|(\\d+)學期|每學年(\\d+)學期")
            val semestersMatch = semestersPattern.find(infoText)
            if (semestersMatch != null) {
                val semesters = semestersMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (semesters != null && semesters in 1..4) {
                    dayInfo.semestersPerYear = semesters
                }
            }
            
            // 提取畢業學分
            val creditsPattern = Regex("(\\d+)學分|(\\d+)個學分|畢業需(\\d+)學分|修滿(\\d+)學分")
            val creditsMatch = creditsPattern.find(infoText)
            if (creditsMatch != null) {
                val credits = creditsMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (credits != null && credits in 50..200) {
                    dayInfo.graduationCredits = credits
                }
            }
            
            // 提取課程時數
            val courseHoursPattern = Regex("(\\d+)小時|(\\d+)課時|(\\d+)學時")
            val courseHoursMatch = courseHoursPattern.find(infoText)
            if (courseHoursMatch != null) {
                val hours = courseHoursMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (hours != null && hours in 10..2000) {
                    dayInfo.courseHours = hours
                }
            }
            
            // 提取實習週數
            val internshipPattern = Regex("(\\d+)週實習|實習(\\d+)週|(\\d+)週的實習")
            val internshipMatch = internshipPattern.find(infoText)
            if (internshipMatch != null) {
                val weeks = internshipMatch.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
                if (weeks != null && weeks in 1..52) {
                    dayInfo.internshipWeeks = weeks
                }
            }
            
            // 如果提取到任何日數信息，則保存到數據庫
            if (dayInfo.hasAnyInfo()) {
                saveDayInfoToDatabase(university, dayInfo)
                Log.d("DayInfoExtractor", "成功提取 ${university.name} 的日數信息: $dayInfo")
                return dayInfo
            }
            
            null
        } catch (e: Exception) {
            Log.e("DayInfoExtractor", "提取日數信息時發生錯誤: ${e.message}")
            null
        }
    }
    
    /**
     * 保存日數信息到數據庫
     */
    private suspend fun saveDayInfoToDatabase(university: University, dayInfo: DayInfo) {
        try {
            universityDao.updateDayInfoByName(
                name = university.name,
                foundedYear = dayInfo.foundedYear,
                academicYears = dayInfo.academicYears,
                semestersPerYear = dayInfo.semestersPerYear,
                graduationCredits = dayInfo.graduationCredits,
                courseHours = dayInfo.courseHours,
                internshipWeeks = dayInfo.internshipWeeks
            )
            Log.d("DayInfoExtractor", "已保存 ${university.name} 的日數信息到數據庫")
        } catch (e: Exception) {
            Log.e("DayInfoExtractor", "保存日數信息到數據庫失敗: ${e.message}")
        }
    }
    
    /**
     * 批量提取多個大學的日數信息
     */
    suspend fun extractMultipleUniversitiesDayInfo(universities: List<University>): Map<String, DayInfo> {
        val results = mutableMapOf<String, DayInfo>()
        
        for (university in universities) {
            try {
                // 獲取大學的生成資訊
                val savedInfo = universityDao.getUniversityById(university.id)?.generatedInfo
                if (savedInfo != null) {
                    val dayInfo = extractDayInfo(university, savedInfo)
                    if (dayInfo != null) {
                        results[university.name] = dayInfo
                    }
                }
            } catch (e: Exception) {
                Log.e("DayInfoExtractor", "提取 ${university.name} 日數信息失敗: ${e.message}")
            }
        }
        
        return results
    }
}

/**
 * 日數信息數據類
 */
data class DayInfo(
    var foundedYear: Int? = null, // 建校年份
    var academicYears: Int? = null, // 學制年數
    var semestersPerYear: Int? = null, // 每年學期數
    var graduationCredits: Int? = null, // 畢業所需學分
    var courseHours: Int? = null, // 課程時數
    var internshipWeeks: Int? = null // 實習週數
) {
    /**
     * 檢查是否有任何日數信息
     */
    fun hasAnyInfo(): Boolean {
        return foundedYear != null || academicYears != null || semestersPerYear != null ||
               graduationCredits != null || courseHours != null || internshipWeeks != null
    }
    
    /**
     * 獲取日數信息摘要
     */
    fun getSummary(): String {
        val info = mutableListOf<String>()
        
        foundedYear?.let { info.add("建校於${it}年") }
        academicYears?.let { info.add("${it}年制") }
        semestersPerYear?.let { info.add("${it}學期制") }
        graduationCredits?.let { info.add("${it}學分畢業") }
        courseHours?.let { info.add("${it}小時課程") }
        internshipWeeks?.let { info.add("${it}週實習") }
        
        return info.joinToString("、")
    }
}
