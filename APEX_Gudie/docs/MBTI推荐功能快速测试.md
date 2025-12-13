# MBTI 推荐功能快速测试指南

## 🚀 快速开始

### 1. 安装最新版本

**Windows PowerShell**:
```powershell
.\gradlew installDebug
```

### 2. 开启日志监听

**方法 1 - 使用便捷脚本（推荐）**:
```powershell
# PowerShell
.\查看MBTI推荐日志.ps1

# 或者 CMD
.\查看MBTI推荐日志.bat
```

**方法 2 - 直接命令**:
```powershell
# PowerShell (使用分号，不是 &&)
adb logcat -c; adb logcat | Select-String "RecommendedUniversities|HomeViewModel.*推薦|MBTIActivity|mbti_type"
```

```bash
# CMD (使用 findstr)
adb logcat -c && adb logcat | findstr /C:"RecommendedUniversities" /C:"MBTIActivity" /C:"mbti_type"
```

---

## 📱 测试步骤

### 步骤 1: 清除旧数据（可选）

如果需要从头测试，先清除旧的 MBTI 数据：

```powershell
adb shell pm clear com.youthcareerguide.app
```

⚠️ **注意**: 这会清除所有应用数据！

### 步骤 2: 完成 MBTI 测评

1. 打开应用
2. 进入"设置"或"MBTI 测评"
3. 完成所有 40 道题
4. 提交测评

**预期日志**：
```
MBTIActivity: ✅ 保存 MBTI 結果成功: INTJ
MBTIActivity:    E/I: 35/65
MBTIActivity:    S/N: 40/60
MBTIActivity:    T/F: 70/30
MBTIActivity:    J/P: 55/45
```

### 步骤 3: 返回首页

点击"返回首頁"按钮

**预期日志**：
```
RecommendedUniversities: 🔄 首頁恢復，重新檢查 MBTI 數據
RecommendedUniversities:    mbti_type: INTJ
RecommendedUniversities: ✅ 發現 MBTI 數據，重新載入推薦

HomeViewModel: 🎯 開始載入推薦大學...

UniversityRecommendation: 🎯 開始獲取推薦大學
UniversityRecommendation:    用戶 MBTI: INTJ
UniversityRecommendation:    興趣: 科技、AI
UniversityRecommendation:    最多推薦: 5 所
UniversityRecommendation: 📥 從 Firebase 載入大學列表...
UniversityRecommendation: ✅ 從 Firebase 獲取到 82 所大學
UniversityRecommendation: 🤖 開始呼叫 DeepSeek AI 進行分析...
UniversityRecommendation: ✅ 成功獲取 5 個推薦
UniversityRecommendation:    1. 香港大學 (匹配度: 92%)
UniversityRecommendation:    2. 香港中文大學 (匹配度: 89%)
UniversityRecommendation:    3. 香港科技大學 (匹配度: 87%)
UniversityRecommendation:    4. 香港城市大學 (匹配度: 85%)
UniversityRecommendation:    5. 香港理工大學 (匹配度: 83%)

HomeViewModel: ✅ 成功載入 5 個推薦
```

### 步骤 4: 验证 UI

在首页应该看到：

```
┌─────────────────────────────────────┐
│  🎯 推薦大學                         │
│  基於您的 MBTI 和興趣                │
├─────────────────────────────────────┤
│  ┌───────────┐  ┌───────────┐       │
│  │ 🏛️        │  │ 🏛️        │       │
│  │香港大學   │  │香港中文   │  ...  │
│  │92% 匹配   │  │89% 匹配   │       │
│  │您的INTJ   │  │研究導向   │       │
│  │性格適合...│  │適合您...  │       │
│  └───────────┘  └───────────┘       │
└─────────────────────────────────────┘
```

✅ **测试通过标准**：
- 显示 5 张大学卡片
- 每张卡片有：大学名称、匹配度、推荐理由
- 可以点击进入大学详情页

---

## 🐛 故障排除

### 问题 1: 没有看到保存日志

**可能原因**：
- 测评未完成（需要完成所有 40 题）
- 应用版本不是最新的

**解决方案**：
```powershell
# 重新安装
.\gradlew installDebug

# 检查应用版本
adb shell dumpsys package com.youthcareerguide.app | Select-String "versionName"
```

### 问题 2: mbti_type 显示为 null

**可能原因**：
- 数据保存失败
- 使用了旧版本应用

**诊断步骤**：
```powershell
# 查看 SharedPreferences 文件
adb shell "run-as com.youthcareerguide.app cat /data/data/com.youthcareerguide.app/shared_prefs/mbti_results.xml"
```

**预期内容**：
```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="mbti_type">INTJ</string>
    <int name="e_score" value="35" />
    <int name="i_score" value="65" />
    ...
</map>
```

如果文件为空或不存在，说明保存失败。

### 问题 3: 未调用推荐服务

**可能原因**：
- MBTI 数据读取失败
- 网络问题
- Firebase 配置问题

**诊断步骤**：
```powershell
# 查看完整日志
adb logcat -d > full_log.txt
```

查找错误信息：
- `❌` 开头的错误日志
- `Exception`、`Error` 关键字

### 问题 4: AI 推荐失败

**可能原因**：
- DeepSeek AI API 配置问题
- 网络连接问题
- API 额度用尽

**解决方案**：
1. 检查网络连接
2. 检查 API 配置文件
3. 查看 API 使用量

---

## 📊 测试检查表

### 基础功能测试

- [ ] 应用安装成功
- [ ] 日志监听正常
- [ ] 可以进入 MBTI 测评
- [ ] 可以完成所有 40 题
- [ ] 提交后看到结果页面
- [ ] 看到保存成功日志
- [ ] 返回首页

### 推荐功能测试

- [ ] 首页恢复日志出现
- [ ] 读取到 mbti_type
- [ ] 调用推荐服务
- [ ] Firebase 加载成功
- [ ] AI 分析成功
- [ ] 获取到 5 个推荐
- [ ] UI 显示推荐卡片

### UI 交互测试

- [ ] 卡片显示完整（名称、匹配度、理由）
- [ ] 可以点击卡片
- [ ] 跳转到大学详情页正确
- [ ] 返回首页后推荐仍然显示
- [ ] 下次打开应用推荐仍然存在

### 数据持久性测试

- [ ] 关闭应用
- [ ] 重新打开应用
- [ ] 首页仍显示推荐大学
- [ ] 推荐内容与之前一致
- [ ] 不需要重新获取（使用缓存）

---

## 🎯 性能测试

### 首次加载（无缓存）

1. 清除应用数据
2. 完成 MBTI 测评
3. 记录时间

**预期**：
- MBTI 保存: < 50ms
- Firebase 加载: 1-3 秒
- AI 分析: 3-8 秒
- 总时间: 5-15 秒

### 后续加载（有缓存）

1. 关闭应用
2. 重新打开
3. 记录时间

**预期**：
- 推荐显示: < 500ms
- 不调用 AI（使用缓存）

---

## 📝 测试报告模板

```
## MBTI 推荐功能测试报告

**测试日期**: 2024-10-30
**测试人员**: [您的名字]
**应用版本**: 3.0.5
**设备信息**: [设备型号 + Android 版本]

### 测试结果

#### ✅ 通过的测试
1. MBTI 数据保存成功
2. 首页读取 MBTI 数据
3. 调用推荐服务
4. ...

#### ❌ 失败的测试
1. [描述问题]
   - 预期: [预期行为]
   - 实际: [实际行为]
   - 日志: [相关日志]

#### 📊 性能数据
- MBTI 保存时间: XX ms
- 推荐加载时间: XX 秒
- UI 响应时间: XX ms

#### 📸 截图
[附上相关截图]

#### 📋 完整日志
[附上相关日志片段]

### 总结
[整体评价和建议]
```

---

## 🔧 常用命令速查

```powershell
# 安装应用
.\gradlew installDebug

# 清除应用数据
adb shell pm clear com.youthcareerguide.app

# 查看 MBTI 数据
adb shell "run-as com.youthcareerguide.app cat /data/data/com.youthcareerguide.app/shared_prefs/mbti_results.xml"

# 监听日志 (PowerShell)
adb logcat -c; adb logcat | Select-String "RecommendedUniversities|MBTIActivity"

# 监听日志 (CMD)
adb logcat -c && adb logcat | findstr /C:"RecommendedUniversities" /C:"MBTIActivity"

# 导出完整日志
adb logcat -d > debug.log

# 查看应用版本
adb shell dumpsys package com.youthcareerguide.app | Select-String "versionName"

# 重启应用
adb shell am force-stop com.youthcareerguide.app
adb shell am start -n com.youthcareerguide.app/.MainActivity
```

---

## 📚 相关文档

1. **[MBTI完成后推荐大学未开启-修复完成.md](./MBTI完成后推荐大学未开启-修复完成.md)**
   - 详细的修复说明
   - 代码变更详情

2. **[MBTI推荐大学功能测试指南.md](./MBTI推荐大学功能测试指南.md)**
   - 完整的测试指南
   - 深度故障排除

3. **[推薦大學功能實現完成.md](../推薦大學功能實現完成.md)**
   - 功能实现细节

---

## 💡 提示

1. **PowerShell 语法注意**：
   - ✅ 使用 `;` 分隔命令
   - ❌ 不要使用 `&&`（这是 Bash 语法）

2. **日志过滤技巧**：
   - 使用 `Select-String` 而不是 `grep`（PowerShell）
   - 使用 `findstr` 而不是 `grep`（CMD）

3. **测试建议**：
   - 第一次测试前清除旧数据
   - 保持日志监听开启
   - 记录完整的操作步骤

4. **性能优化**：
   - 推荐数据会缓存
   - 不需要每次都调用 AI
   - 7 天内数据有效

---

**更新日期**: 2024-10-30  
**版本**: 1.0  
**状态**: ✅ 可用

