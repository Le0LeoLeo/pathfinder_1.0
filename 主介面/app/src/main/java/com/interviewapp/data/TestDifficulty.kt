package com.interviewapp.data

/**
 * 面試難度枚舉
 * 
 * 不同難度模式會影響錄音後的互動流程：
 * - EASY: 文字確認機制 - STT 後顯示預覽，允許重錄
 * - MEDIUM: 標準模式 - 顯示預覽，允許重錄
 * - HARD: 無後悔藥 - 錄音後直接發送，不允許預覽/重錄
 * - REAL: 真實面試 - 同 HARD，模擬真實面試緊張感
 */
enum class TestDifficulty {
    EASY,    // 簡單模式：STT 後顯示文字預覽，確認後才發送 LLM
    MEDIUM,  // 標準模式：顯示錄音預覽，可重錄
    HARD,    // 困難模式：無後悔藥，直接發送
    REAL;    // 真實模式：同 HARD，完全模擬真實面試
    
    /**
     * 是否允許錄音後預覽/重錄
     * HARD 和 REAL 模式不允許
     */
    fun allowsReview(): Boolean = this == EASY || this == MEDIUM
    
    /**
     * 是否需要 STT 文字確認（僅 EASY 模式）
     * EASY 模式會先顯示 STT 結果讓用戶確認
     */
    fun requiresTextConfirmation(): Boolean = this == EASY
    
    /**
     * 是否為高壓模式（HARD 或 REAL）
     */
    fun isHighPressure(): Boolean = this == HARD || this == REAL
}


