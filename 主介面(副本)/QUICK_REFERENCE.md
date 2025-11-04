# 🚀 快速参考指南

## 字符串资源快速使用

### 在 Fragment/Activity 中

```kotlin
// 获取字符串
val text = getString(R.string.quick_action_interview)

// 格式化字符串
val days = getString(R.string.time_days_ago, 3)  // "3天前"
```

### 在 Adapter 中

```kotlin
class MyAdapter : RecyclerView.Adapter<MyViewHolder>() {
    inner class MyViewHolder(private val binding: ItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MyItem) {
            val context = binding.root.context
            binding.title.text = context.getString(R.string.quick_action_interview)
        }
    }
}
```

### 在 ViewModel 中

```kotlin
class MyViewModel(private val app: Application) : AndroidViewModel(app) {
    fun getMessage(): String {
        return app.getString(R.string.welcome_message)
    }
}
```

### 在 XML 布局中

```xml
<!-- 实际文本 -->
<TextView android:text="@string/quick_action_interview" />

<!-- 预览文本 (仅设计时可见) -->
<TextView tools:text="面試測試" />
```

## 常用字符串资源

### Emoji

```xml
<string name="emoji_interview">📊</string>
<string name="emoji_resume">📄</string>
<string name="emoji_ai">🤖</string>
<string name="emoji_university">🎓</string>
<string name="emoji_web">🌐</string>
<string name="emoji_book">📚</string>
<string name="emoji_edit">📝</string>
```

### 时间相关

```xml
<string name="time_today">今天</string>
<string name="time_1_day_ago">1天前</string>
<string name="time_days_ago">%d天前</string>
```

### 快速功能

```xml
<string name="quick_action_interview">面試測試</string>
<string name="quick_action_resume">履歷編寫</string>
<string name="quick_action_ai">AI 助手</string>
<string name="quick_action_university">大學資料</string>
```

## 文件编码检查

### 检查文件是否为 UTF-8

**Windows (PowerShell)**:
```powershell
Get-Content .\path\to\file.kt -Encoding UTF8
```

**Linux/Mac**:
```bash
file -i path/to/file.kt
```

### 转换文件编码为 UTF-8

**在 Android Studio 中**:
1. 打开文件
2. File → File Encoding → UTF-8
3. Save

## 常用 Gradle 命令

```bash
# 清理构建
./gradlew clean

# 重新构建
./gradlew assembleDebug

# 清理 + 重建
./gradlew clean assembleDebug

# 检查依赖
./gradlew app:dependencies
```

## 故障排查

### 编译错误: "Malformed UTF-8"

```bash
# 1. 清理构建缓存
./gradlew clean

# 2. 删除 .gradle 文件夹
rm -rf .gradle

# 3. 重建项目
./gradlew build

# 4. 如果还是失败，重启 Android Studio
```

### Emoji 显示为 �

1. 检查 `strings.xml` 编码是否为 UTF-8
2. 确保 Emoji 定义在 `strings.xml` 中
3. Clean 并 Rebuild 项目

### 中文显示乱码

1. 检查 `gradle.properties` 中的 `-Dfile.encoding=UTF-8`
2. 检查 `app/build.gradle` 中的 `encoding = 'UTF-8'`
3. 重启 Android Studio

## IDE 快捷键

### 查找字符串资源

- **Windows/Linux**: `Ctrl + Shift + F`
- **Mac**: `Cmd + Shift + F`
- 搜索: `R.string.`

### 提取字符串到资源

1. 选中硬编码的字符串
2. **Windows/Linux**: `Alt + Enter`
3. **Mac**: `Option + Enter`
4. 选择 "Extract string resource"

## 添加新字符串资源

### 步骤

1. 打开 `app/src/main/res/values/strings.xml`
2. 添加新字符串：

```xml
<string name="my_new_string">我的新字符串</string>
```

3. 在代码中使用：

```kotlin
val text = getString(R.string.my_new_string)
```

### 命名规范

- **功能_用途**: `quick_action_interview`
- **页面_元素**: `home_welcome_message`
- **类型_名称**: `emoji_star`, `color_primary_bg`
- **时间_描述**: `time_days_ago`
- **错误_类型**: `error_network`

## 格式化字符串

### 单个参数

```xml
<string name="welcome_user">歡迎回來，%s！</string>
```

```kotlin
getString(R.string.welcome_user, userName)
```

### 多个参数

```xml
<string name="score_display">分數：%1$d/%2$d</string>
```

```kotlin
getString(R.string.score_display, score, total)
```

### 数量相关 (Plurals)

```xml
<plurals name="number_of_days">
    <item quantity="zero">今天</item>
    <item quantity="one">1天前</item>
    <item quantity="other">%d天前</item>
</plurals>
```

```kotlin
getQuantityString(R.plurals.number_of_days, days, days)
```

## 文件位置参考

```
项目根目录/
├── .editorconfig              # 编辑器配置 (UTF-8)
├── gradle.properties          # Gradle 全局配置
├── app/
│   ├── build.gradle          # 应用构建配置 (encoding = UTF-8)
│   └── src/main/
│       ├── java/             # Kotlin/Java 代码
│       └── res/
│           ├── values/
│           │   └── strings.xml   # ⭐ 字符串资源
│           ├── values-en/         # 英语资源 (未来)
│           └── layout/            # 布局文件
```

## 团队协作提示

### 提交代码前检查

```bash
# 1. 确保没有硬编码文本
grep -r "\"面試" app/src/main/java/

# 2. 确保没有硬编码 Emoji
grep -r "\"📊" app/src/main/java/

# 3. 检查编译
./gradlew clean assembleDebug
```

### Code Review 要点

- [ ] 新文本是否添加到 `strings.xml`？
- [ ] Emoji 是否存储在 `strings.xml`？
- [ ] XML 文件是否包含编码声明？
- [ ] 是否使用了格式化字符串而不是字符串拼接？

---

**提示**: 将此文件加入书签，随时查阅！

