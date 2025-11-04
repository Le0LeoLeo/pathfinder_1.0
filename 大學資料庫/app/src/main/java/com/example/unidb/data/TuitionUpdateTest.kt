package com.example.unidb.data

import org.json.JSONObject

/**
 * 學費更新功能測試類
 * 用於驗證 AI 學費更新功能是否正常工作
 */
object TuitionUpdateTest {
    
    fun testTuitionUpdateTools() {
        println("=== 測試學費更新工具 ===")
        
        // 測試工具定義
        val tools = TuitionUpdateTools.getAllTools()
        println("工具數量: ${tools.size}")
        tools.forEachIndexed { index, tool ->
            println("工具 $index: ${tool["type"]}")
        }
        
        // 測試參數解析
        val updateArgs = """{
            "university_name": "國立台灣大學",
            "new_tuition": 55000,
            "currency": "TWD",
            "reason": "2024年學費調整"
        }"""
        
        val updateRequest = TuitionUpdateTools.parseTuitionUpdateArguments(updateArgs)
        if (updateRequest != null) {
            println("✅ 學費更新請求解析成功:")
            println("  大學: ${updateRequest.universityName}")
            println("  新學費: ${updateRequest.newTuition} ${updateRequest.currency}")
            println("  原因: ${updateRequest.reason}")
        } else {
            println("❌ 學費更新請求解析失敗")
        }
        
        val searchArgs = """{
            "university_name": "香港大學",
            "search_terms": ["學費", "tuition", "2024"]
        }"""
        
        val searchRequest = TuitionUpdateTools.parseTuitionSearchArguments(searchArgs)
        if (searchRequest != null) {
            println("✅ 學費搜尋請求解析成功:")
            println("  大學: ${searchRequest.universityName}")
            println("  搜尋詞: ${searchRequest.searchTerms}")
        } else {
            println("❌ 學費搜尋請求解析失敗")
        }
    }
    
    fun testCurrencyConversion() {
        println("\n=== 測試貨幣轉換 ===")
        
        val testCases = listOf(
            Triple(50000, "TWD", "新台幣"),
            Triple(120000, "HKD", "港幣"),
            Triple(60000, "MOP", "澳門幣"),
            Triple(8000, "CNY", "人民幣")
        )
        
        testCases.forEach { (amount, currency, name) ->
            val converted = convertToCNY(amount, currency)
            println("$amount $name -> $converted 人民幣")
        }
    }
    
    private fun convertToCNY(amount: Int, currency: String): Int {
        return when (currency) {
            "CNY" -> amount
            "TWD" -> (amount * 0.23).toInt()
            "HKD" -> (amount * 0.92).toInt()
            "MOP" -> (amount * 0.89).toInt()
            else -> amount
        }
    }
    
    fun runAllTests() {
        println("開始測試 AI 學費更新功能...")
        testTuitionUpdateTools()
        testCurrencyConversion()
        println("\n✅ 所有測試完成！")
    }
}
