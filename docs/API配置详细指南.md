# API 配置详细指南

## ⚠️ 重要提示

**当前问题**：所有 API Key 在 `local.properties` 中都是空的，导致功能使用模拟数据。

## 📋 配置步骤

### 步骤 1: 打开 `local.properties` 文件

文件位置：项目根目录下的 `local.properties`

**当前内容**（所有Key都是空的）：
```properties
BAIDU_QIANFAN_API_KEY=
BAIDU_QIANFAN_SECRET_KEY=
DEEPSEEK_API_KEY=
BAIDU_OCR_API_KEY=
BAIDU_OCR_SECRET_KEY=
SERPAPI_KEY=
```

### 步骤 2: 获取 API Key

#### 1. SerpAPI（新闻功能）✅ 有备用Key

- **用途**：获取教育新闻
- **获取地址**：https://serpapi.com/
- **配置**：
  ```properties
  SERPAPI_KEY=你的SerpAPI密钥
  ```
- **注意**：代码中有备用API Key，但如果想使用自己的Key，需要配置

#### 2. DeepSeek API（AI助手）⚠️ 必须配置

- **用途**：AI对话功能
- **获取地址**：https://platform.deepseek.com/
- **配置**：
  ```properties
  DEEPSEEK_API_KEY=sk-你的DeepSeek密钥
  ```
- **格式**：通常以 `sk-` 开头
- **重要**：如果不配置，AI助手会使用模拟数据

#### 3. 百度千帆 API（面试功能）⚠️ 必须配置

- **用途**：面试AI对话
- **获取地址**：https://cloud.baidu.com/product/qianfan
- **配置**：
  ```properties
  BAIDU_QIANFAN_API_KEY=你的千帆API密钥
  BAIDU_QIANFAN_SECRET_KEY=你的千帆Secret密钥
  ```
- **格式**：API Key 通常以 `bce-v3/` 开头
- **重要**：如果不配置，面试功能会使用模拟数据

#### 4. 百度OCR API（图片识别）可选

- **用途**：图片文字识别
- **获取地址**：https://cloud.baidu.com/product/ocr
- **配置**：
  ```properties
  BAIDU_OCR_API_KEY=你的OCR API密钥
  BAIDU_OCR_SECRET_KEY=你的OCR Secret密钥
  ```

### 步骤 3: 配置示例

配置完成后的 `local.properties` 应该类似这样：

```properties
## This file must *NOT* be checked into Version Control Systems
# SDK location
sdk.dir=C\:\\Users\\acer\\AppData\\Local\\Android\\Sdk

# API Keys (replace with your own keys)
BAIDU_QIANFAN_API_KEY=bce-v3/xxxxxxxxxxxxx
BAIDU_QIANFAN_SECRET_KEY=xxxxxxxxxxxxx
DEEPSEEK_API_KEY=sk-xxxxxxxxxxxxx
BAIDU_OCR_API_KEY=xxxxxxxxxxxxx
BAIDU_OCR_SECRET_KEY=xxxxxxxxxxxxx
SERPAPI_KEY=xxxxxxxxxxxxx
```

**⚠️ 重要**：
- 不要添加引号
- 不要有多余的空格
- 确保每行格式正确

### 步骤 4: 重新构建项目

配置完成后，**必须**重新构建项目：

```bash
# Windows (PowerShell)
.\gradlew clean build

# Linux/Mac
./gradlew clean build
```

### 步骤 5: 验证配置

1. **检查 Logcat**：
   - 运行应用
   - 查看 Logcat 日志
   - 搜索 "API Key" 或 "BuildConfig"
   - 如果看到 "✅ 使用 BuildConfig 中的" 说明配置成功
   - 如果看到 "⚠️" 警告，说明配置有问题

2. **测试功能**：
   - **新闻功能**：查看是否能获取真实新闻（不是模拟数据）
   - **AI助手**：发送消息，看是否能得到真实AI回复
   - **面试功能**：开始面试，看AI是否能正常对话

## 🔍 故障排除

### 问题 1: 配置后还是显示模拟数据

**原因**：
- 项目未重新构建
- API Key 格式错误
- `local.properties` 文件格式错误

**解决**：
1. 清理项目：`./gradlew clean`
2. 重新构建：`./gradlew build`
3. 检查 `local.properties` 格式
4. 查看 Logcat 日志

### 问题 2: BuildConfig 中找不到 API Key

**原因**：
- `local.properties` 中的键名不匹配
- Gradle 配置未正确读取

**解决**：
1. 确认键名与 `app/build.gradle` 中的一致
2. 检查 `app/build.gradle` 第34-60行的配置
3. 确保 `local.properties` 文件在项目根目录

### 问题 3: API 调用失败

**原因**：
- API Key 无效或过期
- 网络连接问题
- API 服务暂时不可用

**解决**：
1. 验证 API Key 是否正确
2. 检查网络连接
3. 查看 Logcat 中的详细错误信息
4. 确认 API 服务是否正常运行

## 📝 当前配置状态

根据 `local.properties` 文件检查：

- [ ] `SERPAPI_KEY` 已配置（有备用Key，但建议配置自己的）
- [ ] `DEEPSEEK_API_KEY` 已配置（**必须配置**）
- [ ] `BAIDU_QIANFAN_API_KEY` 已配置（**必须配置**）
- [ ] `BAIDU_QIANFAN_SECRET_KEY` 已配置（**必须配置**）
- [ ] `BAIDU_OCR_API_KEY` 已配置（可选）
- [ ] `BAIDU_OCR_SECRET_KEY` 已配置（可选）

## 🔄 更新日期

最后更新：2025-01-27

