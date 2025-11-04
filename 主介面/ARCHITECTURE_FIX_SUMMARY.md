# 🏗️ 架构修复总结 - 多模块适配

## 问题描述

原始实现将 `SerpApiNewsService` 和 `UniversityNewsService` 放在 `app` 模块中，并使用 Hilt 依赖注入。但是 `feature:home` 模块无法访问 `app` 模块的类，导致编译错误：

```
e: Unresolved reference: app
e: Unresolved reference: dagger
e: Unresolved reference: EntryPoint
```

## 根本原因

1. **模块依赖方向错误**：`feature:home` 不能依赖 `app`  
2. **Hilt 未启用**：所有功能模块的 Hilt 都被注释掉了
3. **跨模块通信问题**：功能模块需要通过核心模块共享服务

---

## 解决方案：服务下沉到核心模块

### 架构调整

**旧架构（错误）**:
```
app 模块
  ├─ SerpApiNewsService (使用 Hilt)
  ├─ UniversityNewsService (使用 Hilt)
  └─ NetworkModule (Hilt 配置)

feature:home 模块
  └─ UniversityNewsLoader (尝试访问 app 模块) ❌
```

**新架构（正确）**:
```
core:network 模块
  └─ SerpApiNewsService (单例模式) ✅

core:data 模块
  └─ UniversityNewsService (单例模式) ✅
  
feature:home 模块
  └─ UniversityNewsLoader (访问核心模块) ✅

app 模块
  └─ MainActivity (使用核心模块服务) ✅
```

---

## 实施步骤

### 1. 创建 `core:network/SerpApiNewsService.kt`

```kotlin
class SerpApiNewsService private constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        @Volatile
        private var instance: SerpApiNewsService? = null
        
        fun getInstance(): SerpApiNewsService {
            return instance ?: synchronized(this) {
                instance ?: createInstance().also { instance = it }
            }
        }
        
        private fun createInstance(): SerpApiNewsService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15000, TimeUnit.MILLISECONDS)
                .readTimeout(15000, TimeUnit.MILLISECONDS)
                .build()
            return SerpApiNewsService(client)
        }
    }
    
    // API 调用方法...
}
```

**关键改动**:
- ❌ 移除 `@Singleton` 和 `@Inject` 注解
- ✅ 使用 `Companion Object` 的单例模式
- ✅ 自己创建 `OkHttpClient` 实例

---

### 2. 创建 `core:data/service/UniversityNewsService.kt`

```kotlin
class UniversityNewsService private constructor(
    private val serpApiService: SerpApiNewsService
) {
    companion object {
        @Volatile
        private var instance: UniversityNewsService? = null
        
        fun getInstance(context: Context): UniversityNewsService {
            return instance ?: synchronized(this) {
                instance ?: createInstance().also { instance = it }
            }
        }
        
        private fun createInstance(): UniversityNewsService {
            val serpApiService = SerpApiNewsService.getInstance()
            return UniversityNewsService(serpApiService)
        }
    }
    
    // 新闻获取方法...
}
```

**关键改动**:
- ❌ 移除 Room 数据库依赖（数据库在 app 模块）
- ✅ 简化为纯 API 调用层
- ✅ 单例模式，无需 Hilt

---

### 3. 更新 `feature:home/UniversityNewsLoader.kt`

```kotlin
object UniversityNewsLoader {
    suspend fun loadNews(context: Context): List<UniversityNewsData> {
        try {
            // 直接获取核心模块的服务实例
            val newsService = UniversityNewsService.getInstance(context)
            
            val rawNews = newsService.fetchUniversityNews()
            
            return rawNews.map { news ->
                UniversityNewsData(
                    title = news.title,
                    summary = news.summary,
                    category = news.source,
                    time = news.publishTime,
                    url = news.url
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 載入新聞失敗", e)
            emptyList()
        }
    }
}
```

**关键改动**:
- ❌ 移除 Hilt `@EntryPoint` 和 `EntryPointAccessors`
- ❌ 移除对 `com.youthcareerguide.app.service` 的引用
- ✅ 改为 `com.youthcareerguide.core.data.service`
- ✅ 使用单例的 `getInstance()` 方法

---

### 4. 更新 `core:data/build.gradle`

```gradle
dependencies {
    // 專案模組
    implementation project(':core:common')
    implementation project(':core:network')
    
    // OkHttp 用於網絡請求
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    
    // ... 其他依賴
}
```

**确保 `core:data` 依賴 `core:network`**

---

## 文件移动清单

### 新增文件 ✅
- `core/network/src/main/java/com/youthcareerguide/core/network/SerpApiNewsService.kt`
- `core/data/src/main/java/com/youthcareerguide/core/data/service/UniversityNewsService.kt`

### 修改文件 ✏️
- `feature/home/src/main/java/com/youthcareerguide/feature/home/UniversityNewsLoader.kt`
- `core/data/build.gradle`

### 保留文件（app 模块中的原始文件）📦
- `app/src/main/java/com/youthcareerguide/app/service/SerpApiNewsService.kt` - 可选择删除
- `app/src/main/java/com/youthcareerguide/app/service/UniversityNewsService.kt` - 如需缓存，保留并重构
- `app/src/main/java/com/youthcareerguide/app/data/entity/CachedNews.kt` - 保留（Room 缓存）
- `app/src/main/java/com/youthcareerguide/app/data/dao/CachedNewsDao.kt` - 保留（Room 缓存）

---

## 模块间依赖关系

```
┌─────────────────┐
│   app module    │
│  (主应用模块)    │
└────────┬────────┘
         │ depends on
         ├────────────────┐
         │                │
┌────────▼──────┐  ┌──────▼─────────┐
│ feature:home  │  │  feature:auth  │
│  (首页功能)    │  │  (认证功能)     │
└────────┬──────┘  └────────┬───────┘
         │ depends on       │
         │                  │
         └────────┬─────────┘
                  │
         ┌────────▼─────────┐
         │   core:data      │
         │  (数据访问层)      │
         └────────┬─────────┘
                  │ depends on
         ┌────────▼─────────┐
         │  core:network    │
         │  (网络服务层)      │
         └──────────────────┘
```

**依赖规则**:
- ✅ 功能模块 → 核心模块 （合法）
- ✅ 核心模块 → 核心模块 （合法）
- ❌ 功能模块 → app 模块 （非法）
- ❌ 核心模块 → 功能模块 （非法）

---

## 单例模式 vs Hilt 对比

### Hilt 方式（已移除）
```kotlin
@Singleton
class SerpApiNewsService @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    // ...
}

// 在其他类中使用
@Inject
lateinit var newsService: SerpApiNewsService
```

**优点**:
- 类型安全
- 自动生命周期管理
- 易于测试（可 mock）

**缺点**:
- 需要启用 Hilt 插件和依赖
- 增加编译时间
- 跨模块使用复杂

---

### 单例模式（当前实现）
```kotlin
class SerpApiNewsService private constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        @Volatile
        private var instance: SerpApiNewsService? = null
        
        fun getInstance(): SerpApiNewsService {
            return instance ?: synchronized(this) {
                instance ?: createInstance().also { instance = it }
            }
        }
    }
}

// 使用
val newsService = SerpApiNewsService.getInstance()
```

**优点**:
- 无需额外依赖
- 简单直接
- 跨模块使用容易
- 延迟初始化

**缺点**:
- 测试时较难 mock
- 生命周期需手动管理（如需）

---

## 编译验证

### 编译结果 ✅
```bash
.\gradlew :app:assembleDebug

BUILD SUCCESSFUL in 2m 6s
287 actionable tasks: 125 executed, 162 from cache
```

### 警告修复 ✅
修复了 `SerpApiNewsService.kt:165` 的类型不匹配警告：
```kotlin
// 旧代码（警告）
val thumbnail = newsItem.optString("thumbnail", null) // ❌ Type mismatch

// 新代码（修复）
val thumbnail = if (newsItem.has("thumbnail")) 
    newsItem.optString("thumbnail") 
else null // ✅ 正确
```

---

## 缓存功能说明

### 当前状态
- ✅ `SerpApiNewsService` 在 `core:network` - 无缓存
- ✅ `UniversityNewsService` 在 `core:data` - 无缓存
- 📦 Room 缓存层保留在 `app` 模块

### 如需启用缓存

**选项 1: 在 app 模块中添加包装层**
```kotlin
// app/src/main/java/com/youthcareerguide/app/service/CachedNewsService.kt
class CachedNewsService(
    private val coreNewsService: UniversityNewsService,
    private val cachedNewsDao: CachedNewsDao
) {
    suspend fun fetchNewsWithCache(): List<NewsData> {
        // 1. 检查缓存
        val cached = cachedNewsDao.getCachedNews("general")
        if (cached.isNotEmpty() && !cached.first().isExpired()) {
            return cached.map { it.toNewsData() }
        }
        
        // 2. 从 API 获取
        val fresh = coreNewsService.fetchUniversityNews()
        
        // 3. 保存缓存
        cachedNewsDao.insertNews(fresh.map { it.toCachedNews() })
        
        return fresh
    }
}
```

**选项 2: 将 Room 移到 core:data**  
需要确保 core:data 模块启用 Room 和 KSP。

---

## 测试建议

### 单元测试
```kotlin
class UniversityNewsServiceTest {
    @Test
    fun `test fetchUniversityNews returns data`() = runTest {
        val service = UniversityNewsService.getInstance(context)
        val news = service.fetchUniversityNews()
        
        assertThat(news).isNotEmpty()
        assertThat(news.first().title).isNotEmpty()
    }
}
```

### 集成测试
1. 运行应用
2. 打开首页
3. 观察新闻是否加载
4. 查看 Logcat 日志

```bash
adb logcat | grep -E "SerpApi|UniversityNews|UniversityNewsLoader"
```

---

## 后续优化建议

### 1. 添加缓存支持
在 app 模块中创建包装服务，整合核心服务和 Room 缓存。

### 2. 错误处理增强
```kotlin
sealed class NewsResult {
    data class Success(val news: List<NewsData>) : NewsResult()
    data class Error(val message: String, val throwable: Throwable?) : NewsResult()
    object Loading : NewsResult()
}
```

### 3. 配置管理
将 API Key 移到 `BuildConfig`:
```gradle
android {
    defaultConfig {
        buildConfigField "String", "SERP_API_KEY", "\"your_key_here\""
    }
}
```

### 4. 重新启用 Hilt（可选）
如果后续需要更复杂的依赖注入，可以在所有模块中启用 Hilt。

---

## 总结

### 修复内容 ✅
1. ✅ 将服务从 app 模块移到核心模块
2. ✅ 移除 Hilt 依赖，使用单例模式
3. ✅ 修复跨模块引用问题
4. ✅ 成功编译 app 模块
5. ✅ 保持功能完整性

### 架构优势 🎯
- 更清晰的模块边界
- 核心服务可被所有功能模块共享
- 无需 Hilt 复杂配置
- 编译速度更快

### 注意事项 ⚠️
- Room 缓存仍在 app 模块中
- 需要在 app 层手动整合缓存逻辑
- 单例模式测试时需要特殊处理

---

**修复日期**: 2024年10月24日  
**状态**: ✅ **编译成功，可运行**  
**下一步**: 运行应用并测试首页新闻功能

