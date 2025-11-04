# Firebase 大學數據遷移說明

## 📋 問題診斷結果

根據診斷工具的結果，我們發現 Firebase 中的數據結構是：

**當前結構（錯誤）：**
```
/uni/uni/{大學名稱}/{大學名稱}
```

例如：
- `/uni/uni/上海交通大學/上海交通大學`
- `/uni/uni/中國海洋大學/中國海洋大學`
- `/uni/uni/中國科學院大學/中國科學院大學`

**應該的結構（正確）：**
```
/uni/uni/universities/{大學名稱}
```

例如：
- `/uni/uni/universities/上海交通大學`
- `/uni/uni/universities/中國海洋大學`
- `/uni/uni/universities/中國科學院大學`

## 🔧 解決方案

### 方案 1: 使用 Firebase Console 手動遷移（推薦）

1. **打開 Firebase Console**
   - 訪問: https://console.firebase.google.com/
   - 選擇您的項目

2. **進入 Firestore Database**
   - 點擊左側菜單的 "Firestore Database"

3. **遷移數據**
   
   對於每所大學，執行以下操作：

   a. **複製數據**
      - 導航到 `/uni/uni/上海交通大學/上海交通大學`
      - 點擊文檔，查看所有字段
      - 記下所有字段和值

   b. **創建新文檔**
      - 導航到 `/uni/uni/`
      - 點擊 "開始集合"
      - 集合 ID: `universities`
      - 文檔 ID: `上海交通大學`
      - 添加所有字段和值（從步驟 a 複製）

   c. **重複上述步驟**
      - 對 `中國海洋大學` 和 `中國科學院大學` 重複相同操作

4. **驗證**
   - 確保新路徑 `/uni/uni/universities/` 下有 3 個文檔
   - 每個文檔都包含完整的大學數據

5. **測試應用程式**
   - 重新啟動應用程式
   - 檢查大學數據是否正確顯示

### 方案 2: 使用自動化腳本（需要服務帳號金鑰）

如果您有 Firebase 服務帳號金鑰，可以使用自動化腳本：

1. **獲取服務帳號金鑰**
   - 在 Firebase Console 中，點擊 "項目設置"
   - 選擇 "服務帳號" 標籤
   - 點擊 "生成新的私密金鑰"
   - 下載 JSON 文件並重命名為 `serviceAccountKey.json`
   - 將文件放在項目根目錄

2. **安裝依賴**
   ```bash
   npm install firebase-admin
   ```

3. **運行遷移腳本**
   ```bash
   node 遷移大學數據.js
   ```

## 📝 遷移後的代碼更改

以下代碼已經更新為使用新路徑 `/uni/uni/universities/`：

1. ✅ `FirebaseUniversityRepository.kt`
2. ✅ `FirebaseDataImporter.kt`
3. ✅ 其他相關文件

## ⚠️ 注意事項

1. **不要刪除舊數據**
   - 在確認新路徑工作正常之前，保留舊數據作為備份

2. **數據完整性**
   - 確保遷移時所有字段都被正確複製
   - 特別注意：`images`, `website`, `metadata` 等字段

3. **測試**
   - 遷移後務必測試應用程式的所有功能
   - 確認大學列表、搜索、詳情頁面都正常工作

## 🎯 驗證步驟

遷移完成後，使用診斷工具驗證：

1. 在手機上啟動診斷工具：
   ```bash
   adb shell am start -n com.youthcareerguide.app/.debug.FirebasePathDiagnosticActivity
   ```

2. 點擊"開始診斷"按鈕

3. 確認以下結果：
   - ✅ 測試 2: `/uni/uni/` 文檔存在
   - ✅ 測試 3: 找到子集合 `universities` (包含 3 個文檔)

## 📞 需要幫助？

如果遇到問題，請提供以下信息：
- 診斷工具的截圖
- Firebase Console 的截圖（顯示數據結構）
- 應用程式的日誌輸出

