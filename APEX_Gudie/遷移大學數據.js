const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');

// 初始化 Firebase Admin
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

// 已知的大學名稱列表（從診斷結果中獲得）
const knownUniversities = [
  '上海交通大學',
  '中國海洋大學',
  '中國科學院大學'
];

async function migrateUniversityData() {
  console.log('🚀 開始遷移大學數據...\n');
  
  let successCount = 0;
  let errorCount = 0;
  
  for (const universityName of knownUniversities) {
    try {
      console.log(`📋 處理: ${universityName}`);
      
      // 原路徑: /uni/uni/{大學名稱}/{大學名稱}
      const oldPath = db.collection('uni')
        .doc('uni')
        .collection(universityName)
        .doc(universityName);
      
      // 讀取原數據
      const snapshot = await oldPath.get();
      
      if (!snapshot.exists) {
        console.log(`  ⚠️  數據不存在，跳過`);
        continue;
      }
      
      const data = snapshot.data();
      console.log(`  ✅ 讀取到數據，字段數: ${Object.keys(data).length}`);
      
      // 新路徑: /uni/uni/universities/{大學名稱}
      const newPath = db.collection('uni')
        .doc('uni')
        .collection('universities')
        .doc(universityName);
      
      // 寫入新路徑
      await newPath.set(data);
      console.log(`  ✅ 已寫入新路徑: /uni/uni/universities/${universityName}`);
      
      successCount++;
      
    } catch (error) {
      console.error(`  ❌ 錯誤: ${error.message}`);
      errorCount++;
    }
    
    console.log('');
  }
  
  console.log('========================================');
  console.log('遷移完成！');
  console.log(`✅ 成功: ${successCount} 個大學`);
  console.log(`❌ 失敗: ${errorCount} 個大學`);
  console.log('========================================');
  
  process.exit(0);
}

// 執行遷移
migrateUniversityData().catch(error => {
  console.error('❌ 遷移失敗:', error);
  process.exit(1);
});

