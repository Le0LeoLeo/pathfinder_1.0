# 表情識別模型說明

## 模型文件

請將訓練好的表情識別模型文件放置在此目錄：

```
app/src/main/assets/emotion_model.tflite
```

## 模型要求

- **輸入格式**: 48x48 灰度圖像
- **輸出格式**: 7 個類別的概率分布
- **類別順序**: 
  1. Angry (生氣)
  2. Disgust (厭惡)
  3. Fear (恐懼)
  4. Happy (開心)
  5. Sad (悲傷)
  6. Surprise (驚訝)
  7. Neutral (中性)

## 獲取模型

### 方法 1: 使用 FaceEMR 預訓練模型

從 FaceEMR GitHub 項目下載預訓練模型：
```
https://github.com/robi56/FaceEMR
```

### 方法 2: 使用 FER2013 數據集訓練

1. 下載 FER2013 數據集
2. 使用 TensorFlow/Keras 訓練 CNN 模型
3. 轉換為 TFLite 格式

### 方法 3: 使用現成的 TFLite 模型

可以從以下資源獲取：
- TensorFlow Hub
- Kaggle Models
- GitHub 開源項目

## 模型轉換示例

如果您有 Keras 模型，可以使用以下代碼轉換為 TFLite：

```python
import tensorflow as tf

# 加載 Keras 模型
model = tf.keras.models.load_model('emotion_model.h5')

# 轉換為 TFLite
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
tflite_model = converter.convert()

# 保存
with open('emotion_model.tflite', 'wb') as f:
    f.write(tflite_model)
```

## 測試模型

在集成到應用之前，建議先測試模型：

1. 使用 Python 測試模型準確性
2. 驗證輸入/輸出格式
3. 檢查推理速度

## 注意事項

- 模型文件大小建議 < 10MB
- 確保模型使用 Float32 輸入
- 測試不同光照條件下的性能









