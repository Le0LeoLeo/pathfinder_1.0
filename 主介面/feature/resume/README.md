# 履历功能模块

## 概述

这是一个完整的履历管理系统，提供从创建、编辑到导出的全流程功能。

## 主要功能

### 1. 履历创建与编辑
- ✅ 多种数据类型支持（教育、工作、项目等12种）
- ✅ 拖拽排序
- ✅ 实时预览
- ✅ 自动保存

### 2. 模板系统
- ✅ 10种专业模板
- ✅ 模板预览
- ✅ 一键切换
- ✅ 自定义配置

### 3. AI优化（百度千帆文心4.0）
- ✅ 标题优化
- ✅ 描述优化
- ✅ 个人陈述生成
- ✅ 技能提取
- ✅ 质量评估

### 4. OCR识别（百度OCR）
- ✅ 图片文字识别
- ✅ 智能解析履历
- ✅ 自动提取信息
- ✅ 多种OCR模式

### 5. PDF生成（iText）
- ✅ 高质量PDF导出
- ✅ 模板应用
- ✅ 预览功能
- ✅ 分享和保存

### 6. 数据管理
- ✅ 本地存储（Room）
- ✅ 多版本管理
- ✅ 数据加密
- ✅ 云端同步（待实现）

## 技术栈

### 核心框架
- **Kotlin** - 开发语言
- **Jetpack Compose** - UI框架
- **Room** - 本地数据库
- **Coroutines** - 异步处理
- **Flow** - 响应式数据流

### 第三方服务
- **百度千帆文心4.0** - AI文本优化
- **百度OCR** - 图片文字识别
- **iText** - PDF生成

### 其他库
- **Coil** - 图片加载
- **Material3** - Material Design组件

## 项目结构

```
feature/resume/
├── src/main/java/com/youthcareerguide/feature/resume/
│   ├── ui/                          # UI层
│   │   ├── screens/                 # 页面
│   │   │   ├── ResumeHomeScreen.kt        # 履历主页
│   │   │   ├── ResumeEditorScreen.kt      # 履历编辑器
│   │   │   ├── TemplateSelectionScreen.kt # 模板选择
│   │   │   ├── PdfPreviewScreen.kt        # PDF预览
│   │   │   └── UserBasicInfoEditScreen.kt # 个人信息编辑
│   │   ├── components/              # 可复用组件
│   │   └── viewmodel/               # ViewModel
│   │       └── ResumeViewModel.kt
│   ├── data/                        # 数据层
│   │   ├── entity/                  # 实体类
│   │   │   ├── ResumeEntity.kt            # 履历实体
│   │   │   ├── ResumeDataEntity.kt        # 履历数据项
│   │   │   ├── UserBasicInfoEntity.kt     # 用户基本信息
│   │   │   ├── ResumeTemplateEntity.kt    # 履历模板
│   │   │   └── ResumeVersionEntity.kt     # 履历版本
│   │   ├── dao/                     # 数据访问对象
│   │   ├── repository/              # 数据仓库
│   │   └── util/                    # 工具类
│   │       └── SecureDataManager.kt       # 数据加密
│   ├── pdf/                         # PDF生成
│   │   ├── PdfGenerator.kt                # PDF生成器
│   │   └── ResumePdfService.kt            # PDF服务
│   ├── ai/                          # AI优化
│   │   └── ResumeAiOptimizer.kt           # AI优化器（千帆文心4.0）
│   ├── ocr/                         # OCR识别
│   │   └── BaiduOcrService.kt             # 百度OCR服务
│   ├── config/                      # 配置
│   │   └── ApiConfig.kt                   # API配置
│   └── navigation/                  # 导航
│       └── ResumeNavigation.kt
```

## 配置说明

### 1. API密钥配置

在 `ApiConfig.kt` 中配置以下API密钥：

```kotlin
object Qianfan {
    const val API_KEY = "你的千帆API_KEY"
    const val SECRET_KEY = "你的千帆SECRET_KEY"
}

object BaiduOcr {
    const val API_KEY = "你的百度OCR_API_KEY"
    const val SECRET_KEY = "你的百度OCR_SECRET_KEY"
}
```

### 2. 依赖配置

在 `build.gradle` 中已包含以下依赖：

```gradle
// PDF生成
implementation 'com.itextpdf:itext7-core:7.2.5'

// 图片处理
implementation 'com.github.yalantis:ucrop:2.2.8'

// 网络请求（用于API调用）
// 注意：当前使用HttpURLConnection，也可以替换为OkHttp
```

### 3. 权限配置

在 `AndroidManifest.xml` 中需要以下权限：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.CAMERA" />
```

## 使用示例

### 1. 创建履历

```kotlin
// 在ViewModel中
viewModelScope.launch {
    val resume = ResumeEntity(
        userId = currentUserId,
        title = "我的履历",
        templateId = "simple"
    )
    resumeRepository.createResume(resume)
}
```

### 2. AI优化

```kotlin
// 优化履历项
val optimizer = QianfanResumeOptimizer(
    apiKey = ApiConfig.Qianfan.API_KEY,
    secretKey = ApiConfig.Qianfan.SECRET_KEY
)

val result = optimizer.optimizeResumeItem(resumeData)
result.onSuccess { optimized ->
    // 保存优化后的数据
    resumeDataRepository.updateResumeData(optimized)
}
```

### 3. OCR识别

```kotlin
// 识别图片
val ocrService = BaiduOcrService(
    apiKey = ApiConfig.BaiduOcr.API_KEY,
    secretKey = ApiConfig.BaiduOcr.SECRET_KEY
)

val result = ocrService.recognizeResume(bitmap)
result.onSuccess { ocrResult ->
    // 解析结果
    val parser = ResumeOcrParser()
    val parsedInfo = parser.parseResumeText(ocrResult.text)
    
    // 填充数据
    // ...
}
```

### 4. PDF生成

```kotlin
// 生成PDF
val pdfService = ResumePdfService(
    context = context,
    resumeRepository = resumeRepository,
    resumeDataRepository = resumeDataRepository,
    userBasicInfoRepository = userBasicInfoRepository,
    templateRepository = templateRepository
)

val result = pdfService.generateResumePdf(resumeId)
result.onSuccess { pdfFile ->
    // 分享或保存PDF
    sharePdf(pdfFile)
}
```

## 数据模型

### ResumeEntity（履历）
- 基本信息：标题、描述
- 关联：用户、模板
- 状态：草稿/已发布
- 时间：创建、更新

### ResumeDataEntity（履历数据项）
- 类型：教育、工作、项目等12种
- 内容：标题、描述、时间
- AI：优化状态、评分
- 隐私：公开/私密
- 排序：顺序控制

### UserBasicInfoEntity（用户基本信息）
- 个人：姓名、性别、出生日期
- 证件：身份证、护照（加密）
- 联系：电话、邮箱、地址
- 教育：学校、年级、专业意向
- 照片：证件照管理

### ResumeTemplateEntity（履历模板）
- 基本：名称、描述、分类
- 配置：布局、颜色、字体
- 统计：使用次数、评分
- 状态：启用/禁用

### ResumeVersionEntity（履历版本）
- 版本：版本号、标签
- 快照：完整数据
- 提交：投递记录
- AI：分析报告

## API说明

### 百度千帆文心4.0 API

**功能**：AI文本优化

**端点**：
- Token获取：`https://aip.baidubce.com/oauth/2.0/token`
- 对话：`https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions_pro`

**参数**：
- `messages`: 对话消息数组
- `temperature`: 温度（0.0-1.0）
- `top_p`: 采样概率
- `penalty_score`: 惩罚分数

### 百度OCR API

**功能**：图片文字识别

**端点**：
- Token获取：`https://aip.baidubce.com/oauth/2.0/token`
- 通用OCR：`https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic`
- 高精度OCR：`https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic`
- 手写识别：`https://aip.baidubce.com/rest/2.0/ocr/v1/handwriting`

**参数**：
- `image`: Base64编码的图片
- `detect_direction`: 是否检测方向
- `probability`: 是否返回置信度

## 安全说明

### 1. 敏感数据加密

使用 `SecureDataManager` 加密敏感信息：

```kotlin
val encrypted = SecureDataManager.encryptData("敏感数据")
val decrypted = SecureDataManager.decryptData(encrypted)
```

### 2. API密钥管理

- ❌ **不要**将API密钥硬编码在代码中
- ✅ **使用**环境变量或安全存储
- ✅ **考虑**后端代理API调用

### 3. 数据隐私

- 用户可以设置数据公开范围
- 敏感字段（身份证、护照）自动加密
- 支持数据导出和删除

## 待实现功能

- [ ] 云端同步
- [ ] 多人协作
- [ ] 在线分享
- [ ] 数据导入（Word、PDF）
- [ ] 更多模板
- [ ] ATS优化建议
- [ ] 求职追踪

## 常见问题

### Q: API调用失败怎么办？
A: 检查API密钥是否正确，网络是否正常。如果API调用失败，系统会使用模拟响应继续工作。

### Q: PDF生成失败？
A: 确保已添加iText依赖，检查文件写入权限。

### Q: OCR识别不准确？
A: 尝试使用高精度OCR模式，或者提高图片质量。

### Q: 如何自定义模板？
A: 在 `ResumeTemplateEntity` 中创建新模板，配置布局和样式。

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证

[MIT License](LICENSE)

## 联系方式

如有问题或建议，请联系开发团队。


