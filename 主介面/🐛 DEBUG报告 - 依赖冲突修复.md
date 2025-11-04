# 🐛 DEBUG报告 - BouncyCastle依赖冲突修复

## 问题描述

由于添加了iText PDF生成库，引入了Bouncycastle 1.72版本，但百度AI SDK依赖了旧版Bouncycastle 1.70，导致依赖冲突。

## 冲突库

- `org.bouncycastle:bcprov-jdk15on:1.70` (百度AI SDK)
- `org.bouncycastle:bcpkix-jdk15on:1.70` (百度AI SDK)
- `org.bouncycastle:bcprov-jdk15to18:1.72` (iText)
- `org.bouncycastle:bcpkix-jdk15to18:1.72` (iText)

## 修复方案

排除百度AI SDK中的旧版BouncyCastle，让系统使用iText依赖的新版。

## 修复代码

```gradle
// 百度AI SDK（排除舊版BouncyCastle）
implementation('com.baidu.aip:java-sdk:4.16.8') {
    exclude group: 'org.bouncycastle', module: 'bcprov-jdk15on'
    exclude group: 'org.bouncycastle', module: 'bcpkix-jdk15on'
}

// 确保使用新版 BouncyCastle (iText会自动引入)
// 或显式声明
configurations.all {
    resolutionStrategy {
        force 'org.bouncycastle:bcprov-jdk15to18:1.72'
        force 'org.bouncycastle:bcpkix-jdk15to18:1.72'
    }
}
```

## 验证

编译成功后，运行：
```bash
gradlew.bat :app:dependencies --configuration debugCompileClasspath | findstr bouncycastle
```

应该只看到1.72版本。

## 其他依赖问题修复

1. JitPack仓库已添加（ucrop需要）
2. Kotlin编译错误已修复：
   - DeepSeekRepository.kt - 添加新数据类型的when分支
   - ResumeTemplateRepository.kt - 创建辅助函数简化模板创建

