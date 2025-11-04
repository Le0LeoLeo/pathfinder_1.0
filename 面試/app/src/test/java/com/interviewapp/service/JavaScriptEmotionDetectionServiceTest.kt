package com.interviewapp.service

import com.interviewapp.data.EmotionType
import kotlinx.coroutines.runBlocking
import org.junit.Test

/**
 * JavaScript情緒檢測服務測試
 */
class JavaScriptEmotionDetectionServiceTest {
    
    @Test
    fun testEmotionTypeMapping() {
        // 測試情緒類型映射
        assert(EmotionType.CONFIDENT.displayName == "自信")
        assert(EmotionType.NERVOUS.displayName == "緊張")
        assert(EmotionType.EXCITED.displayName == "興奮")
        assert(EmotionType.NEUTRAL.displayName == "平靜")
    }
    
    @Test
    fun testEmotionTypeFromString() {
        // 測試從字符串創建情緒類型
        assert(EmotionType.fromString("confident") == EmotionType.CONFIDENT)
        assert(EmotionType.fromString("自信") == EmotionType.CONFIDENT)
        assert(EmotionType.fromString("nervous") == EmotionType.NERVOUS)
        assert(EmotionType.fromString("緊張") == EmotionType.NERVOUS)
        assert(EmotionType.fromString("excited") == EmotionType.EXCITED)
        assert(EmotionType.fromString("興奮") == EmotionType.EXCITED)
        assert(EmotionType.fromString("neutral") == EmotionType.NEUTRAL)
        assert(EmotionType.fromString("平靜") == EmotionType.NEUTRAL)
        assert(EmotionType.fromString("unknown") == EmotionType.UNKNOWN)
    }
}
