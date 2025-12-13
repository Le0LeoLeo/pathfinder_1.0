package com.youthcareerguide.feature.resume.config

/**
 * API配置
 * 存储第三方服务的API密钥
 */
object ApiConfig {
    
    /**
     * 百度千帆文心4.0 API配置
     */
    object Qianfan {
        // TODO: 从安全存储或配置文件中读取
        const val API_KEY = "YOUR_QIANFAN_API_KEY"
        const val SECRET_KEY = "YOUR_QIANFAN_SECRET_KEY"
    }
    
    /**
     * 百度OCR API配置
     */
    object BaiduOcr {
        // TODO: 从安全存储或配置文件中读取
        const val API_KEY = "YOUR_BAIDU_OCR_API_KEY"
        const val SECRET_KEY = "YOUR_BAIDU_OCR_SECRET_KEY"
    }
    
    /**
     * 其他配置
     */
    object General {
        // PDF生成配置
        const val PDF_OUTPUT_DIR = "resumes/pdf"
        
        // 图片压缩质量（0-100）
        const val IMAGE_COMPRESSION_QUALITY = 85
        
        // 最大图片大小（字节）
        const val MAX_IMAGE_SIZE = 4 * 1024 * 1024  // 4MB
        
        // OCR识别超时时间（毫秒）
        const val OCR_TIMEOUT = 30000
        
        // AI优化超时时间（毫秒）
        const val AI_TIMEOUT = 30000
    }
}


