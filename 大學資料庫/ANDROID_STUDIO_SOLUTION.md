# 🎯 **Android Studio 解決方案**

## **問題描述**
即使代碼已經更新為使用百度千帆 API，應用程式仍然顯示 "開始調用 DeepSeek API,請稍候..." 的訊息。

## **根本原因**
這是 Android Studio 的緩存問題，即使代碼已更新，編譯的 APK 可能還包含舊代碼。

## **解決步驟**

### **步驟 1: 清理 Android Studio 緩存**

在 Android Studio 中：
1. 點擊 **File** → **Invalidate Caches and Restart**
2. 選擇 **Invalidate and Restart**
3. 等待 Android Studio 重新啟動

### **步驟 2: 清理項目緩存**

在 Android Studio 中：
1. 點擊 **Build** → **Clean Project**
2. 等待清理完成
3. 點擊 **Build** → **Rebuild Project**

### **步驟 3: 檢查代碼是否正確更新**

確認以下文件已正確更新：
- ✅ `MainViewModel.kt` - 顯示 "百度千帆 API" 訊息
- ✅ `RemoteRankingUpdater.kt` - 使用 `BaiduQianfanApi`
- ✅ `AppDatabase.kt` - 數據庫版本已更新為 4
- ✅ `build.gradle` - 包含 `BAIDU_QIANFAN_API_KEY`

### **步驟 4: 完全卸載舊應用程式**

在 Android Studio 中：
1. 點擊 **Run** → **Edit Configurations**
2. 在 **Before launch** 部分，點擊 **+** 按鈕
3. 選擇 **Gradle-aware Make**
4. 在 **Gradle project** 中輸入 `:app:uninstallAll`
5. 點擊 **OK**

或者手動卸載：
```bash
adb uninstall com.example.unidb
```

### **步驟 5: 重新安裝應用程式**

在 Android Studio 中：
1. 點擊 **Run** → **Run 'app'**
2. 或者點擊 **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
3. 然後手動安裝生成的 APK

### **步驟 6: 清除應用程式數據**

在設備上：
1. 進入 **設定** → **應用程式管理**
2. 找到 **大學資料庫** 應用程式
3. 點擊 **儲存空間**
4. 點擊 **清除資料** 和 **清除快取**

## **驗證結果**

重新安裝後，您應該看到：

### **✅ 正確的訊息**
- "正在使用百度千帆 AI 生成最新的大學排名數據..."
- "正在連接百度千帆 API..."
- "🔄 開始調用百度千帆 API，請稍候..."

### **❌ 不再顯示**
- "開始調用 DeepSeek API,請稍候..."
- 任何 DeepSeek 相關訊息

### **✅ 數據更新**
- 顯示 AI 生成的最新 2025 年排名
- 顯示真實的學費數據（不是8000元的舊數據）
- 完全依賴百度千帆 AI 的網路搜尋功能

## **如果問題仍然存在**

### **方案 A: 手動清理**
1. 關閉 Android Studio
2. 刪除項目中的 `app/build` 目錄
3. 刪除項目中的 `.gradle` 目錄
4. 重新打開 Android Studio
5. 重新編譯項目

### **方案 B: 檢查代碼**
1. 確認所有文件都已正確更新
2. 檢查是否有遺漏的 DeepSeek 引用
3. 確認數據庫版本已更新

### **方案 C: 強制數據庫重置**
1. 卸載應用程式
2. 刪除設備上的應用程式數據
3. 重新安裝

## **技術細節**

### **數據庫遷移**
```kotlin
val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        // 清空所有舊數據，完全依賴 AI 生成
        db.execSQL("DELETE FROM universities")
    }
}
```

### **API 調用**
```kotlin
val resp = qianfan.chat(
    QianfanRequest(
        messages = listOf(
            QianfanMessage("user", prompt)
        ),
        temperature = 0.1
    )
)
```

## **重要提醒**

- 必須完全卸載舊版本
- 必須清除所有應用程式數據
- 必須使用新編譯的 APK
- 確保網路連線正常（百度千帆 API 需要網路）
- 如果使用 Android Studio，必須清理緩存

## **預期行為**

1. **首次啟動**
   - 顯示 "正在使用百度千帆 AI 生成最新的大學排名數據..."
   - AI 會搜尋並生成最新的 2025 年大學排名
   - 包含真實的學費數據

2. **刷新功能**
   - 顯示 "正在連接百度千帆 API..."
   - 使用百度千帆 AI 的內建網路搜尋功能
   - 更新排名和學費數據

3. **完全 AI 驅動**
   - 不再使用任何預設數據
   - 所有數據都來自 AI 的網路搜尋
   - 確保數據的時效性和準確性

## 🎉 **完成！**

按照以上步驟操作後，應用程式應該完全使用百度千帆 AI API，不再顯示任何 DeepSeek 相關訊息！
