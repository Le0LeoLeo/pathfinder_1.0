# 清除APP緩存指南

## 問題說明
修改了歡迎消息後，Android應用仍然顯示舊的歡迎消息，這是因為歡迎消息已經保存在本地數據庫中。

## 解決方法

### 方法1：在Android Studio中清除應用數據（推薦）

1. **停止應用**
   - 在Android Studio中點擊停止按鈕（紅色方塊）

2. **清除應用數據**
   - 在模擬器中，長按應用圖標
   - 選擇「應用信息」或「App info」
   - 點擊「存儲」或「Storage」
   - 點擊「清除數據」或「Clear Data」
   - 確認清除

3. **重新運行應用**
   - 在Android Studio中重新運行應用
   - 現在應該會看到新的歡迎消息

### 方法2：卸載並重新安裝應用

1. **卸載應用**
   ```bash
   adb uninstall com.macau.university.chatbot
   ```

2. **重新構建並安裝**
   - 在Android Studio中點擊「Run」按鈕
   - 應用會重新安裝並顯示新的歡迎消息

### 方法3：使用ADB命令清除數據

```bash
adb shell pm clear com.macau.university.chatbot
```

## 已修改的文件

### Android應用文件
1. `android/app/src/main/java/com/macau/university/chatbot/repository/ChatRepository.kt`
   - 修改了 `getDefaultWelcomeMessage()` 函數
   - 移除了所有表情符號和 `**` 標記

2. `android/app/src/main/java/com/macau/university/chatbot/service/PriorityResponseService.kt`
   - 修改了 `getWelcomeMessage()` 函數
   - 修改了 `getBasicConsultationResponse()` 函數
   - 修改了所有個性化回復函數
   - 移除了所有表情符號和 `**` 標記

3. `android/app/src/main/java/com/macau/university/chatbot/service/MajorSelectionService.kt`
   - 修改了 `generateWelcomeMessage()` 函數
   - 移除了表情符號和 `**` 標記

4. `android/app/src/main/java/com/macau/university/chatbot/viewmodel/MajorSelectionViewModel.kt`
   - 修改了 `sendWelcomeMessage()` 函數
   - 移除了表情符號和 `**` 標記

5. `android/app/src/main/java/com/macau/university/chatbot/service/IntelligentQAService.kt`
   - 修改了系統提示詞
   - 修改了 `formatResponseWithQuestions()` 函數
   - 修改了 `getErrorResponse()` 函數
   - 移除了所有表情符號和 `**` 標記

### 後端文件
6. `android/backend/macau_education_qa_system.py`
   - 修改了歡迎消息
   - 移除了表情符號和 `**` 標記

## 新的歡迎消息格式

```
您好！我是澳門升學AI諮詢助手。

根據2023/24學年數據，95.7%的澳門學生選擇升學！我可以幫您：

升學規劃
• 澳門本地院校（UM、MUST、IFTM等）
• 內地保送生（2025年錄取1,301人）
• 全國聯招（競爭激烈，134人報名僅錄取6人）
• 海外留學選擇

專業選擇
• 根據TME/JAE成績匹配專業
• 熱門專業分析（商科、工程、旅遊等）
• 職業前景評估

申請指導
• JAE志願策略
• 保送申請準備
• 面試技巧分享

我想進一步了解：
• 您目前是高幾的學生？
• 對哪些專業領域比較感興趣？
• 希望了解澳門本地還是內地升學機會？

請告訴我您的具體情況，我會為您提供個性化的升學建議！
```

## 注意事項

1. **清除數據會刪除所有聊天記錄**
   - 如果需要保留聊天記錄，請先備份

2. **需要重新構建應用**
   - 修改代碼後需要重新構建應用才能生效

3. **確認修改生效**
   - 清除數據後重新打開應用
   - 檢查歡迎消息是否已更新
   - 確認沒有表情符號和 `**` 標記

## 驗證步驟

1. ✅ 清除應用數據
2. ✅ 重新運行應用
3. ✅ 檢查歡迎消息格式
4. ✅ 確認沒有表情符號（🎓、📚、🎯、💡、😊等）
5. ✅ 確認沒有 `**` 標記
6. ✅ 測試發送消息，確認回復也沒有表情符號

## 完成！

所有修改已完成，清除應用數據後即可看到新的歡迎消息格式。


