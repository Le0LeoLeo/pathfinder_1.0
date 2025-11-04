@echo off
chcp 65001 >nul
echo ========================================
echo    监听 MBTI 推荐大学功能日志
echo ========================================
echo.
echo 正在清除日志缓冲区...
adb logcat -c
echo.
echo ✅ 开始监听，请在手机上操作：
echo    1. 完成 MBTI 测评
echo    2. 返回首页
echo    3. 观察是否显示推荐大学
echo.
echo 按 Ctrl+C 停止监听
echo ----------------------------------------
echo.
adb logcat | findstr /C:"RecommendedUniversities" /C:"推薦" /C:"MBTIActivity" /C:"mbti_type" /C:"UniversityRecommendation"

