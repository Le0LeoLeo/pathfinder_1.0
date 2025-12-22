# MBTI 推荐大学功能日志监听脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   监听 MBTI 推荐大学功能日志" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "正在清除日志缓冲区..." -ForegroundColor Yellow
adb logcat -c

Write-Host ""
Write-Host "✅ 开始监听，请在手机上操作：" -ForegroundColor Green
Write-Host "   1. 完成 MBTI 测评" -ForegroundColor White
Write-Host "   2. 返回首页" -ForegroundColor White
Write-Host "   3. 观察是否显示推荐大学" -ForegroundColor White
Write-Host ""
Write-Host "按 Ctrl+C 停止监听" -ForegroundColor Yellow
Write-Host "----------------------------------------" -ForegroundColor Cyan
Write-Host ""

adb logcat | Select-String "RecommendedUniversities|HomeViewModel.*推薦|MBTIActivity|mbti_type|UniversityRecommendation"

