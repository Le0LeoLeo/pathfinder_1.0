# API 密钥安全配置指南

## ⚠️ 重要说明

为了保护API密钥安全，本项目已将所有硬编码的API密钥移除。请按照以下步骤配置：

## 📝 配置步骤

### 1. 创建 local.properties 文件

在项目根目录下创建 `local.properties` 文件（如果还没有的话）。

### 2. 添加 API 密钥

在 `local.properties` 文件中添加以下内容：

```properties
# Baidu Qianfan API Key
BAIDU_QIANFAN_API_KEY=你的百度千帆API密钥

# DeepSeek API Key  
DEEPSEEK_API_KEY=你的DeepSeek API密钥

# Baidu OCR API Credentials
BAIDU_OCR_API_KEY=你的百度OCR API Key
BAIDU_OCR_SECRET_KEY=你的百度OCR Secret Key
```

### 3. 确认 .gitignore 设置

确保 `local.properties` 已被添加到 `.gitignore` 文件中：

```
local.properties
```

## 🔧 已修改的文件

以下文件已更新为从 `local.properties` 读取 API 密钥：

1. `app/build.gradle` - 构建配置
2. `app/src/main/java/com/youthcareerguide/app/service/BaiduOcrService.kt`
3. `app/src/main/java/com/youthcareerguide/app/service/DeepSeekAiService.kt`
4. `feature/university/src/main/java/com/youthcareerguide/feature/university/UniversityScreen.kt`

## 📌 获取 API 密钥

### 百度千帆 API
- 访问: https://cloud.baidu.com/product/wenxinworkshop
- 注册并创建应用获取 API Key

### DeepSeek API
- 访问: https://platform.deepseek.com/
- 注册并获取 API Key

### 百度 OCR API
- 访问: https://cloud.baidu.com/product/ocr
- 注册并创建应用获取 API Key 和 Secret Key

## ⚙️ BuildConfig 使用

在代码中，API密钥通过 `BuildConfig` 访问：

```kotlin
val apiKey = BuildConfig.DEEPSEEK_API_KEY
val baiduKey = BuildConfig.BAIDU_QIANFAN_API_KEY
val ocrKey = BuildConfig.BAIDU_OCR_API_KEY
```

## 🚨 注意事项

1. **绝对不要** 将 `local.properties` 提交到版本控制系统
2. 团队成员需要各自配置自己的 `local.properties`
3. 生产环境应使用环境变量或安全的密钥管理服务
4. 定期轮换 API 密钥以提高安全性

## 📖 参考文档

- [Android Gradle Plugin - BuildConfig](https://developer.android.com/build/gradle-tips)
- [保护 API 密钥最佳实践](https://cloud.google.com/docs/authentication/api-keys)

