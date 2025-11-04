# Firebase 權限問題修復指南

## 問題描述
應用程式顯示錯誤：`PERMISSION_DENIED: Missing or insufficient permissions`

這是因為 Firebase Firestore 的安全規則阻止了對數據的訪問。

## 解決方案

### 方案 1：更新 Firebase Console 中的安全規則（推薦用於開發/測試）

1. **登入 Firebase Console**
   - 前往：https://console.firebase.google.com/
   - 選擇您的專案

2. **進入 Firestore Database**
   - 在左側選單點擊 "Firestore Database"
   - 點擊上方的 "規則" (Rules) 標籤

3. **更新安全規則為測試模式**
   
   將規則更改為以下內容：
   
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /{document=**} {
         allow read, write: if true;
       }
     }
   }
   ```

4. **發布規則**
   - 點擊 "發布" (Publish) 按鈕
   - 等待幾秒鐘讓規則生效

5. **重新啟動應用程式**

⚠️ **重要提示**：此規則允許所有人讀寫數據，僅適用於開發/測試環境！

---

### 方案 2：使用 Firebase CLI 部署規則

如果您已安裝 Firebase CLI，可以使用專案根目錄的 `firestore.rules` 檔案：

```bash
# 1. 安裝 Firebase CLI（如果尚未安裝）
npm install -g firebase-tools

# 2. 登入 Firebase
firebase login

# 3. 初始化專案（如果尚未初始化）
firebase init firestore

# 4. 部署規則
firebase deploy --only firestore:rules
```

---

### 方案 3：添加測試數據（可選）

如果 Firestore 中沒有大學數據，您可以：

#### 3.1 使用 Firebase Console 手動添加

1. 在 Firestore Database 中點擊 "開始集合" (Start collection)
2. 集合 ID 輸入：`universities`
3. 添加第一個文檔：
   - 文檔 ID：`uni001`（或自動生成）
   - 字段：
     ```
     id: "uni001"
     name: "國立台灣大學"
     name_en: "National Taiwan University"
     city: "台北市"
     ranking: {
       domestic: 1,
       qs: 69
     }
     type: "PUBLIC"
     website: "https://www.ntu.edu.tw"
     ```

#### 3.2 使用應用程式內建的測試工具

1. 在應用程式中找到 "設定" (Settings) 頁面
2. 啟用 "開發者模式" (Developer Mode)
3. 點擊 "測試 Firebase 連接" 按鈕
4. 這會測試連接並可能提供更多診斷訊息

---

## 驗證修復

1. **清除應用程式數據**
   - 在手機的設定中找到應用程式
   - 清除快取和數據

2. **重新安裝應用程式**
   ```bash
   .\gradlew.bat installDebug
   ```

3. **檢查 Logcat**
   ```bash
   adb logcat -s FirebaseUniversityRepository:V
   ```
   
   應該會看到類似以下的成功訊息：
   ```
   Successfully loaded universities from Firebase
   ```

---

## 常見問題

### Q: 為什麼我看到 "Unknown calling package name 'com.google.android.gms'"？
**A**: 這是 Google Play Services 的警告，不會影響功能。確保您的模擬器或手機有安裝 Google Play Services。

### Q: 規則已更新但仍然顯示權限錯誤？
**A**: 
1. 確認規則已成功發布（在 Firebase Console 檢查）
2. 等待 1-2 分鐘讓規則完全生效
3. 清除應用程式快取並重新啟動
4. 檢查網路連接

### Q: 如何查看更詳細的錯誤訊息？
**A**: 使用 adb logcat：
```bash
adb logcat | findstr "Firebase"
```

### Q: 生產環境應該使用什麼規則？
**A**: 使用 `docs/firestore.rules` 中的完整規則，該規則包含：
- 基於角色的訪問控制
- 資料驗證
- 防止未授權訪問

---

## 下一步

### 設置身份驗證（生產環境必需）

1. **啟用 Firebase Authentication**
   - 在 Firebase Console 中啟用 Email/Password 認證
   - 或啟用 Google Sign-In

2. **更新安全規則**
   - 使用 `docs/firestore.rules` 中的完整規則
   - 這些規則需要用戶認證

3. **在應用程式中實現登入功能**
   - 使用現有的 `feature:auth` 模組
   - 確保用戶在訪問數據前已登入

---

## 快速檢查清單

- [ ] Firebase Console 中的 Firestore Database 已啟用
- [ ] 安全規則已更新為測試模式
- [ ] `google-services.json` 檔案存在於 `app/` 目錄
- [ ] 應用程式已重新編譯和安裝
- [ ] 網路連接正常
- [ ] Google Play Services 已安裝（模擬器或實體手機）

---

## 技術細節

### 當前配置
- **Firebase SDK**: 已整合
- **Firestore 集合**: `universities`, `departments`, `admissions`, etc.
- **離線快取**: 已啟用
- **Repository**: `FirebaseUniversityRepository`

### 檔案位置
- 測試模式規則: `firestore.rules`
- 生產模式規則: `docs/firestore.rules`
- Firebase 配置: `app/google-services.json`
- Repository: `core/data/src/main/java/com/youthcareerguide/core/data/firebase/FirebaseUniversityRepository.kt`

---

## 聯絡支援

如果問題仍然存在，請：
1. 檢查 Logcat 完整日誌
2. 確認 Firebase 專案配置正確
3. 驗證 `google-services.json` 與 Firebase Console 中的專案匹配

---

**最後更新**: 2024-10-25
**適用版本**: v1.0.0+

