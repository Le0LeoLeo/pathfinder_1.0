# API 配置指南

## 📌 概述

本指南说明如何配置项目中的各种 API 密钥，使 AI 助手和新闻功能能够正常工作。

---

## 🔑 配置步骤

### 1. 编辑 `local.properties` 文件

在项目根目录找到 `local.properties` 文件，添加以下 API 密钥：

```properties
# 百度千帆 API（用于 AI 对话、面试功能）
BAIDU_QIANFAN_API_KEY=你的百度千帆API密钥
BAIDU_QIANFAN_SECRET_KEY=你的百度千帆Secret密钥

# DeepSeek API（用于 AI 助手对话）
DEEPSEEK_API_KEY=你的DeepSeek API密钥

# 百度 OCR API（用于图片识别）
BAIDU_OCR_API_KEY=你的百度OCR API密钥
BAIDU_OCR_SECRET_KEY=你的百度OCR Secret密钥

# SerpAPI（用于新闻搜索）
SERPAPI_KEY=你的SerpAPI密钥
```

### 2. 配置 `strings.xml` 中的 API 密钥

编辑 `app/src/main/res/values/strings.xml`，替换占位符：

```xml
<!-- API Keys -->
<string name="baidu_app_id">你的百度App ID</string>
<string name="baidu_api_key">你的百度API密钥</string>
<string name="baidu_secret_key">你的百度Secret密钥</string>
<string name="qianfan_api_key">你的千帆API密钥</string>
<string name="qianfan_secret_key">你的千帆Secret密钥</string>
<string name="deepseek_api_key">你的DeepSeek API密钥</string>
```

---

## 📚 API 密钥获取方式

### 百度千帆 API
1. 访问 [百度智能云](https://cloud.baidu.com/)
2. 注册/登录账号
3. 进入"千帆大模型平台"
4. 创建应用，获取 API Key 和 Secret Key

### DeepSeek API
1. 访问 [DeepSeek 官网](https://platform.deepseek.com/)
2. 注册/登录账号
3. 进入 API 管理页面
4. 创建 API Key

### SerpAPI
1. 访问 [SerpAPI 官网](https://serpapi.com/)
2. 注册/登录账号
3. 在 Dashboard 中获取 API Key

### 百度 OCR API
1. 访问 [百度智能云](https://cloud.baidu.com/)
2. 进入"文字识别"服务
3. 创建应用，获取 API Key 和 Secret Key

---

## ⚠️ 重要提示

1. **不要将 `local.properties` 提交到 Git**
   - 该文件已添加到 `.gitignore`
   - 包含敏感信息，不应公开

2. **API 密钥格式**
   - 百度千帆 API Key 格式：`bce-v3/xxxxxxxxxxxxx`
   - DeepSeek API Key 格式：`sk-xxxxxxxxxxxxx`
   - 其他 API Key 按各自平台要求

3. **配置后需要重新构建项目**
   ```bash
   ./gradlew clean build
   ```

4. **验证配置**
   - 配置完成后，运行应用
   - 检查 Logcat 中的日志，确认 API Key 已正确加载
   - 如果看到 "API Key已加载" 的日志，说明配置成功

---

## 🔍 故障排除

### 问题：API 调用失败，使用模拟数据

**原因：**
- API Key 未配置或配置错误
- `local.properties` 文件不存在或格式错误

**解决方案：**
1. 检查 `local.properties` 文件是否存在
2. 确认 API Key 格式正确（无多余空格、引号等）
3. 重新构建项目：`./gradlew clean build`
4. 检查 Logcat 日志，查看具体错误信息

### 问题：BuildConfig 中找不到 API Key

**原因：**
- `local.properties` 中的键名不匹配
- Gradle 配置未正确读取

**解决方案：**
1. 确认 `local.properties` 中的键名与 `app/build.gradle` 中的一致
2. 检查 `app/build.gradle` 中的配置代码是否正确

---

## 📝 当前配置状态

### ✅ 已配置的功能
- SerpAPI 新闻服务（有备用 API Key）

### ⚠️ 需要配置的功能
- 百度千帆 API（AI 对话、面试功能）
- DeepSeek API（AI 助手对话）
- 百度 OCR API（图片识别）

---

## 🔄 更新日期

最后更新：2025-01-XX

