package com.youthcareerguide.core.data.database

import com.youthcareerguide.core.data.model.University

/**
 * 大學日數信息示例數據
 * 展示如何為大學添加實際的日數信息
 */
object UniversityDayInfoExamples {
    
    /**
     * 獲取包含日數信息的大學示例
     */
    fun getUniversitiesWithDayInfo(): List<University> {
        return listOf(
            // 清華大學 - 包含完整的日數信息
            University(
                name = "清華大學",
                city = "北京市",
                ranking = 1,
                tuition = 8000,
                foundedYear = 1911, // 建校於1911年
                academicYears = 4, // 4年制
                semestersPerYear = 2, // 2學期制
                graduationCredits = 140, // 140學分畢業
                courseHours = 1200, // 1200小時課程
                internshipWeeks = 8, // 8週實習
                detailedInfo = "清華大學建校於1911年，是中國頂尖的綜合性大學。採用4年制本科教育，每學年2學期制，畢業需修滿140學分，總課程時數約1200小時，包含8週實習。"
            ),
            
            // 北京大學 - 包含部分日數信息
            University(
                name = "北京大學",
                city = "北京市",
                ranking = 2,
                tuition = 8000,
                foundedYear = 1898, // 建校於1898年
                academicYears = 4, // 4年制
                graduationCredits = 130, // 130學分畢業
                detailedInfo = "北京大學建校於1898年，是中國歷史最悠久的大學之一。採用4年制本科教育，畢業需修滿130學分。"
            ),
            
            // 香港大學 - 包含學期制度信息
            University(
                name = "香港大學",
                city = "香港",
                ranking = 3,
                tuition = 150000,
                foundedYear = 1911, // 建校於1911年
                academicYears = 4, // 4年制
                semestersPerYear = 2, // 2學期制
                graduationCredits = 120, // 120學分畢業
                detailedInfo = "香港大學建校於1911年，是香港最古老的大學。採用4年制本科教育，每學年2學期制，畢業需修滿120學分。"
            ),
            
            // 台灣大學 - 包含實習信息
            University(
                name = "台灣大學",
                city = "台北市",
                ranking = 4,
                tuition = 60000,
                foundedYear = 1928, // 建校於1928年
                academicYears = 4, // 4年制
                graduationCredits = 128, // 128學分畢業
                internshipWeeks = 12, // 12週實習
                detailedInfo = "台灣大學建校於1928年，是台灣最頂尖的大學。採用4年制本科教育，畢業需修滿128學分，包含12週實習。"
            ),
            
            // 復旦大學 - 包含課程時數信息
            University(
                name = "復旦大學",
                city = "上海市",
                ranking = 5,
                tuition = 8000,
                foundedYear = 1905, // 建校於1905年
                academicYears = 4, // 4年制
                graduationCredits = 135, // 135學分畢業
                courseHours = 1100, // 1100小時課程
                detailedInfo = "復旦大學建校於1905年，是上海最著名的大學。採用4年制本科教育，畢業需修滿135學分，總課程時數約1100小時。"
            )
        )
    }
    
    /**
     * 獲取日數信息摘要
     */
    fun getDayInfoSummary(): Map<String, String> {
        return mapOf(
            "建校歷史" to "各校建校年份從1898年到1928年不等，歷史悠久",
            "學制" to "所有大學均採用4年制本科教育",
            "學期制度" to "大部分大學採用2學期制",
            "畢業學分" to "畢業所需學分從120到140學分不等",
            "課程時數" to "總課程時數約1100-1200小時",
            "實習週數" to "實習週數從8到12週不等"
        )
    }
    
    /**
     * 獲取日數信息統計
     */
    fun getDayInfoStatistics(): Map<String, Any> {
        val universities = getUniversitiesWithDayInfo()
        
        return mapOf(
            "總大學數" to universities.size,
            "有建校年份信息的大學" to universities.count { it.foundedYear != null },
            "有學制信息的大學" to universities.count { it.academicYears != null },
            "有學期制度信息的大學" to universities.count { it.semestersPerYear != null },
            "有畢業學分信息的大學" to universities.count { it.graduationCredits != null },
            "有課程時數信息的大學" to universities.count { it.courseHours != null },
            "有實習週數信息的大學" to universities.count { it.internshipWeeks != null },
            "平均建校年份" to universities.filter { it.foundedYear != null }.map { it.foundedYear!! }.average(),
            "平均畢業學分" to universities.filter { it.graduationCredits != null }.map { it.graduationCredits!! }.average(),
            "平均課程時數" to universities.filter { it.courseHours != null }.map { it.courseHours!! }.average(),
            "平均實習週數" to universities.filter { it.internshipWeeks != null }.map { it.internshipWeeks!! }.average()
        )
    }
}
