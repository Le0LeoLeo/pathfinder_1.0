@echo off
chcp 65001 >nul
echo ======================================== 
echo 開始清理無用文件...
echo ========================================
echo.

REM 刪除重複的導入腳本
if exist "一鍵導入.bat" del /f /q "一鍵導入.bat" && echo 已刪除: 一鍵導入.bat
if exist "智能導入.bat" del /f /q "智能導入.bat" && echo 已刪除: 智能導入.bat
if exist "終極導入.bat" del /f /q "終極導入.bat" && echo 已刪除: 終極導入.bat
if exist "執行導入.bat" del /f /q "執行導入.bat" && echo 已刪除: 執行導入.bat
if exist "重新執行導入.bat" del /f /q "重新執行導入.bat" && echo 已刪除: 重新執行導入.bat
if exist "最終導入方案.bat" del /f /q "最終導入方案.bat" && echo 已刪除: 最終導入方案.bat
if exist "啟動批量導入.bat" del /f /q "啟動批量導入.bat" && echo 已刪除: 啟動批量導入.bat
if exist "設置並導入.bat" del /f /q "設置並導入.bat" && echo 已刪除: 設置並導入.bat
if exist "重建並導入.bat" del /f /q "重建並導入.bat" && echo 已刪除: 重建並導入.bat
if exist "final_import.bat" del /f /q "final_import.bat" && echo 已刪除: final_import.bat
if exist "run_import.bat" del /f /q "run_import.bat" && echo 已刪除: run_import.bat
if exist "完整導入流程.bat" del /f /q "完整導入流程.bat" && echo 已刪除: 完整導入流程.bat
if exist "完整導入流程.cmd" del /f /q "完整導入流程.cmd" && echo 已刪除: 完整導入流程.cmd
if exist "啟動導入界面.bat" del /f /q "啟動導入界面.bat" && echo 已刪除: 啟動導入界面.bat
if exist "診斷Firebase數據格式.bat" del /f /q "診斷Firebase數據格式.bat" && echo 已刪除: 診斷Firebase數據格式.bat
if exist "1_先清理JSON文件.bat" del /f /q "1_先清理JSON文件.bat" && echo 已刪除: 1_先清理JSON文件.bat
if exist "2_使用清理後的文件導入.bat" del /f /q "2_使用清理後的文件導入.bat" && echo 已刪除: 2_使用清理後的文件導入.bat

echo.
echo 刪除重複的生成/編譯腳本...
if exist "一鍵生成.cmd" del /f /q "一鍵生成.cmd" && echo 已刪除: 一鍵生成.cmd
if exist "重新生成.cmd" del /f /q "重新生成.cmd" && echo 已刪除: 重新生成.cmd
if exist "重新生成Kotlin.cmd" del /f /q "重新生成Kotlin.cmd" && echo 已刪除: 重新生成Kotlin.cmd
if exist "執行生成.cmd" del /f /q "執行生成.cmd" && echo 已刪除: 執行生成.cmd
if exist "執行修復.cmd" del /f /q "執行修復.cmd" && echo 已刪除: 執行修復.cmd
if exist "執行智能修復.cmd" del /f /q "執行智能修復.cmd" && echo 已刪除: 執行智能修復.cmd
if exist "編譯.cmd" del /f /q "編譯.cmd" && echo 已刪除: 編譯.cmd
if exist "generate_kotlin.cmd" del /f /q "generate_kotlin.cmd" && echo 已刪除: generate_kotlin.cmd
if exist "編譯並安裝.bat" del /f /q "編譯並安裝.bat" && echo 已刪除: 編譯並安裝.bat

echo.
echo 刪除重複的 JSON 修復腳本...
if exist "智能修復JSON.js" del /f /q "智能修復JSON.js" && echo 已刪除: 智能修復JSON.js
if exist "終極修復JSON.js" del /f /q "終極修復JSON.js" && echo 已刪除: 終極修復JSON.js
if exist "強力清理JSON.js" del /f /q "強力清理JSON.js" && echo 已刪除: 強力清理JSON.js
if exist "ultimate_json_fixer.js" del /f /q "ultimate_json_fixer.js" && echo 已刪除: ultimate_json_fixer.js
if exist "清理JSON文件.js" del /f /q "清理JSON文件.js" && echo 已刪除: 清理JSON文件.js
if exist "fix_metadata.js" del /f /q "fix_metadata.js" && echo 已刪除: fix_metadata.js
if exist "fix_final_bracket.js" del /f /q "fix_final_bracket.js" && echo 已刪除: fix_final_bracket.js
if exist "重建JSON.js" del /f /q "重建JSON.js" && echo 已刪除: 重建JSON.js
if exist "使用重建JSON導入.js" del /f /q "使用重建JSON導入.js" && echo 已刪除: 使用重建JSON導入.js
if exist "import_final.js" del /f /q "import_final.js" && echo 已刪除: import_final.js
if exist "直接導入到Firebase.js" del /f /q "直接導入到Firebase.js" && echo 已刪除: 直接導入到Firebase.js
if exist "一鍵生成所有大學.js" del /f /q "一鍵生成所有大學.js" && echo 已刪除: 一鍵生成所有大學.js
if exist "generate_all_universities.js" del /f /q "generate_all_universities.js" && echo 已刪除: generate_all_universities.js
if exist "generate_kotlin_importer.js" del /f /q "generate_kotlin_importer.js" && echo 已刪除: generate_kotlin_importer.js
if exist "check_count.js" del /f /q "check_count.js" && echo 已刪除: check_count.js
if exist "執行重建.ps1" del /f /q "執行重建.ps1" && echo 已刪除: 執行重建.ps1

echo.
echo 刪除過時的說明文檔...
if exist "FINAL_IMPORT_GUIDE.md" del /f /q "FINAL_IMPORT_GUIDE.md" && echo 已刪除: FINAL_IMPORT_GUIDE.md
if exist "IMPORT_INSTRUCTIONS.md" del /f /q "IMPORT_INSTRUCTIONS.md" && echo 已刪除: IMPORT_INSTRUCTIONS.md
if exist "使用說明_批量導入300所大學.md" del /f /q "使用說明_批量導入300所大學.md" && echo 已刪除: 使用說明_批量導入300所大學.md
if exist "使用說明_無需ADB.md" del /f /q "使用說明_無需ADB.md" && echo 已刪除: 使用說明_無需ADB.md
if exist "完成總結_300所大學導入.md" del /f /q "完成總結_300所大學導入.md" && echo 已刪除: 完成總結_300所大學導入.md
if exist "快速使用指南_JSON格式.md" del /f /q "快速使用指南_JSON格式.md" && echo 已刪除: 快速使用指南_JSON格式.md
if exist "快速參考_批量導入.md" del /f /q "快速參考_批量導入.md" && echo 已刪除: 快速參考_批量導入.md
if exist "快速導入指南.md" del /f /q "快速導入指南.md" && echo 已刪除: 快速導入指南.md
if exist "批量導入完成說明.md" del /f /q "批量導入完成說明.md" && echo 已刪除: 批量導入完成說明.md
if exist "導入指南_大學json.md" del /f /q "導入指南_大學json.md" && echo 已刪除: 導入指南_大學json.md
if exist "直接導入說明.md" del /f /q "直接導入說明.md" && echo 已刪除: 直接導入說明.md
if exist "驗證JSON數據格式.md" del /f /q "驗證JSON數據格式.md" && echo 已刪除: 驗證JSON數據格式.md
if exist "📖 電腦直接導入操作指南.md" del /f /q "📖 電腦直接導入操作指南.md" && echo 已刪除: 電腦直接導入操作指南.md
if exist "📘 JSON重建使用說明.txt" del /f /q "📘 JSON重建使用說明.txt" && echo 已刪除: JSON重建使用說明.txt
if exist "🔥 快速導入說明.txt" del /f /q "🔥 快速導入說明.txt" && echo 已刪除: 快速導入說明.txt
if exist "🚀 立即執行導入.txt" del /f /q "🚀 立即執行導入.txt" && echo 已刪除: 立即執行導入.txt
if exist "⚡ 快速開始.txt" del /f /q "⚡ 快速開始.txt" && echo 已刪除: 快速開始.txt
if exist "✅ 快速開始檢查清單.txt" del /f /q "✅ 快速開始檢查清單.txt" && echo 已刪除: 快速開始檢查清單.txt
if exist "🎯 解決方案總結.txt" del /f /q "🎯 解決方案總結.txt" && echo 已刪除: 解決方案總結.txt
if exist "修复总结报告.md" del /f /q "修复总结报告.md" && echo 已刪除: 修复总结报告.md
if exist "修復完成報告.txt" del /f /q "修復完成報告.txt" && echo 已刪除: 修復完成報告.txt
if exist "老師問題解決方案.md" del /f /q "老師問題解決方案.md" && echo 已刪除: 老師問題解決方案.md
if exist "老師演示文檔.md" del /f /q "老師演示文檔.md" && echo 已刪除: 老師演示文檔.md
if exist "Firebase數據格式診斷使用說明.md" del /f /q "Firebase數據格式診斷使用說明.md" && echo 已刪除: Firebase數據格式診斷使用說明.md
if exist "Firebase集合名稱修正說明.md" del /f /q "Firebase集合名稱修正說明.md" && echo 已刪除: Firebase集合名稱修正說明.md

echo.
echo 刪除其他過時文件...
if exist "示例_中國科學院大學.json" del /f /q "示例_中國科學院大學.json" && echo 已刪除: 示例_中國科學院大學.json
if exist "JSON數據驗證工具.py" del /f /q "JSON數據驗證工具.py" && echo 已刪除: JSON數據驗證工具.py
if exist "查看導入進度.bat" del /f /q "查看導入進度.bat" && echo 已刪除: 查看導入進度.bat

echo.
echo ========================================
echo 清理完成！
echo ========================================
echo.
echo 查看詳細清理報告: 清理總結.md
echo.
pause

