# JDK Image Transform 错误完整解决方案

## 问题症状

```
Error while executing process C:\Program Files\Android\Android Studio\jbr\bin\jlink.exe
Failed to transform core-for-system-modules.jar
```

这是一个 Gradle + Android Gradle Plugin 与 JDK 工具链的兼容性问题。

## 🔧 解决方案（按优先级）

### 方案 1：使用提供的清理脚本（最推荐）

**步骤：**

1. **关闭 Android Studio**

2. **双击运行** `彻底修复构建.bat`
   - 这会清理所有 Gradle 缓存
   - 停止所有 Gradle Daemon 进程

3. **重新打开 Android Studio**

4. **在 Android Studio 中**：
   ```
   File → Invalidate Caches... → Invalidate and Restart
   ```

5. **等待重启后同步**：
   ```
   File → Sync Project with Gradle Files
   ```

6. **使用命令行构建**：
   - 双击 `直接构建.bat`
   - 或在项目根目录打开 CMD：
     ```bat
     gradlew.bat clean
     gradlew.bat assembleDebug --no-daemon --no-build-cache
     ```

---

### 方案 2：手动删除 Gradle 缓存

**在 Windows 资源管理器中删除：**

1. **项目缓存**：
   ```
   D:\APP_CPA\履歷編寫\.gradle
   D:\APP_CPA\履歷編寫\build
   D:\APP_CPA\履歷編寫\app\build
   ```

2. **用户级 Gradle 缓存**：
   ```
   C:\Users\<你的用户名>\.gradle\caches
   C:\Users\<你的用户名>\.gradle\daemon
   ```

3. **重启 Android Studio**

4. **同步并构建**

---

### 方案 3：使用不同的 JDK

**在 Android Studio 中：**

1. **File → Settings**

2. **Build, Execution, Deployment → Build Tools → Gradle**

3. **Gradle JDK**: 选择 **"Embedded JDK"** 或 **"JDK 17"**

4. **点击 OK**

5. **File → Sync Project with Gradle Files**

---

### 方案 4：禁用 Gradle Daemon

**在项目根目录创建或编辑 gradle.properties：**

```properties
# 已有的配置
android.enableJdkImageTransform=false
org.gradle.configuration-cache=false

# 添加这些
org.gradle.daemon=false
org.gradle.parallel=false
```

**然后清理并重新构建。**

---

### 方案 5：降级 Gradle 版本（如果其他方法都失败）

**修改 `gradle/wrapper/gradle-wrapper.properties`：**

将 Gradle 版本从 9.0 降级到 8.2：

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.2-bin.zip
```

**然后：**
```bat
gradlew.bat wrapper --gradle-version 8.2
gradlew.bat clean
gradlew.bat assembleDebug
```

---

## 📋 验证配置

### 检查 gradle.properties 应包含：

```properties
# JDK Transform
android.enableJdkImageTransform=false

# Configuration Cache
org.gradle.configuration-cache=false

# 中文路径支持
android.overridePathCheck=true
```

### 检查 build.gradle.kts (如果需要)

在 `app/build.gradle.kts` 的 `android` 块中添加：

```kotlin
android {
    // ... 其他配置
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
```

---

## 🎯 推荐的完整流程

### 一次性彻底修复：

```bat
REM 1. 停止所有 Gradle 进程
gradlew.bat --stop

REM 2. 清理项目
gradlew.bat clean

REM 3. 删除缓存（在资源管理器中手动删除）
REM    - %USERPROFILE%\.gradle\caches
REM    - 项目的 .gradle 文件夹

REM 4. 使用干净环境构建
gradlew.bat assembleDebug --no-daemon --no-build-cache --stacktrace
```

---

## ❓ 常见问题

### Q: 为什么会出现这个错误？

**A**: 这是 Gradle 9.0 + Android Gradle Plugin + JDK 工具链的兼容性问题。jlink.exe 在某些环境下执行失败。

### Q: 配置为什么不生效？

**A**: Gradle 会缓存配置。必须：
1. 停止所有 Gradle Daemon
2. 清理缓存
3. 重启 Android Studio

### Q: 可以跳过这个步骤吗？

**A**: 可以使用 `--no-daemon` 和 `--no-build-cache` 标志来避免缓存问题。

### Q: 构建成功但 Android Studio 还是报错？

**A**: 
1. Invalidate Caches and Restart
2. 确保关闭了所有项目窗口
3. 重新打开项目

---

## 🚀 快速参考

### 命令行构建（推荐）

```bat
REM 停止 daemon
gradlew.bat --stop

REM 清理
gradlew.bat clean --no-daemon

REM 构建
gradlew.bat assembleDebug --no-daemon --stacktrace

REM 安装到设备
gradlew.bat installDebug --no-daemon
```

### Android Studio 构建

1. **Build → Clean Project**
2. **Build → Rebuild Project**
3. 如果失败：**File → Invalidate Caches → Restart**

---

## 📌 重要提示

- ✅ 使用提供的 `.bat` 脚本最简单
- ✅ 命令行构建比 Android Studio 更可靠
- ✅ 清理缓存是关键
- ✅ 耐心等待，首次构建可能需要 5-10 分钟
- ⚠️ 确保网络连接良好（需要下载依赖）
- ⚠️ 关闭杀毒软件可能有帮助

---

## 🎉 成功标志

当看到：

```
BUILD SUCCESSFUL in Xs
```

说明构建成功！APK 文件在：
```
app\build\outputs\apk\debug\app-debug.apk
```

---

**如果以上所有方法都失败，请考虑将项目移动到英文路径（不含中文）。**

