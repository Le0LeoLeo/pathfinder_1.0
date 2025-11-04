# ResumeBuilderAI - 智能履历生成器

一款基于 AI 技术的智能履历生成应用，支持文件上传、OCR 识别、AI 分析和多模板生成。

## 功能特性

### ✨ 核心功能

1. **智能文件识别**
   - 支持上传 PDF、图片格式的履历文件
   - 使用百度 OCR 高精度识别技术提取文字内容
   - 自动处理 PDF 转图片

2. **AI 智能分析**
   - 集成 DeepSeek AI 分析履历内容
   - 自动提取姓名、教育背景、工作经验、技能等关键信息
   - 提供专业的改进建议

3. **多模板支持**
   - 提供 4 种精美模板：简约、专业、创意、现代
   - 支持自定义编辑履历内容
   - 实时预览效果

4. **PDF 生成与分享**
   - 一键生成专业 PDF 履历
   - 支持分享到其他应用
   - 本地保存历史记录

5. **AI 聊天助手**
   - 实时 AI 对话，获取履历优化建议
   - 针对性回答职业发展问题
   - 保存聊天历史

6. **本地数据管理**
   - 使用 Room 数据库本地存储
   - 支持多份履历管理
   - 离线可用，数据安全

## 技术栈

### 开发框架
- **语言**: Kotlin
- **UI 框架**: Jetpack Compose
- **架构模式**: MVVM (Model-View-ViewModel)
- **异步处理**: Kotlin Coroutines + Flow

### 核心依赖
- **数据库**: Room Database
- **网络请求**: Retrofit2 + OkHttp3
- **JSON 解析**: Gson
- **PDF 处理**: PdfBox Android
- **图片加载**: Coil

### API 集成
- **百度 OCR API**: 高精度文字识别
- **DeepSeek API**: AI 内容分析与对话

## 项目结构

```
app/src/main/java/com/resumebuilder/ai/
├── data/
│   ├── local/              # 本地数据层
│   │   ├── dao/           # 数据访问对象
│   │   ├── entity/        # 数据实体
│   │   ├── converter/     # 类型转换器
│   │   └── AppDatabase.kt # 数据库
│   ├── remote/            # 网络数据层
│   │   ├── api/          # API 接口
│   │   ├── model/        # 网络模型
│   │   ├── ApiConstants.kt
│   │   └── RetrofitClient.kt
│   ├── model/            # 数据模型
│   └── repository/       # 数据仓库
├── ui/
│   ├── screen/           # 界面
│   │   ├── HomeScreen.kt
│   │   ├── FileUploadScreen.kt
│   │   ├── TemplateSelectionScreen.kt
│   │   ├── ResumeEditScreen.kt
│   │   ├── ChatScreen.kt
│   │   └── MyResumesScreen.kt
│   ├── viewmodel/        # ViewModel
│   └── navigation/       # 导航
├── utils/                # 工具类
│   ├── PdfGenerator.kt
│   └── TemplateManager.kt
├── MainActivity.kt
└── ResumeBuilderApplication.kt
```

## 配置说明

### API 密钥配置

项目已配置以下 API 密钥（在 `ApiConstants.kt` 中）：

```kotlin
// 百度 OCR API
const val BAIDU_API_KEY = "MzakylxwMs22DzBMokLqZvAN"
const val BAIDU_SECRET_KEY = "FvFP2IZMErVOMyXqgQEXKDUdA9RFbG75"

// DeepSeek API
const val DEEPSEEK_API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
```

### 系统要求

- **最低 Android 版本**: Android 8.0 (API 26)
- **目标 Android 版本**: Android 14 (API 34)
- **编译工具**: Android Studio Hedgehog | 2023.1.1 或更高版本
- **Kotlin 版本**: 1.9.20
- **Gradle 版本**: 8.2

## 构建与运行

### 1. 克隆项目

```bash
git clone <repository-url>
cd 履歷編寫
```

### 2. 在 Android Studio 中打开项目

- 打开 Android Studio
- 选择 "Open an Existing Project"
- 选择项目根目录

### 3. 同步 Gradle

项目打开后，Android Studio 会自动同步 Gradle 依赖。如果没有，点击 "Sync Now"。

### 4. 运行应用

- 连接 Android 设备或启动模拟器
- 点击 "Run" 按钮或按 Shift+F10

## 功能使用指南

### 创建新履历

1. 在主页点击 "创建新履历"
2. 输入履历名称
3. 选择上传文件或手动输入

### 上传文件识别

1. 点击 "选择文件"
2. 从设备中选择 PDF 或图片文件
3. 应用会自动进行 OCR 识别和 AI 分析
4. 等待处理完成

### 选择模板

1. 分析完成后，选择合适的模板
2. 查看模板预览
3. 点击 "下一步" 进入编辑页面

### 编辑履历

1. 在编辑页面修改个人信息
2. 调整教育背景、工作经验等内容
3. 点击保存按钮保存修改
4. 点击 "生成 PDF" 创建最终文件

### 使用 AI 助手

1. 从主页或编辑页面进入 AI 助手
2. 输入您的问题
3. AI 会提供专业建议
4. 聊天历史会自动保存

## 权限说明

应用需要以下权限：

- **INTERNET**: 访问网络进行 API 调用
- **READ_EXTERNAL_STORAGE**: 读取设备中的文件
- **WRITE_EXTERNAL_STORAGE**: 保存生成的 PDF 文件

## 注意事项

1. **网络连接**: OCR 和 AI 功能需要网络连接
2. **API 配额**: 注意 API 调用次数限制
3. **文件大小**: 上传文件建议不超过 10MB
4. **隐私保护**: 所有数据本地存储，保护用户隐私

## 暗黑模式

应用支持跟随系统的暗黑模式设置，提供舒适的夜间使用体验。

## 故障排除

### OCR 识别失败
- 检查网络连接
- 确认文件格式正确
- 检查 API 密钥是否有效

### AI 分析失败
- 检查网络连接
- 确认 DeepSeek API 密钥有效
- 查看 Logcat 获取详细错误信息

### PDF 生成失败
- 检查存储权限
- 确保有足够的存储空间
- 检查履历内容是否完整

## 未来规划

- [ ] 支持更多模板样式
- [ ] 添加模板自定义编辑器
- [ ] 支持导出 Word 格式
- [ ] 多语言支持（英文、繁体中文等）
- [ ] 云端同步功能
- [ ] AI 智能推荐职位

## 开发者信息

- **项目名称**: ResumeBuilderAI
- **版本**: 1.0.0
- **最后更新**: 2025-10-01

## 许可证

本项目仅供学习和研究使用。

## 联系方式

如有问题或建议，请联系开发者。

---

**祝您使用愉快！打造完美履历，开启职业新篇章！🎉**

