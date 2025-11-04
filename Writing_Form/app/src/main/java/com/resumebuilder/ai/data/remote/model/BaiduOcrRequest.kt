package com.resumebuilder.ai.data.remote.model

/**
 * 百度OCR请求
 */
data class BaiduOcrRequest(
    val image: String? = null,           // base64编码的图片（需要urlencode）
    val url: String? = null,              // 图片URL
    val pdf_file: String? = null,         // base64编码的PDF
    val pdf_file_num: String? = null,     // PDF页码
    val language_type: String = "auto_detect",  // 语言类型
    val detect_direction: String = "true",      // 是否检测朝向
    val paragraph: String = "false",            // 是否输出段落信息
    val probability: String = "false"           // 是否返回置信度
)

