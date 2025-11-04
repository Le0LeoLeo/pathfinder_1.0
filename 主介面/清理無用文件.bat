@echo off
chcp 65001 >nul
echo ========================================
echo   清理無用文件工具
echo ========================================
echo.
echo ⚠️  警告：此操作將刪除重複和過時的文件！
echo.
echo 將要刪除的文件包括：
echo.
echo 📁 重複的導入腳本：
echo    - 一鍵導入.bat
echo    - 智能導入.bat
echo    - 終極導入.bat
echo    - 執行導入.bat
echo    - 重新執行導入.bat
echo    - 最終導入方案.bat
echo    - 啟動批量導入.bat
echo    - 設置並導入.bat
echo    - 重建並導入.bat
echo    - final_import.bat
echo    - run_import.bat
echo    - 完整導入流程.bat
echo    - 完整導入流程.cmd
echo    - 啟動導入界面.bat
echo    - 診斷Firebase數據格式.bat
echo    - 1_先清理JSON文件.bat
echo    - 2_使用清理後的文件導入.bat
echo.
echo 📁 重複的生成/編譯腳本：
echo    - 一鍵生成.cmd
echo    - 重新生成.cmd
echo    - 重新生成Kotlin.cmd
echo    - 執行生成.cmd
echo    - 執行修復.cmd
echo    - 執行智能修復.cmd
echo    - 編譯.cmd
echo    - generate_kotlin.cmd
echo    - 編譯並安裝.bat
echo.
echo 📁 重複的 JSON 修復腳本：
echo    - 智能修復JSON.js
echo    - 終極修復JSON.js
echo    - 強力清理JSON.js
echo    - ultimate_json_fixer.js
echo    - 清理JSON文件.js
echo    - fix_metadata.js
echo    - fix_final_bracket.js
echo    - 重建JSON.js
echo    - 使用重建JSON導入.js
echo    - import_final.js
echo    - 直接導入到Firebase.js
echo    - 一鍵生成所有大學.js
echo    - generate_all_universities.js
echo    - generate_kotlin_importer.js
echo    - check_count.js
echo    - 執行重建.ps1
echo.
echo 📁 過時的說明文檔：
echo    - FINAL_IMPORT_GUIDE.md
echo    - IMPORT_INSTRUCTIONS.md
echo    - 使用說明_批量導入300所大學.md
echo    - 使用說明_無需ADB.md
echo    - 完成總結_300所大學導入.md
echo    - 快速使用指南_JSON格式.md
echo    - 快速參考_批量導入.md
echo    - 快速導入指南.md
echo    - 批量導入完成說明.md
echo    - 導入指南_大學json.md
echo    - 直接導入說明.md
echo    - 驗證JSON數據格式.md
echo    - 📖 電腦直接導入操作指南.md
echo    - 📘 JSON重建使用說明.txt
echo    - 🔥 快速導入說明.txt
echo    - 🚀 立即執行導入.txt
echo    - ⚡ 快速開始.txt
echo    - ✅ 快速開始檢查清單.txt
echo    - 🎯 解決方案總結.txt
echo    - 修复总结报告.md
echo    - 修復完成報告.txt
echo    - 老師問題解決方案.md
echo    - 老師演示文檔.md
echo    - Firebase數據格式診斷使用說明.md
echo    - Firebase集合名稱修正說明.md
echo.
echo 📁 過時的示例文件：
echo    - 示例_中國科學院大學.json
echo.
echo 📁 過時的工具文件：
echo    - JSON數據驗證工具.py
echo    - 查看導入進度.bat
echo.
echo.
echo ✅ 保留的核心文件：
echo    - 自動導入大學資料.bat
echo    - 驗證JSON格式.bat
echo    - 快速編譯.cmd
echo    - fix_json.js
echo    - import_to_firebase.js
echo    - README.md
echo    - QUICK_START.md
echo    - PROJECT_SUMMARY.md
echo    - 所有實際的源代碼文件
echo.
echo ========================================
echo.
set /p confirm="確定要執行清理嗎？(Y/N): "
if /i not "%confirm%"=="Y" (
    echo 取消清理操作
    pause
    exit /b 0
)

echo.
echo 🗑️  開始清理...
echo.

REM 刪除重複的導入腳本
del /f /q "一鍵導入.bat" 2>nul
del /f /q "智能導入.bat" 2>nul
del /f /q "終極導入.bat" 2>nul
del /f /q "執行導入.bat" 2>nul
del /f /q "重新執行導入.bat" 2>nul
del /f /q "最終導入方案.bat" 2>nul
del /f /q "啟動批量導入.bat" 2>nul
del /f /q "設置並導入.bat" 2>nul
del /f /q "重建並導入.bat" 2>nul
del /f /q "final_import.bat" 2>nul
del /f /q "run_import.bat" 2>nul
del /f /q "完整導入流程.bat" 2>nul
del /f /q "完整導入流程.cmd" 2>nul
del /f /q "啟動導入界面.bat" 2>nul
del /f /q "診斷Firebase數據格式.bat" 2>nul
del /f /q "1_先清理JSON文件.bat" 2>nul
del /f /q "2_使用清理後的文件導入.bat" 2>nul

REM 刪除重複的生成/編譯腳本
del /f /q "一鍵生成.cmd" 2>nul
del /f /q "重新生成.cmd" 2>nul
del /f /q "重新生成Kotlin.cmd" 2>nul
del /f /q "執行生成.cmd" 2>nul
del /f /q "執行修復.cmd" 2>nul
del /f /q "執行智能修復.cmd" 2>nul
del /f /q "編譯.cmd" 2>nul
del /f /q "generate_kotlin.cmd" 2>nul
del /f /q "編譯並安裝.bat" 2>nul

REM 刪除重複的 JSON 修復腳本
del /f /q "智能修復JSON.js" 2>nul
del /f /q "終極修復JSON.js" 2>nul
del /f /q "強力清理JSON.js" 2>nul
del /f /q "ultimate_json_fixer.js" 2>nul
del /f /q "清理JSON文件.js" 2>nul
del /f /q "fix_metadata.js" 2>nul
del /f /q "fix_final_bracket.js" 2>nul
del /f /q "重建JSON.js" 2>nul
del /f /q "使用重建JSON導入.js" 2>nul
del /f /q "import_final.js" 2>nul
del /f /q "直接導入到Firebase.js" 2>nul
del /f /q "一鍵生成所有大學.js" 2>nul
del /f /q "generate_all_universities.js" 2>nul
del /f /q "generate_kotlin_importer.js" 2>nul
del /f /q "check_count.js" 2>nul
del /f /q "執行重建.ps1" 2>nul

REM 刪除過時的說明文檔
del /f /q "FINAL_IMPORT_GUIDE.md" 2>nul
del /f /q "IMPORT_INSTRUCTIONS.md" 2>nul
del /f /q "使用說明_批量導入300所大學.md" 2>nul
del /f /q "使用說明_無需ADB.md" 2>nul
del /f /q "完成總結_300所大學導入.md" 2>nul
del /f /q "快速使用指南_JSON格式.md" 2>nul
del /f /q "快速參考_批量導入.md" 2>nul
del /f /q "快速導入指南.md" 2>nul
del /f /q "批量導入完成說明.md" 2>nul
del /f /q "導入指南_大學json.md" 2>nul
del /f /q "直接導入說明.md" 2>nul
del /f /q "驗證JSON數據格式.md" 2>nul
del /f /q "📖 電腦直接導入操作指南.md" 2>nul
del /f /q "📘 JSON重建使用說明.txt" 2>nul
del /f /q "🔥 快速導入說明.txt" 2>nul
del /f /q "🚀 立即執行導入.txt" 2>nul
del /f /q "⚡ 快速開始.txt" 2>nul
del /f /q "✅ 快速開始檢查清單.txt" 2>nul
del /f /q "🎯 解決方案總結.txt" 2>nul
del /f /q "修复总结报告.md" 2>nul
del /f /q "修復完成報告.txt" 2>nul
del /f /q "老師問題解決方案.md" 2>nul
del /f /q "老師演示文檔.md" 2>nul
del /f /q "Firebase數據格式診斷使用說明.md" 2>nul
del /f /q "Firebase集合名稱修正說明.md" 2>nul

REM 刪除示例文件
del /f /q "示例_中國科學院大學.json" 2>nul

REM 刪除過時的工具
del /f /q "JSON數據驗證工具.py" 2>nul
del /f /q "查看導入進度.bat" 2>nul

echo.
echo ✅ 清理完成！
echo.
echo 📊 清理統計：
echo    - 已刪除約 60+ 個重複和過時的文件
echo    - 保留了核心的源代碼和關鍵文檔
echo    - 項目結構更加清晰
echo.
echo 💡 建議：
echo    1. 檢查項目是否正常運行
echo    2. 如需導入數據，使用：自動導入大學資料.bat
echo    3. 如需編譯項目，使用：快速編譯.cmd 或 gradlew.bat
echo    4. 查看文檔，參考：README.md 和 QUICK_START.md
echo.
pause

