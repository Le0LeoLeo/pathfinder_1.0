# API 密钥配置说明

## ⚠️ 问题说明

当前两个AI服务都无法使用，原因是API密钥未正确配置。从日志可以看到：

1. **DeepSeek API**：返回 `401 - Authentication Fails (auth header format should be Bearer sk-...)`
2. **百度AI服务**：返回 `401 - {"error_description":"unknown client id","error":"invalid_client"}`

这是因为 `local.properties` 文件中的API密钥都是空的。

## 🔧 解决方案

### 步骤 1：编辑 `local.properties` 文件

在项目根目录找到 `local.properties` 文件，添加你的API密钥：

```properties
## This file must *NOT* be checked into Version Control Systems
# SDK location
sdk.dir=C\:\\Users\\acer\\AppData\\Local\\Android\\Sdk

# API Keys (replace with your own keys)
BAIDU_QIANFAN_API_KEY=你的百度千帆API密钥
BAIDU_QIANFAN_SECRET_KEY=你的百度千帆Secret密钥
DEEPSEEK_API_KEY=sk-你的DeepSeek API密钥
BAIDU_OCR_API_KEY=你的百度OCR API密钥
BAIDU_OCR_SECRET_KEY=你的百度OCR Secret密钥
SERPAPI_KEY=你的SerpAPI密钥
```

### 步骤 2：获取 API 密钥

#### 1. DeepSeek API（用于AI助手对话）

- **访问地址**：https://platform.deepseek.com/
- **注册并登录**：创建账号
- **获取API Key**：进入API管理页面，创建新的API Key
- **格式**：通常以 `sk-` 开头
- **配置示例**：`DEEPSEEK_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

#### 2. 百度千帆 API（用于面试AI对话）

- **访问地址**：https://cloud.baidu.com/product/qianfan
- **注册并登录**：使用百度账号登录
- **创建应用**：进入千帆大模型平台，创建应用
- **获取密钥**：在应用详情中获取 API Key 和 Secret Key
- **配置示例**：
  ```properties
  BAIDU_QIANFAN_API_KEY=你的千帆API密钥
  BAIDU_QIANFAN_SECRET_KEY=你的千帆Secret密钥
  ```

#### 3. 百度语音识别 API（可选，用于语音识别）

如果需要使用语音识别功能，还需要配置百度语音识别API：

1. **访问地址**：https://cloud.baidu.com/product/speech
2. **创建应用**：在百度智能云控制台创建语音识别应用
3. **获取密钥**：获取 App ID、API Key 和 Secret Key
4. **编辑 `app/src/main/res/values/strings.xml`**：
   ```xml
   <string name="baidu_app_id">你的百度App ID</string>
   <string name="baidu_api_key">你的百度API密钥</string>
   <string name="baidu_secret_key">你的百度Secret密钥</string>
   ```

### 步骤 3：同步 Gradle 并重新编译

1. 在 Android Studio 中，点击 **File** → **Sync Project with Gradle Files**
2. 重新编译项目：**Build** → **Rebuild Project**
3. 运行应用

## 📝 代码修改说明

我已经修改了 `BaiduAIService.kt`，现在它会：

1. **优先从 BuildConfig 读取API密钥**（来自 `local.properties`）
2. **如果 BuildConfig 中的值为空，则从资源文件读取**（`strings.xml`）

这样你就可以通过 `local.properties` 文件配置API密钥，而不需要修改代码或资源文件。

## ⚠️ 重要提示

1. **不要将 `local.properties` 提交到 Git**
   - 该文件已经在 `.gitignore` 中，确保不会被提交

2. **团队成员需要各自配置**
   - 每个开发者需要在自己的 `local.properties` 文件中配置API密钥

3. **生产环境建议使用环境变量**
   - 对于生产环境，建议使用环境变量或安全的密钥管理服务

## 🔍 验证配置

配置完成后，运行应用并查看日志，应该看到：

```
BaiduAIService: ========== API密钥加载状态 ==========
BaiduAIService: 千帆 API Key: ✓ 已配置 (你的密钥前15字符...)
BaiduAIService: 千帆 Secret Key: ✓ 已配置
BaiduAIService: DeepSeek API Key: ✓ 已配置 (sk-...)
BaiduAIService: =====================================
```

如果仍然显示 "✗ 未配置或为占位符"，请检查：

1. `local.properties` 文件中的密钥是否正确
2. 是否已经同步 Gradle（File → Sync Project with Gradle Files）
3. 是否已经重新编译项目（Build → Rebuild Project）

## 📚 参考文档

- [DeepSeek API 文档](https://platform.deepseek.com/api-docs/)
- [百度千帆 API 文档](https://cloud.baidu.com/doc/qianfan/s/8lkshzux2)
- [百度语音识别 API 文档](https://cloud.baidu.com/doc/SPEECH/s/8k38lxpue)

