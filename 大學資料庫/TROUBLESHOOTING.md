# 問題排除指南

## 🚨 **問題：應用程式仍顯示 "DeepSeek API" 訊息**

### **原因分析**
1. 應用程式可能還在使用舊的編譯版本
2. 數據庫中還有舊的預設數據
3. 需要重新編譯和清理緩存

### **解決步驟**

#### 1. **清理項目**
```bash
cd "大學資料庫"
./gradlew clean
```

#### 2. **重新編譯**
```bash
./gradlew build
```

#### 3. **重新安裝應用程式**
- 卸載舊版本應用程式
- 重新安裝新版本

#### 4. **檢查數據庫版本**
- 數據庫版本已更新為 4
- 新增了 MIGRATION_3_4 來清空舊數據
- 確保完全依賴 AI 生成數據

### **預期結果**

重新安裝後，應用程式應該：
- ✅ 顯示 "正在使用百度千帆 AI 生成最新的大學排名數據..."
- ✅ 顯示 "正在連接百度千帆 API..."
- ✅ 不再顯示任何 DeepSeek 相關訊息
- ✅ 顯示 AI 生成的最新 2025 年數據

### **如果問題仍然存在**

1. **檢查 local.properties**
   ```properties
   BAIDU_QIANFAN_API_KEY=bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61
   ```

2. **檢查網路連線**
   - 確保設備連接到網路
   - 百度千帆 API 需要網路連線

3. **檢查 API 金鑰**
   - 確認 API 金鑰正確
   - 檢查是否有使用限制

### **技術細節**

#### **數據庫遷移**
```kotlin
val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        // 清空所有舊數據，完全依賴 AI 生成
        db.execSQL("DELETE FROM universities")
    }
}
```

#### **API 調用**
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

### **驗證步驟**

1. 打開應用程式
2. 檢查是否顯示 "百度千帆 AI" 相關訊息
3. 等待 AI 生成數據
4. 檢查排名和學費是否為最新數據
5. 確認不再有 DeepSeek 相關訊息

如果按照以上步驟操作後問題仍然存在，請提供具體的錯誤訊息或截圖。
