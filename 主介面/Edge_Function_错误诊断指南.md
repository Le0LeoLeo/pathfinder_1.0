# Edge Function 错误诊断指南

## 🔍 错误信息
```
Failed to send a request to the Edge Function
```

## 📋 可能的原因

### 1. **网络连接问题**
- 网络不稳定或断开
- 防火墙阻止了请求
- 代理服务器配置问题

### 2. **CORS 跨域限制**
- 浏览器安全策略阻止跨域请求
- 这是**正常现象**，因为浏览器无法直接调用百度千帆 API

### 3. **服务暂时不可用**
- 目标服务暂时无法访问
- API 端点可能暂时不可用

## ✅ 解决方案

### 对于测试页面 (`test_qianfan_api.html`)

**这是正常现象！** 测试页面设计为：
- ✅ 展示 API 请求格式
- ✅ 生成代码示例
- ✅ 提供使用指南

**不包含：**
- ❌ 实际 API 调用（浏览器 CORS 限制）
- ❌ 实时数据获取

### 对于 Android 应用

项目已完整集成百度千帆 API，可以在应用中正常使用：

1. **API 配置位置**
   - `app/src/main/res/values/strings.xml`
   - 配置项：`qianfan_api_key`

2. **API 使用位置**
   - `core/network/src/main/java/com/youthcareerguide/core/network/BaiduQianfanApi.kt`
   - `core/data/src/main/java/com/youthcareerguide/core/data/service/QianfanAIService.kt`

3. **实际应用场景**
   - AI 助手聊天功能
   - 大学排名数据获取
   - 智能目标分析
   - 内容生成和推荐

## 🔧 诊断步骤

### 1. 检查网络连接
```bash
# 测试网络连接
ping qianfan.baidubce.com
```

### 2. 检查浏览器控制台
- 打开浏览器开发者工具 (F12)
- 查看 Console 标签页
- 查看 Network 标签页，检查失败的请求

### 3. 检查应用日志
如果是在 Android 应用中遇到此错误：
```bash
# 查看应用日志
adb logcat | grep -i "qianfan\|edge\|error"
```

## 📝 测试页面使用说明

测试页面 (`test_qianfan_api.html`) 的功能：

1. **输入测试数据**
   - API Key（可选，仅用于显示格式）
   - 系统提示词
   - 用户消息

2. **生成请求格式**
   - 点击"生成 API 请求格式"按钮
   - 查看生成的 HTTP 请求格式
   - 查看 Kotlin 代码示例

3. **查看使用指南**
   - 了解项目中的 API 使用位置
   - 查看实际应用场景

## ⚠️ 重要提示

1. **浏览器限制**：由于 CORS 限制，浏览器无法直接调用百度千帆 API
2. **实际使用**：所有 API 调用都在 Android 应用中进行
3. **测试方式**：在 Android 应用中测试 API 功能，而不是在浏览器中

## 🚀 下一步

1. ✅ 使用测试页面查看 API 请求格式
2. ✅ 在 Android 应用中测试实际 API 调用
3. ✅ 查看项目文档了解 API 使用方法

## 📚 相关文档

- `docs/百度千帆API使用指南.md` - API 使用详细指南
- `core/network/src/main/java/com/youthcareerguide/core/network/BaiduQianfanApi.kt` - API 客户端实现
- `test_qianfan_api.html` - 测试页面

---

**注意**：如果错误出现在 Android 应用中，请检查：
1. API Key 是否正确配置
2. 网络权限是否已添加
3. 应用日志中的详细错误信息





