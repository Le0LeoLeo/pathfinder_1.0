# SerpAPI 集成測試指南

## 🎯 測試目標

驗證新的 SerpAPI Google News 集成是否正常工作，包括：
- ✅ API 調用成功
- ✅ 緩存機制運作
- ✅ 數據正確顯示
- ✅ 錯誤處理完善

---

## 🚀 快速測試步驟

### 方法 1: 使用測試 Activity（推薦）

1. **添加測試入口到 MainActivity**

在 `MainActivity.kt` 中添加測試按鈕（臨時）:

```kotlin
// 在 onCreate 或某個測試按鈕的點擊事件中
val testButton = Button(this).apply {
    text = "測試 SerpAPI"
    setOnClickListener {
        startActivity(Intent(this@MainActivity, 
            Class.forName("com.youthcareerguide.app.test.SerpApiTestActivity")))
    }
}
// 添加到布局
```

2. **運行應用並點擊測試按鈕**

3. **執行各項測試**:
   - 點擊 "測試獲取新聞（使用緩存）" → 第一次會調用 API（較慢）
   - 再次點擊 → 應該很快返回（使用緩存）
   - 點擊 "強制刷新新聞" → 跳過緩存，重新調用 API
   - 點擊 "查看緩存統計" → 查看緩存數據

4. **查看日誌輸出**:
```
adb logcat | grep -E "SerpApiNewsService|UniversityNewsService|SerpApiTestActivity"
```

---

### 方法 2: 直接測試首頁

1. **正常啟動應用**

2. **導航到首頁**

3. **觀察新聞加載**:
   - 應該看到載入指示器
   - 新聞應該顯示出來
   - 查看日誌確認是否使用了 SerpAPI

4. **測試刷新功能**:
   - 下拉刷新（如果實現了）
   - 或者關閉應用再打開

---

## 📋 測試檢查清單

### ✅ API 調用測試

- [ ] 第一次啟動能成功獲取新聞
- [ ] 日誌顯示 "✅ API 響應成功"
- [ ] 顯示至少 5 條新聞
- [ ] 新聞標題為繁體中文
- [ ] 新聞來源正確顯示

**預期日誌**:
```
D/SerpApiNewsService: 🚀 開始獲取教育新聞: query=台灣 大學 教育
D/SerpApiNewsService: 📡 請求 URL: https://serpapi.com/search.json?...
D/SerpApiNewsService: ✅ API 響應成功，開始解析 JSON
D/SerpApiNewsService: 🎉 成功解析 10 條新聞
```

### ✅ 緩存測試

- [ ] 第二次打開應用時新聞立即顯示（<100ms）
- [ ] 日誌顯示 "從緩存獲取"
- [ ] 緩存統計顯示正確數量

**預期日誌**:
```
D/UniversityNewsService: 📦 從緩存獲取 10 條新聞（分類: general）
D/UniversityNewsService: ✅ 從緩存獲取 10 條新聞
```

### ✅ 數據庫驗證

使用 Android Studio Database Inspector:

1. Tools → Database Inspector
2. 選擇運行中的應用
3. 展開 `document_database`
4. 查看 `cached_news` 表

**應該看到**:
- 多條新聞記錄
- `url` 為主鍵（不重複）
- `cachedAt` 時間戳正確
- `expiresAt` = cachedAt + 3600000（1小時後）
- `category` = "general"

### ✅ 刷新測試

- [ ] 點擊刷新按鈕能重新獲取新聞
- [ ] 日誌顯示 "強制刷新"
- [ ] 舊緩存被清除
- [ ] 新數據保存到緩存

**預期日誌**:
```
D/UniversityNewsService: 🔄 強制刷新新聞
D/UniversityNewsService: 🗑️ 清除所有新聞緩存
D/SerpApiNewsService: 🚀 開始獲取教育新聞...
D/UniversityNewsService: 💾 保存 10 條新聞到緩存
```

### ✅ 錯誤處理測試

**測試場景 1: 無網絡連接**
- [ ] 關閉網絡
- [ ] 第一次啟動應用
- [ ] 應該顯示空狀態或錯誤提示
- [ ] 不應該崩潰

**測試場景 2: API 配額用盡**
- [ ] 如果超過100次/月
- [ ] 應該使用緩存數據（如果有）
- [ ] 或顯示友好錯誤信息

---

## 🔍 詳細驗證步驟

### Step 1: 驗證 API Key 配置

檢查 `SerpApiNewsService.kt`:
```kotlin
private const val API_KEY = "fa968c8f39f31e01ac155537ccb12f32701b8783500f840f2a40a064cd08cf03"
```

✅ 應該是您提供的 API Key

### Step 2: 驗證依賴注入

檢查 `NetworkModule.kt`:
```kotlin
@Provides
@Singleton
fun provideSerpApiNewsService(okHttpClient: OkHttpClient): SerpApiNewsService
```

✅ 應該已添加

### Step 3: 驗證數據庫版本

檢查 `DocumentDatabase.kt`:
```kotlin
@Database(
    entities = [..., CachedNews::class],
    version = 4,  // 應該是 4
)
```

✅ 版本號應該是 4

### Step 4: 測試完整流程

```
1. 卸載應用（清除舊數據）
   adb uninstall com.youthcareerguide.app

2. 重新安裝並運行
   ./gradlew installDebug

3. 打開應用，導航到首頁

4. 觀察 Logcat:
   adb logcat -c  # 清空日誌
   adb logcat | grep -E "SerpApi|UniversityNews"

5. 預期看到:
   - 🚀 開始載入新聞
   - 📡 請求 SerpAPI
   - ✅ 成功解析新聞
   - 💾 保存到緩存
   - ✅ 顯示新聞列表

6. 關閉應用，再次打開

7. 預期看到:
   - 📦 從緩存獲取新聞（極快）
   - ✅ 立即顯示新聞列表
```

---

## 🎨 UI 驗證

### 首頁新聞區塊應該顯示:

```
╔══════════════════════════════════╗
║  📰 最新大學資訊                  ║
║  [🔄 刷新按鈕]                   ║
╠══════════════════════════════════╣
║  ┌────────────────────────────┐ ║
║  │ 🔥 [新聞標題]                │ ║
║  │ 📅 2小時前 | 聯合新聞網      │ ║
║  │ [摘要內容...]               │ ║
║  └────────────────────────────┘ ║
║  ┌────────────────────────────┐ ║
║  │ 🔥 [新聞標題]                │ ║
║  │ 📅 5小時前 | 中時新聞網      │ ║
║  │ [摘要內容...]               │ ║
║  └────────────────────────────┘ ║
║  ... (更多新聞)                  ║
╚══════════════════════════════════╝
```

---

## 🐛 常見問題排查

### 問題 1: 顯示空列表

**可能原因**:
1. API Key 無效
2. 網絡連接問題
3. API 配額用盡
4. 解析錯誤

**排查步驟**:
```bash
# 1. 檢查網絡
adb shell ping -c 3 serpapi.com

# 2. 查看詳細錯誤日誌
adb logcat *:E

# 3. 手動測試 API
curl "https://serpapi.com/search.json?engine=google_news&q=台灣+大學&gl=tw&hl=zh-TW&api_key=YOUR_KEY"
```

### 問題 2: 緩存不工作

**可能原因**:
1. 數據庫版本沒有更新
2. Room 遷移失敗
3. 查詢邏輯錯誤

**排查步驟**:
```bash
# 1. 完全卸載應用
adb uninstall com.youthcareerguide.app

# 2. 清除 Android Studio 緩存
Build → Clean Project
Build → Rebuild Project

# 3. 重新安裝
./gradlew installDebug
```

### 問題 3: 應用崩潰

**可能原因**:
1. Hilt 依賴注入配置錯誤
2. Room 數據庫遷移失敗
3. 空指針異常

**排查步驟**:
```bash
# 查看崩潰堆棧
adb logcat | grep -A 20 "FATAL EXCEPTION"
```

---

## ✅ 成功標準

### 基本功能 ✅
- [ ] 能成功獲取新聞（至少5條）
- [ ] 新聞標題和摘要正確顯示
- [ ] 點擊新聞能打開詳情
- [ ] 刷新功能正常工作

### 性能指標 ✅
- [ ] 首次加載時間 < 3秒（API 調用）
- [ ] 緩存加載時間 < 100ms
- [ ] 無內存洩漏
- [ ] 無 ANR (Application Not Responding)

### 穩定性 ✅
- [ ] 無網絡時不崩潰
- [ ] API 錯誤時有友好提示
- [ ] 重複刷新不會導致問題
- [ ] 應用關閉重開數據正常

---

## 📊 測試報告模板

完成測試後，填寫以下報告:

```
===== SerpAPI 集成測試報告 =====

測試日期: ___________
測試人員: ___________
應用版本: ___________

【API 調用】
✅/❌ 成功獲取新聞
✅/❌ 返回數據格式正確
✅/❌ 新聞內容為繁體中文
備註: ___________

【緩存機制】
✅/❌ 緩存保存成功
✅/❌ 緩存讀取成功
✅/❌ 緩存過期機制正常
備註: ___________

【UI 顯示】
✅/❌ 新聞列表正常顯示
✅/❌ 載入指示器正常
✅/❌ 刷新功能正常
備註: ___________

【錯誤處理】
✅/❌ 無網絡時處理正確
✅/❌ API 錯誤時處理正確
✅/❌ 應用無崩潰
備註: ___________

【性能】
首次加載時間: ___ 秒
緩存加載時間: ___ 毫秒
內存使用: ___ MB
備註: ___________

【整體評價】
✅ 通過 / ❌ 未通過

問題列表:
1. ___________
2. ___________
3. ___________

建議:
___________
___________
```

---

## 🎉 測試通過後

如果所有測試通過:

1. ✅ 刪除測試入口代碼
2. ✅ 移除 `SerpApiTestActivity`（或保留供後續調試）
3. ✅ 提交代碼
4. ✅ 部署到測試環境

---

**祝測試順利！** 🚀

