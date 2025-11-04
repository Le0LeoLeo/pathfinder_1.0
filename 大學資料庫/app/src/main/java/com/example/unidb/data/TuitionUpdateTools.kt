package com.example.unidb.data

import org.json.JSONObject

object TuitionUpdateTools {
    
    // 定義學費更新工具
    val tuitionUpdateTool = mapOf(
        "type" to "function",
        "function" to mapOf(
            "name" to "update_tuition",
            "description" to "更新指定大學的學費資訊",
            "parameters" to mapOf(
                "type" to "object",
                "properties" to mapOf(
                    "university_name" to mapOf(
                        "type" to "string",
                        "description" to "大學名稱"
                    ),
                    "new_tuition" to mapOf(
                        "type" to "integer",
                        "description" to "新的學費金額（以人民幣為單位）"
                    ),
                    "currency" to mapOf(
                        "type" to "string",
                        "description" to "貨幣單位",
                        "enum" to listOf("CNY", "TWD", "HKD", "MOP")
                    ),
                    "reason" to mapOf(
                        "type" to "string",
                        "description" to "更新學費的原因"
                    )
                ),
                "required" to listOf("university_name", "new_tuition", "currency")
            )
        )
    )
    
    // 定義學費查詢工具
    val tuitionSearchTool = mapOf(
        "type" to "function",
        "function" to mapOf(
            "name" to "search_tuition_info",
            "description" to "使用網路搜尋指定大學的最新學費資訊",
            "parameters" to mapOf(
                "type" to "object",
                "properties" to mapOf(
                    "university_name" to mapOf(
                        "type" to "string",
                        "description" to "大學名稱"
                    ),
                    "search_terms" to mapOf(
                        "type" to "array",
                        "items" to mapOf("type" to "string"),
                        "description" to "額外的搜尋關鍵詞"
                    )
                ),
                "required" to listOf("university_name")
            )
        )
    )
    
    // 定義排名查詢工具
    val rankingSearchTool = mapOf(
        "type" to "function",
        "function" to mapOf(
            "name" to "search_ranking_info",
            "description" to "使用網路搜尋指定大學的最新排名資訊",
            "parameters" to mapOf(
                "type" to "object",
                "properties" to mapOf(
                    "university_name" to mapOf(
                        "type" to "string",
                        "description" to "大學名稱"
                    ),
                    "year" to mapOf(
                        "type" to "string",
                        "description" to "排名年份，預設為 2025"
                    )
                ),
                "required" to listOf("university_name")
            )
        )
    )
    
    // 獲取所有工具列表
    fun getAllTools(): List<Map<String, Any>> {
        return listOf(tuitionUpdateTool, tuitionSearchTool, rankingSearchTool)
    }
    
    // 解析工具調用參數
    fun parseTuitionUpdateArguments(arguments: String): TuitionUpdateRequest? {
        return try {
            val json = JSONObject(arguments)
            TuitionUpdateRequest(
                universityName = json.getString("university_name"),
                newTuition = json.getInt("new_tuition"),
                currency = json.getString("currency"),
                reason = json.optString("reason", "")
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun parseTuitionSearchArguments(arguments: String): TuitionSearchRequest? {
        return try {
            val json = JSONObject(arguments)
            val searchTerms = mutableListOf<String>()
            val searchArray = json.optJSONArray("search_terms")
            if (searchArray != null) {
                for (i in 0 until searchArray.length()) {
                    searchTerms.add(searchArray.getString(i))
                }
            }
            TuitionSearchRequest(
                universityName = json.getString("university_name"),
                searchTerms = searchTerms
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun parseRankingSearchArguments(arguments: String): RankingSearchRequest? {
        return try {
            val json = JSONObject(arguments)
            RankingSearchRequest(
                universityName = json.getString("university_name"),
                year = json.optString("year", "2025")
            )
        } catch (e: Exception) {
            null
        }
    }
}

data class TuitionUpdateRequest(
    val universityName: String,
    val newTuition: Int,
    val currency: String,
    val reason: String
)

data class TuitionSearchRequest(
    val universityName: String,
    val searchTerms: List<String>
)

data class RankingSearchRequest(
    val universityName: String,
    val year: String = "2025"
)
