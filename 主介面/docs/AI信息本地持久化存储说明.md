# AI 信息本地持久化存储说明

## 📋 概述

为了解决 AI 生成的信息（千帆 AI 入学信息和 DeepSeek AI 学科优势分析）在应用关闭后丢失的问题，实现了基于 **SharedPreferences** 的本地持久化存储机制。

## 🎯 解决的问题

### 之前的问题
- ❌ AI 信息只保存在**内存缓存**中
- ❌ 应用关闭或重启后，所有 AI 信息丢失
- ❌ 用户需要重新调用 AI 服务生成信息（每次 5-10 秒）
- ❌ 浪费 AI API 调用次数和成本

### 现在的解决方案
- ✅ AI 信息保存在**本地存储**中（SharedPreferences）
- ✅ 应用关闭或重启后，AI 信息仍然存在
- ✅ 用户重新进入时，秒速载入之前生成的 AI 信息
- ✅ 节省 AI API 调用次数和成本

## 🏗️ 架构设计

### 核心组件

#### 1. **UniversityAICache** - AI 信息缓存管理器

位置：`feature/university/src/main/java/com/youthcareerguide/feature/university/UniversityAICache.kt`

**功能：**
- 保存千帆 AI 入学信息到本地
- 保存 DeepSeek AI 学科优势分析到本地
- 从本地加载 AI 信息
- 检查缓存有效期（7 天）
- 清除过期或无效的缓存

**主要方法：**

```kotlin
// 保存千帆 AI 入学信息
fun saveAdmissionInfo(universityId: String, admissionInfo: AdmissionInfoResponse)

// 保存 DeepSeek AI 学科优势分析
fun saveDepartmentAdvantages(universityId: String, advantages: String)

// 获取千帆 AI 入学信息
fun getAdmissionInfo(universityId: String): AdmissionInfoResponse?

// 获取 DeepSeek AI 学科优势分析
fun getDepartmentAdvantages(universityId: String): String?

// 清除指定大学的所有 AI 信息
fun clearUniversityAICache(universityId: String)

// 清除所有 AI 缓存
fun clearAllCache()
```

#### 2. **UniversityDetailViewModel** - 集成本地缓存

**更新内容：**
- 注入 `UniversityAICache`
- 在 `loadFromCache()` 中从本地加载 AI 信息
- 在 `saveToCache()` 中保存 AI 信息到本地
- 在 AI 功能方法中自动触发本地保存

## 🔄 工作流程

### 1. **首次使用 AI 功能**

```
用户点击「AI智能获取入学信息」
  ↓
调用千帆 AI 服务（5-10 秒）
  ↓
获取 AI 生成的信息
  ↓
更新 UI 显示
  ↓
保存到内存缓存
  ↓
✨ 保存到本地存储（SharedPreferences）
  ↓
完成
```

**日志输出：**
```
🤖 开始使用千帆AI获取入学信息
   大学 ID: university_001
   大学名称: 台湾大学
   年份: 2024
✅ AI入学信息获取成功
💾 数据已保存到内存缓存
   ✅ 已保存千帆AI入学信息到本地存储
```

### 2. **再次进入同一大学（应用未关闭）**

```
用户进入大学详情页
  ↓
检查内存缓存 → 有效
  ↓
从内存缓存载入（< 0.1 秒）
  ↓
显示 AI 信息
```

**日志输出：**
```
✨ 从内存缓存载入数据
   ✅ 已载入千帆AI入学信息（来自内存缓存）
   ✅ 已载入DeepSeek AI学科优势分析（来自内存缓存）
```

### 3. **应用关闭后重新打开**

```
用户重新打开应用 → 进入大学详情页
  ↓
检查内存缓存 → 为空（应用重启）
  ↓
从 Firebase 载入基本资料（2-3 秒）
  ↓
✨ 从本地存储载入 AI 信息（< 0.1 秒）
  ↓
显示完整信息（包括 AI 信息）
```

**日志输出：**
```
🔍 开始载入大学详情
   大学 ID: university_001
📥 正在从 Firebase 载入大学基本资料...
✅ 大学资料载入成功: 台湾大学
   ✅ 已载入千帆AI入学信息（来自本地存储）
   ✅ 已载入DeepSeek AI学科优势分析（来自本地存储）
```

## 💾 数据存储格式

### SharedPreferences 键名格式

```kotlin
// 千帆 AI 入学信息
Key: "ai_admission_info_{universityId}"
Value: JSON 字符串（AdmissionInfoResponse 对象）

// DeepSeek AI 学科优势分析
Key: "ai_department_advantages_{universityId}"
Value: 文本字符串

// 时间戳
Key: "ai_timestamp_ai_admission_info_{universityId}"
Value: Long（毫秒时间戳）
```

### 示例数据

```json
// ai_admission_info_university_001
{
  "admissionInfo": {
    "requirements": "...",
    "scores": {...},
    "specialNotes": "..."
  }
}

// ai_department_advantages_university_001
"台湾大学在工程、医学和社会科学领域享有盛誉..."

// ai_timestamp_ai_admission_info_university_001
1730304000000
```

## ⏰ 缓存有效期

### 设置原因
- **内存缓存**：5 分钟（避免频繁请求 Firebase）
- **本地 AI 缓存**：7 天（AI 信息变化不频繁）

### 为什么 AI 缓存设置为 7 天？

1. **AI 信息相对稳定**
   - 大学的入学要求通常按年度更新
   - 学科优势分析不会频繁变化

2. **节省 API 成本**
   - AI API 通常按次数或 token 收费
   - 较长的缓存期可以大幅减少调用次数

3. **提升用户体验**
   - 用户不需要等待 AI 重新生成
   - 秒速显示之前生成的信息

4. **灵活性**
   - 7 天后自动过期，确保信息不会太旧
   - 用户可以手动刷新获取最新信息

## 📊 性能对比

### 场景对比

| 场景 | 旧方案（内存缓存） | 新方案（本地存储） |
|------|------------------|-------------------|
| 首次使用 AI | 5-10 秒（调用 AI） | 5-10 秒（调用 AI） |
| 再次进入（应用未关闭） | < 0.1 秒（内存） | < 0.1 秒（内存） |
| **应用关闭后重新进入** | **5-10 秒（重新调用 AI）** | **< 0.1 秒（本地载入）** |
| 7 天后重新进入 | 5-10 秒（调用 AI） | 5-10 秒（调用 AI） |

### 关键提升

✨ **应用关闭后的体验提升：从 5-10 秒 → < 0.1 秒（提升 50-100 倍）**

## 🔧 使用示例

### 在 ViewModel 中使用

```kotlin
// 注入 AI 缓存
@HiltViewModel
class UniversityDetailViewModel @Inject constructor(
    private val firebaseRepository: FirebaseUniversityRepository,
    private val qianfanService: QianfanAIService,
    private val aiCache: UniversityAICache  // ✨ 注入
) : ViewModel() {
    
    // 保存 AI 信息到本地
    private fun saveToCache(universityId: String) {
        viewModelScope.launch {
            _aiAdmissionInfo.value?.let { info ->
                aiCache.saveAdmissionInfo(universityId, info)
            }
            
            _aiDepartmentAdvantages.value?.let { advantages ->
                aiCache.saveDepartmentAdvantages(universityId, advantages)
            }
        }
    }
    
    // 从本地加载 AI 信息
    private fun loadFromCache(universityId: String) {
        viewModelScope.launch {
            val localAdmissionInfo = aiCache.getAdmissionInfo(universityId)
            val localDepartmentAdvantages = aiCache.getDepartmentAdvantages(universityId)
            
            if (localAdmissionInfo != null) {
                _aiAdmissionInfo.value = localAdmissionInfo
            }
            
            if (localDepartmentAdvantages != null) {
                _aiDepartmentAdvantages.value = localDepartmentAdvantages
            }
        }
    }
}
```

## 🧪 测试步骤

### 1. 首次使用测试
1. 打开应用，进入任意大学详情页
2. 点击「AI智能获取入学信息」
3. 等待 AI 生成完成（5-10 秒）
4. 查看日志：确认保存到本地存储

### 2. 内存缓存测试
1. 返回大学列表
2. 再次进入同一所大学
3. 验证：AI 信息立即显示（< 0.1 秒）
4. 查看日志：从内存缓存载入

### 3. **本地存储测试（关键）**
1. 完全关闭应用
2. 重新打开应用
3. 进入之前使用过 AI 功能的大学
4. **验证：AI 信息立即显示（< 0.1 秒）**
5. **查看日志：从本地存储载入**

### 4. 过期测试
1. 修改代码中的 `CACHE_VALIDITY_MS` 为较短时间（如 1 分钟）
2. 使用 AI 功能
3. 等待 1 分钟以上
4. 重新进入
5. 验证：缓存已过期，AI 信息为空

### 5. 多大学测试
1. 在多所大学中使用 AI 功能
2. 关闭应用
3. 重新打开应用
4. 依次进入这些大学
5. 验证：每所大学的 AI 信息都能正确载入

## 📝 日志说明

### 保存日志

```
💾 数据已保存到内存缓存
   ✅ 已保存千帆AI入学信息到本地存储
   ✅ 已保存DeepSeek AI学科优势分析到本地存储
```

### 载入日志（从内存）

```
✨ 从内存缓存载入数据
   ✅ 已载入千帆AI入学信息（来自内存缓存）
   ✅ 已载入DeepSeek AI学科优勢分析（来自内存缓存）
```

### 载入日志（从本地）

```
✨ 从内存缓存载入数据
   ✅ 已载入千帆AI入学信息（来自本地存储）
   ✅ 已载入DeepSeek AI学科优势分析（来自本地存储）
```

### 过期日志

```
⏰ 千帆AI入学信息缓存已过期: university_001
⏰ DeepSeek AI学科优势缓存已过期: university_001
```

## 🛠️ 维护和管理

### 清除缓存

```kotlin
// 清除指定大学的 AI 缓存
aiCache.clearUniversityAICache(universityId)

// 清除所有 AI 缓存
aiCache.clearAllCache()
```

### 查看缓存大小

```kotlin
val cacheSizeKB = aiCache.getCacheSize()
Log.d("Cache", "AI 缓存大小: $cacheSizeKB KB")
```

### 在设置页面添加清除缓存功能

```kotlin
// 示例：在设置页面添加按钮
Button(onClick = {
    aiCache.clearAllCache()
    Toast.makeText(context, "已清除所有 AI 缓存", Toast.LENGTH_SHORT).show()
}) {
    Text("清除 AI 缓存")
}
```

## 🎯 优势总结

### 1. **完全持久化**
- ✅ 应用关闭后不丢失
- ✅ 设备重启后仍然存在
- ✅ 7 天内有效

### 2. **极速载入**
- ✅ 从本地载入 < 0.1 秒
- ✅ 无需等待 AI 生成
- ✅ 无缝的用户体验

### 3. **节省成本**
- ✅ 大幅减少 AI API 调用
- ✅ 节省 API 费用
- ✅ 减少网络流量

### 4. **智能管理**
- ✅ 自动检查过期
- ✅ 自动清除无效数据
- ✅ 支持手动清除

### 5. **可靠性**
- ✅ JSON 序列化保证数据完整性
- ✅ 异常处理确保不会崩溃
- ✅ 过期数据自动清除

## 📚 相关文件

- **AI 缓存管理器**: `feature/university/src/main/java/com/youthcareerguide/feature/university/UniversityAICache.kt`
- **ViewModel**: `feature/university/src/main/java/com/youthcareerguide/feature/university/UniversityDetailViewModel.kt`
- **Build 配置**: `feature/university/build.gradle`

## 🎉 最终效果

用户体验流程：

```
第一天：
1. 打开应用，进入台湾大学详情页
2. 点击「AI智能获取入学信息」→ 等待 5-10 秒
3. 点击「AI智能分析学科优势」→ 等待 5-10 秒
4. 查看完毕，关闭应用

第二天（第三天...第七天）：
1. 打开应用，进入台湾大学详情页
2. ✨ 所有 AI 信息立即显示（< 0.1 秒）
3. ✨ 无需等待，无需重新生成
4. ✨ 完美的用户体验！

第八天：
1. 打开应用，进入台湾大学详情页
2. AI 信息为空（缓存已过期）
3. 可以重新点击按钮生成最新信息
```

---

**实现日期：** 2024-10-30  
**作者：** Youth Career Guide Team  
**版本：** 3.0.0  
**更新内容：** 添加基于 SharedPreferences 的本地持久化存储

