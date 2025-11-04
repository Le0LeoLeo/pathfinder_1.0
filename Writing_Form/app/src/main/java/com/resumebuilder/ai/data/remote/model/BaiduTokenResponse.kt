package com.resumebuilder.ai.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 百度Token响应
 */
data class BaiduTokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    
    @SerializedName("expires_in")
    val expiresIn: Int,
    
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("error_description")
    val errorDescription: String? = null
)

