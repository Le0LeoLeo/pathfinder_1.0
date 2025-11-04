# 🔧 Gradle构建问题解决指南

## 问题描述
您遇到的错误是Java版本兼容性问题：
- 错误：`Unsupported class file major version 65`
- 原因：Java 21与Gradle 8.0不完全兼容

## ✅ 已完成的修复

### 1. 降级Gradle版本
- 从Gradle 8.0降级到7.6.1
- 更新了`gradle/wrapper/gradle-wrapper.properties`

### 2. 更新Android Gradle Plugin
- 从8.1.4降级到7.4.2
- 更新了`build.gradle`

### 3. 调整Android SDK版本
- compileSdk从34降级到33
- targetSdk从34降级到33

### 4. 更新依赖版本
- 调整了所有AndroidX库版本以匹配新的AGP

## 🚀 解决步骤

### 步骤1：清理缓存
在项目根目录运行以下命令：

**Windows:**
```cmd
# 运行清理脚本
clean_build.bat

# 或者手动运行
gradlew --stop
gradlew clean
```

**Mac/Linux:**
```bash
# 停止Gradle守护进程
./gradlew --stop

# 清理项目
./gradlew clean

# 清理Gradle缓存
rm -rf ~/.gradle/caches
rm -rf ~/.gradle/daemon
rm -rf .gradle
rm -rf app/build
rm -rf build
```

### 步骤2：重新构建
```cmd
gradlew build
```

### 步骤3：运行项目
```cmd
gradlew assembleDebug
```

## 🔍 如果问题仍然存在

### 方案A：检查Java版本
```cmd
java -version
```
确保您使用的是Java 11或Java 17（推荐）

### 方案B：设置JAVA_HOME
如果您的系统有多个Java版本，设置JAVA_HOME指向Java 11或17：

**Windows:**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-11.0.x
```

**Mac/Linux:**
```bash
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
```

### 方案C：使用Android Studio的Gradle Wrapper
1. 在Android Studio中打开项目
2. 点击"File" → "Sync Project with Gradle Files"
3. 等待同步完成

## 📋 版本兼容性表

| Java版本 | Gradle版本 | Android Gradle Plugin |
|----------|------------|----------------------|
| Java 8   | 6.7.1      | 4.2.2               |
| Java 11  | 7.6.1      | 7.4.2               |
| Java 17  | 8.0        | 8.0.0               |
| Java 21  | 8.4        | 8.1.0               |

## 🎯 推荐配置

对于您的项目，推荐使用：
- **Java 11** 或 **Java 17**
- **Gradle 7.6.1**
- **Android Gradle Plugin 7.4.2**

## 🆘 常见问题

### Q: 仍然出现版本错误
A: 确保完全清理了所有缓存，包括用户目录下的.gradle文件夹

### Q: 构建成功但运行失败
A: 检查Android SDK版本，确保安装了API 33

### Q: 依赖冲突
A: 运行`gradlew app:dependencies`查看依赖树

## 📞 获取帮助

如果问题仍然存在，请提供：
1. 完整的错误日志
2. Java版本信息
3. Android Studio版本
4. 操作系统信息

---

修复完成后，您的面試App应该能够正常构建和运行了！🎉
