package com.youthcareerguide.core.data.firebase

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 路徑映射配置載入器
 * 
 * 從 JSON 配置文件或代碼中載入路徑映射規則
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-26
 */
@Singleton
class PathMappingConfigLoader @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "PathMappingLoader"
        private const val CONFIG_FILE = "firebase_path_mapping.json"
    }
    
    /**
     * 從 assets 載入配置
     */
    fun loadFromAssets(fileName: String = CONFIG_FILE): PathMappingConfig {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use {
                it.readText()
            }
            parseConfig(jsonString)
        } catch (e: IOException) {
            Log.w(TAG, "無法載入配置文件：$fileName，使用預設配置", e)
            PathMappingConfig.default()
        }
    }
    
    /**
     * 解析 JSON 配置
     */
    private fun parseConfig(jsonString: String): PathMappingConfig {
        try {
            val jsonObject = JSONObject(jsonString)
            val mappingsArray = jsonObject.getJSONArray("mappings")
            
            val mappings = mutableListOf<PathMapping>()
            
            for (i in 0 until mappingsArray.length()) {
                val mappingObj = mappingsArray.getJSONObject(i)
                
                // 只載入啟用的映射
                val enabled = mappingObj.optBoolean("enabled", true)
                if (!enabled) continue
                
                val mapping = PathMapping(
                    appPath = mappingObj.getString("appPath"),
                    firebasePath = mappingObj.getString("firebasePath"),
                    description = mappingObj.optString("description", "")
                )
                
                mappings.add(mapping)
            }
            
            Log.i(TAG, "成功載入 ${mappings.size} 條路徑映射規則")
            return PathMappingConfig(mappings)
            
        } catch (e: Exception) {
            Log.e(TAG, "解析配置失敗", e)
            return PathMappingConfig.default()
        }
    }
    
    /**
     * 從環境變數載入配置
     */
    fun loadFromEnvironment(env: String): PathMappingConfig {
        // 根據環境載入不同的配置
        return when (env.lowercase()) {
            "development", "dev" -> loadDevelopmentConfig()
            "production", "prod" -> loadProductionConfig()
            "testing", "test" -> loadTestingConfig()
            else -> PathMappingConfig.default()
        }
    }
    
    private fun loadDevelopmentConfig(): PathMappingConfig {
        return PathMappingConfig.custom(
            PathMapping("universities", "dev_uni", "開發環境大學資料"),
            PathMapping("app/users", "dev_users/data", "開發環境用戶資料")
        )
    }
    
    private fun loadProductionConfig(): PathMappingConfig {
        return PathMappingConfig.custom(
            PathMapping("universities", "uni", "生產環境大學資料"),
            PathMapping("app/users", "users/data", "生產環境用戶資料")
        )
    }
    
    private fun loadTestingConfig(): PathMappingConfig {
        return PathMappingConfig.custom(
            PathMapping("universities", "test_uni", "測試環境大學資料"),
            PathMapping("app/users", "test_users/data", "測試環境用戶資料")
        )
    }
}

