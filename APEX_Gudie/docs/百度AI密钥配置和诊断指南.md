# 百度AI密钥配置和诊断指南

## ⚠️ 当前问题

从logcat输出可以看到，百度AI服务在获取访问令牌时返回 `401 Unauthorized` 错误：
```
{"error_description":"Client authentication failed","error":"invalid_client"}
```

这表示API Key和Secret Key认证失败。

## 🔍 问题诊断

### 1. 检查当前配置

当前配置的密钥位置：`app/src/main/res/values/strings.xml`

```xml
<string name="baidu_app_id">119491055</string>
<string name="baidu_api_key">MzakylxwMs22DzBMokLqZvAN</string>
<string name="baidu_secret_key">FvFP2IZMERVOMyXqgQEXKDU</string>
```

### 2. 可能的原因

1. **API Key 和 Secret Key 不匹配**
   - 这两个密钥必须来自同一个百度AI应用
   - 检查是否复制错误

2. **密钥已过期或被禁用**
   - 登录百度AI开放平台检查密钥状态
   - 确认密钥是否仍然有效

3. **密钥格式错误**
   - 检查是否有前后空格
   - 检查是否有换行符或特殊字符
   - 代码已自动trim，但请确保XML中格式正确

4. **密钥不属于当前应用**
   - 确认App ID、API Key和Secret Key都来自同一个应用

5. **应用未启用相应服务**
   - 确认应用已启用"语音识别"和"语音合成"服务

## 🔧 解决步骤

### 步骤 1：登录百度AI开放平台

1. 访问：https://ai.baidu.com/
2. 使用百度账号登录

### 步骤 2：检查或创建应用

1. 进入"控制台" → "应用列表"
2. 找到App ID为 `119491055` 的应用（如果存在）
3. 如果应用不存在或密钥无效，创建新应用：
   - 点击"创建应用"
   - 应用名称：例如"PathFinder语音服务"
   - 应用类型：选择"个人开发者"或"企业开发者"
   - 应用描述：填写应用用途

### 步骤 3：获取API Key和Secret Key

1. 在应用详情页面，找到"API Key"和"Secret Key"
2. 复制这两个密钥（注意不要复制多余的空格）

### 步骤 4：启用所需服务

确保应用已启用以下服务：
- ✅ **语音识别（ASR）**
- ✅ **语音合成（TTS）**

启用步骤：
1. 在应用详情页面，找到"服务管理"
2. 启用"语音识别"和"语音合成"服务
3. 如果服务需要审核，等待审核通过

### 步骤 5：更新配置文件

编辑 `app/src/main/res/values/strings.xml`：

```xml
<string name="baidu_app_id">你的App ID</string>
<string name="baidu_api_key">你的API Key</string>
<string name="baidu_secret_key">你的Secret Key</string>
```

**重要提示**：
- 不要添加引号（XML会自动处理）
- 不要添加前后空格
- 确保密钥完整（通常API Key约24-30个字符，Secret Key约24-30个字符）

### 步骤 6：验证配置

1. 重新编译并运行应用
2. 查看logcat输出，应该看到：
   ```
   ✅ GET方式成功獲取訪問令牌
   或
   ✅ POST方式成功獲取訪問令牌
   ```

## 🧪 测试密钥是否有效

### 方法 1：使用curl命令测试

在终端中运行以下命令（替换为你的实际密钥）：

```bash
curl -X POST "https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=你的API_KEY&client_secret=你的SECRET_KEY"
```

如果成功，应该返回：
```json
{
  "access_token": "24.xxx...",
  "expires_in": 2592000
}
```

如果失败，会返回：
```json
{
  "error_description": "Client authentication failed",
  "error": "invalid_client"
}
```

### 方法 2：使用百度AI开放平台测试工具

1. 登录百度AI开放平台
2. 进入应用详情页面
3. 使用平台提供的API测试工具测试密钥

## 📝 配置示例

正确的配置格式：

```xml
<!-- 正确示例 -->
<string name="baidu_app_id">119491055</string>
<string name="baidu_api_key">MzakylxwMs22DzBMokLqZvAN</string>
<string name="baidu_secret_key">FvFP2IZMERVOMyXqgQEXKDU</string>
```

```xml
<!-- 错误示例 - 不要这样做 -->
<string name="baidu_api_key"> MzakylxwMs22DzBMokLqZvAN </string>  <!-- 有空格 -->
<string name="baidu_api_key">"MzakylxwMs22DzBMokLqZvAN"</string>  <!-- 有引号 -->
<string name="baidu_api_key">MzakylxwMs22DzBMokLqZvAN
</string>  <!-- 有换行 -->
```

## 🔐 安全建议

1. **不要将密钥提交到版本控制系统**
   - 如果使用Git，确保 `strings.xml` 中的密钥不会被提交
   - 考虑使用 `local.properties` 或环境变量

2. **定期轮换密钥**
   - 定期更新API密钥以提高安全性
   - 如果密钥泄露，立即在百度AI开放平台重新生成

3. **使用不同的密钥环境**
   - 开发环境和生产环境使用不同的密钥
   - 使用BuildConfig区分不同环境

## 📞 获取帮助

如果问题仍然存在：

1. **检查百度AI开放平台文档**
   - https://ai.baidu.com/ai-doc/REFERENCE/Ck3dwjgn3

2. **联系百度AI技术支持**
   - 在百度AI开放平台提交工单

3. **查看应用日志**
   - 运行应用并查看logcat输出
   - 查找以 `BaiduAIService` 开头的日志

## ✅ 验证清单

在配置完成后，请确认：

- [ ] 已在百度AI开放平台创建应用
- [ ] 已获取正确的App ID、API Key和Secret Key
- [ ] 已启用"语音识别"和"语音合成"服务
- [ ] 已在 `strings.xml` 中正确配置密钥（无空格、无引号）
- [ ] 已重新编译并运行应用
- [ ] logcat显示成功获取访问令牌
- [ ] 语音识别和语音合成功能正常工作

## 🔄 如果密钥仍然无效

如果按照以上步骤操作后仍然失败，请尝试：

1. **创建全新的应用**
   - 删除旧应用，创建新应用
   - 使用新应用的密钥

2. **检查账户状态**
   - 确认百度账号状态正常
   - 确认账户有足够的配额

3. **检查网络连接**
   - 确认设备可以访问百度AI服务
   - 检查防火墙设置

4. **查看详细错误日志**
   - 运行应用并查看完整的logcat输出
   - 查找具体的错误信息

