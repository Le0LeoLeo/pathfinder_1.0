# 🎯 编码规范与最佳实践

本文档描述了项目中关于文本、编码和国际化的最佳实践。

## 📝 目录

1. [字符串资源管理](#字符串资源管理)
2. [文件编码配置](#文件编码配置)
3. [Emoji 和中文处理](#emoji-和中文处理)
4. [国际化 (i18n) 准备](#国际化-i18n-准备)

---

## 🌐 字符串资源管理

### ✅ 正确做法：使用 `strings.xml`

所有用户可见的文本都应该存储在 `app/src/main/res/values/strings.xml` 中：

```xml
<!-- strings.xml -->
<resources>
    <!-- 快速功能 -->
    <string name="quick_action_interview">面試測試</string>
    <string name="quick_action_resume">履歷編寫</string>
    
    <!-- Emoji 图标 -->
    <string name="emoji_interview">📊</string>
    <string name="emoji_resume">📄</string>
    
    <!-- 颜色 (也可以存储在 strings.xml) -->
    <string name="color_interview_bg">#f7e6ff</string>
</resources>
```

### 在代码中使用字符串资源

#### Kotlin/Java 代码

```kotlin
// ✅ 正确
val title = getString(R.string.quick_action_interview)
val emoji = getString(R.string.emoji_interview)

// ❌ 错误 - 不要硬编码
val title = "面試測試"
val emoji = "📊"
```

#### 在 Adapter 中使用 Context

```kotlin
class MyAdapter : RecyclerView.Adapter<MyViewHolder>() {
    inner class MyViewHolder(private val binding: ItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MyItem) {
            // 通过 binding.root.context 获取 Context
            val context = binding.root.context
            binding.title.text = context.getString(R.string.quick_action_interview)
        }
    }
}
```

#### XML 布局文件

```xml
<!-- ✅ 正确 - 使用字符串资源 -->
<TextView
    android:text="@string/quick_action_interview" />

<!-- ❌ 错误 - 不要硬编码 -->
<TextView
    android:text="面試測試" />

<!-- ⚠️ 仅用于预览 - tools 命名空间 -->
<TextView
    tools:text="面試測試" />
```

### 为什么要使用字符串资源？

1. **国际化支持** - 轻松支持多语言
2. **维护性** - 集中管理所有文本
3. **复用性** - 避免重复定义
4. **编码安全** - Android 系统自动处理 UTF-8 编码
5. **编译时检查** - 避免拼写错误

---

## ⚙️ 文件编码配置

本项目已配置为全局使用 UTF-8 编码，以支持中文和 Emoji。

### 1. Gradle 配置

#### `gradle.properties`

```properties
# JVM 参数 - 强制使用 UTF-8
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8 ...
```

#### `app/build.gradle`

```gradle
android {
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
        // 确保使用 UTF-8 编译 Java 文件
        encoding = 'UTF-8'
    }
    
    kotlinOptions {
        jvmTarget = '1.8'
        // Kotlin 默认使用 UTF-8
        freeCompilerArgs += ['-Xjvm-default=all']
    }
}
```

### 2. EditorConfig 配置

项目根目录的 `.editorconfig` 文件确保所有文件使用 UTF-8：

```ini
# .editorconfig
root = true

[*]
charset = utf-8
end_of_line = lf
insert_final_newline = true
trim_trailing_whitespace = true

[*.{kt,java,xml}]
charset = utf-8
indent_size = 4
```

### 3. IDE 配置 (Android Studio)

确保 Android Studio 设置为 UTF-8：

1. **File** → **Settings** → **Editor** → **File Encodings**
2. 设置以下选项为 **UTF-8**：
   - Global Encoding: **UTF-8**
   - Project Encoding: **UTF-8**
   - Default encoding for properties files: **UTF-8**
3. ✅ **勾选** "Transparent native-to-ascii conversion"

### 4. XML 文件声明

所有 XML 文件应包含编码声明：

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 内容 -->
</resources>
```

---

## 😊 Emoji 和中文处理

### Emoji 使用规范

#### ✅ 推荐做法

```kotlin
// 1. 在 strings.xml 中定义 Emoji
<string name="emoji_star">⭐</string>
<string name="emoji_rocket">🚀</string>

// 2. 在代码中使用
val emoji = getString(R.string.emoji_star)
```

#### ❌ 避免做法

```kotlin
// 不要直接在代码中硬编码 Emoji
val emoji = "⭐"  // 可能导致编码问题
```

#### 🔧 在 Data Class 中使用 Emoji

```kotlin
// 数据模型中接收 Emoji 字符串
data class QuickAction(
    val id: String,
    val name: String,
    val iconEmoji: String,  // ✅ 从 strings.xml 获取
    val iconColor: String
)

// 使用时从资源加载
val quickActions = listOf(
    QuickAction(
        id = "1",
        name = getString(R.string.quick_action_interview),
        iconEmoji = getString(R.string.emoji_interview),  // ✅
        iconColor = getString(R.string.color_interview_bg)
    )
)
```

### 中文文本处理

#### ✅ 正确做法

```kotlin
// 1. 定义在 strings.xml
<string name="welcome_message">歡迎回來，%s！</string>

// 2. 在代码中使用
val userName = "李大仁"
val message = getString(R.string.welcome_message, userName)
// 结果: "歡迎回來，李大仁！"
```

#### 格式化字符串

```xml
<!-- strings.xml - 定义格式化字符串 -->
<string name="time_days_ago">%d天前</string>
<string name="interview_score">分數：%1$d/%2$d</string>
```

```kotlin
// Kotlin 代码中使用
val daysText = getString(R.string.time_days_ago, 3)  // "3天前"
val scoreText = getString(R.string.interview_score, 85, 100)  // "分數：85/100"
```

---

## 🌍 国际化 (i18n) 准备

### 目录结构

```
app/src/main/res/
├── values/               # 默认 (繁体中文)
│   └── strings.xml
├── values-zh-rCN/       # 简体中文 (未来)
│   └── strings.xml
├── values-en/           # 英语 (未来)
│   └── strings.xml
└── values-ja/           # 日语 (未来)
    └── strings.xml
```

### 添加新语言

1. **创建语言特定的资源文件夹**
   - 右键点击 `res` → **New** → **Android Resource Directory**
   - Resource type: **values**
   - Directory name: `values-en` (英语)

2. **复制 strings.xml**
   - 将 `values/strings.xml` 复制到新文件夹
   - 翻译所有字符串值

3. **系统自动选择**
   - Android 系统会根据用户设备语言自动选择合适的资源文件

### 示例：英语翻译

```xml
<!-- values-en/strings.xml -->
<resources>
    <string name="app_name">Youth Career Guide</string>
    <string name="quick_action_interview">Interview Test</string>
    <string name="quick_action_resume">Resume Writing</string>
    <!-- Emoji 保持不变 -->
    <string name="emoji_interview">📊</string>
</resources>
```

---

## 🛠️ 常见问题排查

### 问题 1: 编译错误 "Malformed UTF-8"

**原因**: 文件编码不是 UTF-8

**解决方案**:
1. 在 Android Studio 中打开文件
2. **File** → **File Encoding** → 选择 **UTF-8**
3. 保存文件

### 问题 2: Emoji 显示为 �

**原因**: 
- 文件编码问题
- 硬编码 Emoji 导致编译时损坏

**解决方案**:
1. 将 Emoji 移到 `strings.xml`
2. 确保所有文件使用 UTF-8 编码
3. Clean 并 Rebuild 项目

### 问题 3: 中文显示乱码

**原因**:
- 文件编码不一致
- 运行时编码设置错误

**解决方案**:
1. 检查 `gradle.properties` 中的 `-Dfile.encoding=UTF-8`
2. 检查 `build.gradle` 中的 `encoding = 'UTF-8'`
3. 重启 Android Studio
4. Clean Project 并 Rebuild

---

## 📋 检查清单

在提交代码前，请确认：

- [ ] ✅ 所有用户可见的文本都在 `strings.xml` 中
- [ ] ✅ 所有 Emoji 都在 `strings.xml` 中定义
- [ ] ✅ 没有硬编码的中文或 Emoji
- [ ] ✅ XML 文件包含 `<?xml version="1.0" encoding="utf-8"?>`
- [ ] ✅ `.editorconfig` 存在并配置正确
- [ ] ✅ `gradle.properties` 包含 UTF-8 设置
- [ ] ✅ `build.gradle` 包含 `encoding = 'UTF-8'`
- [ ] ✅ 项目能成功编译
- [ ] ✅ 运行时文本和 Emoji 显示正常

---

## 🎓 最佳实践总结

### ✅ DO (推荐)

1. **始终使用 strings.xml** 存储所有文本和 Emoji
2. **使用格式化字符串** 处理动态内容
3. **配置 UTF-8** 作为全局编码
4. **使用 .editorconfig** 统一团队编码规范
5. **准备国际化** - 即使现在只支持一种语言

### ❌ DON'T (避免)

1. **不要硬编码** 用户可见的文本
2. **不要直接在代码中** 使用 Emoji 字符
3. **不要混合编码** - 统一使用 UTF-8
4. **不要忽略编码警告** - 及时修复编码问题
5. **不要跳过 Clean Build** - 编码更改后务必清理重建

---

## 📚 相关资源

- [Android 国际化官方文档](https://developer.android.com/guide/topics/resources/localization)
- [EditorConfig 官网](https://editorconfig.org/)
- [Unicode Emoji 标准](https://unicode.org/emoji/)
- [Gradle 编码配置](https://docs.gradle.org/current/userguide/building_java_projects.html#sec:java_source_sets)

---

**最后更新时间**: 2025-10-21  
**维护者**: 开发团队

