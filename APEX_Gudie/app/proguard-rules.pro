# 青少年職涯指南 App ProGuard 規則

# 保持應用程式類別
-keep class com.youthcareerguide.app.** { *; }

# 保持 Hilt 相關類別
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$ActivityContextWrapper

# 保持 Room 相關類別
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# 保持 Retrofit 相關類別
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class com.google.gson.** { *; }

# 保持 Parcelable 相關類別
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# 保持 Compose 相關類別
-keep class androidx.compose.** { *; }

# 保持資料模型類別
-keep class com.youthcareerguide.core.data.model.** { *; }

# 移除日誌
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# 保持序列化相關
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# 保持列舉
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 保持 R 類別
-keep class **.R$* {
    public static <fields>;
}

# 保持原生方法
-keepclasseswithmembernames class * {
    native <methods>;
}

# 保持 View 相關
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# 保持 Fragment 相關
-keep public class * extends androidx.fragment.app.Fragment {
    public <init>();
}

# 保持 Activity 相關
-keep public class * extends androidx.activity.ComponentActivity {
    public <init>();
}
