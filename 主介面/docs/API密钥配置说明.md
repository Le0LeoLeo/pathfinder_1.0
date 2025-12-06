# API密钥配置说明

## 📋 概述

本应用需要配置多个API密钥才能正常使用所有功能。本文档说明如何配置这些密钥。

## 🔑 需要配置的API密钥

### 1. AI助手功能 - DeepSeek API
- **用途**：AI聊天对话的智能问答
- **配置位置**：`local.properties` 文件
- **配置项**：`DEEPSEEK_API_KEY`
- **获取地址**：https://platform.deepseek.com/

### 2. 面试功能 - 百度AI服务
- **用途**：
  - **TTS（文字转语音）**：朗读面试问题
  - **STT（语音转文字）**：识别用户回答
  - **千帆API**：生成面试问题和AI回应
- **配置位置**：`app/src/main/res/values/strings.xml`
- **配置项**：
  - `baidu_app_id` - 百度应用ID
  - `baidu_api_key` - 百度API密钥
  - `baidu_secret_key` - 百度密钥
  - `qianfan_api_key` - 千帆API密钥
  - `qianfan_secret_key` - 千帆密钥
  - `deepseek_api_key` - DeepSeek API密钥（面试备用）
- **获取地址**：
  - 百度AI开放平台：https://ai.baidu.com/
  - 百度千帆：https://cloud.baidu.com/product/qianfan.html

### 3. OCR功能 - 百度OCR API（可选）
- **用途**：图片文字识别
- **配置位置**：`local.properties` 文件
- **配置项**：
  - `BAIDU_OCR_API_KEY` - OCR API密钥
  - `BAIDU_OCR_SECRET_KEY` - OCR密钥
- **获取地址**：https://cloud.baidu.com/product/ocr

### 4. 新闻功能 - SerpAPI（可选）
- **用途**：获取教育新闻
- **配置位置**：`local.properties` 文件
- **配置项**：`SERPAPI_KEY`
- **获取地址**：https://serpapi.com/
- **注意**：代码中有备用API Key，但如果想使用自己的Key，需要配置

## 📝 配置步骤

### 步骤1：配置 local.properties 文件

1. 打开项目根目录下的 `local.properties` 文件（如果不存在，请创建）
2. 添加以下配置：

```properties
# DeepSeek API (用于 AI 助手对话)
DEEPSEEK_API_KEY=sk-your-deepseek-api-key-here

# 百度千帆 API (用于面试功能，可选 - 面试功能主要使用 strings.xml 中的配置)
BAIDU_QIANFAN_API_KEY=your_qianfan_api_key_here
BAIDU_QIANFAN_SECRET_KEY=your_qianfan_secret_key_here

# 百度 OCR API (用于图片识别，可选)
BAIDU_OCR_API_KEY=your_ocr_api_key_here
BAIDU_OCR_SECRET_KEY=your_ocr_secret_key_here

# SerpAPI (用于新闻搜索，可选 - 代码中有备用Key)
SERPAPI_KEY=your_serpapi_key_here
```

3. 获取API密钥：
   - **DeepSeek API**：访问 [DeepSeek官网](https://platform.deepseek.com/)，注册账号并获取API密钥
   - **百度千帆 API**：访问 [百度智能云千帆](https://cloud.baidu.com/product/qianfan.html)，开通服务并获取密钥
   - **百度 OCR API**：访问 [百度智能云OCR](https://cloud.baidu.com/product/ocr)，开通服务并获取密钥
   - **SerpAPI**：访问 [SerpAPI官网](https://serpapi.com/)，注册账号并获取API密钥

### 步骤2：配置百度AI服务（面试功能）

1. 打开 `app/src/main/res/values/strings.xml` 文件
2. 找到以下配置项（约在第157-162行）并替换为实际密钥：
```xml
<!-- API Keys (Placeholder values - should be replaced with actual keys) -->
<string name="baidu_app_id">your_actual_app_id</string>
<string name="baidu_api_key">your_actual_api_key</string>
<string name="baidu_secret_key">your_actual_secret_key</string>
<string name="qianfan_api_key">your_actual_qianfan_api_key</string>
<string name="qianfan_secret_key">your_actual_qianfan_secret_key</string>
<string name="deepseek_api_key">your_actual_deepseek_api_key</string>
```

3. 获取API密钥：
   - **百度AI服务**（用于TTS和STT）：
     - 访问 [百度AI开放平台](https://ai.baidu.com/)
     - 创建应用并获取 App ID、API Key、Secret Key
     - **重要**：需要开通以下服务：
       - 语音识别（STT）
       - 语音合成（TTS）
   - **千帆API**（用于面试AI对话）：
     - 访问 [百度智能云千帆](https://cloud.baidu.com/product/qianfan.html)
     - 开通千帆大模型服务并获取API密钥
   - **DeepSeek API**（面试备用）：
     - 与步骤1中的DeepSeek API密钥相同

### 步骤3：重新构建项目

配置完成后，需要重新构建项目：

```bash
./gradlew clean build
```

或者在Android Studio中：
1. Build → Clean Project
2. Build → Rebuild Project

## 验证配置

### 验证 DeepSeek API（AI助手）

1. 打开应用，进入AI助手页面
2. 发送一条消息
3. 查看Logcat，搜索 "DeepSeek" 关键字
4. 如果看到 "✅ DeepSeek API 回應成功"，说明配置正确
5. 如果看到 "⚠️ BuildConfig.DEEPSEEK_API_KEY 為空"，说明配置未生效

### 验证百度AI服务（面试功能）

1. 打开应用，进入面试页面
2. 开始一场面试
3. 查看Logcat，搜索 "BaiduAIService" 关键字
4. 检查以下日志：
   - "百度 App ID: xxx" - 应该显示实际ID，不是 "your_app_id_here"
   - "百度 API Key已加载: xxx..." - 应该显示实际密钥的前10位
   - "千帆 API Key已加载: xxx..." - 应该显示实际密钥的前10位

## 常见问题

### Q1: AI助手没有响应，显示错误信息
**A**: 检查 `local.properties` 中的 `DEEPSEEK_API_KEY` 是否正确配置，并确保重新构建了项目。

### Q2: 面试功能无法使用TTS/STT
**A**: 检查 `strings.xml` 中的百度API密钥是否已替换为实际密钥（不是 "your_xxx_here"）。

### Q3: 面试AI没有生成问题
**A**: 检查千帆API密钥是否正确配置，并确保已开通千帆大模型服务。

### Q4: 配置后仍然不工作
**A**: 
1. 确保已重新构建项目（`Build → Rebuild Project`）
2. 检查API密钥是否有效（可以在对应平台测试）
3. 查看Logcat中的详细错误信息

## 安全提示

⚠️ **重要**：
- `local.properties` 文件已添加到 `.gitignore`，不会被提交到版本控制
- `strings.xml` 中的密钥会被提交到版本控制，**请勿在公开仓库中提交真实密钥**
- 建议使用环境变量或构建配置来管理敏感信息

## 相关文件

- `app/build.gradle` - BuildConfig配置
- `local.properties` - DeepSeek API密钥配置
- `app/src/main/res/values/strings.xml` - 百度AI服务密钥配置
- `app/src/main/java/com/youthcareerguide/app/ai/chatbot/network/DeepSeekApiService.kt` - DeepSeek服务
- `app/src/main/java/com/youthcareerguide/app/interview/service/BaiduAIService.kt` - 百度AI服务
- `app/src/main/java/com/youthcareerguide/app/interview/service/TTSService.kt` - TTS服务

