# 清理腳本
Write-Host "========================================"
Write-Host "開始清理無用文件..."
Write-Host "========================================"
Write-Host ""

$baseDir = "D:\APP_CPA\主介面"
Set-Location $baseDir

# 重複的導入腳本
$importScripts = @(
    "一鍵導入.bat",
    "智能導入.bat",
    "終極導入.bat",
    "執行導入.bat",
    "重新執行導入.bat",
    "最終導入方案.bat",
    "啟動批量導入.bat",
    "設置並導入.bat",
    "重建並導入.bat",
    "final_import.bat",
    "run_import.bat",
    "完整導入流程.bat",
    "完整導入流程.cmd",
    "啟動導入界面.bat",
    "診斷Firebase數據格式.bat",
    "1_先清理JSON文件.bat",
    "2_使用清理後的文件導入.bat"
)

# 重複的生成/編譯腳本
$buildScripts = @(
    "一鍵生成.cmd",
    "重新生成.cmd",
    "重新生成Kotlin.cmd",
    "執行生成.cmd",
    "執行修復.cmd",
    "執行智能修復.cmd",
    "編譯.cmd",
    "generate_kotlin.cmd",
    "編譯並安裝.bat"
)

# 重複的 JSON 修復腳本
$jsonScripts = @(
    "智能修復JSON.js",
    "終極修復JSON.js",
    "強力清理JSON.js",
    "ultimate_json_fixer.js",
    "清理JSON文件.js",
    "fix_metadata.js",
    "fix_final_bracket.js",
    "重建JSON.js",
    "使用重建JSON導入.js",
    "import_final.js",
    "直接導入到Firebase.js",
    "一鍵生成所有大學.js",
    "generate_all_universities.js",
    "generate_kotlin_importer.js",
    "check_count.js",
    "執行重建.ps1"
)

# 過時的說明文檔
$oldDocs = @(
    "FINAL_IMPORT_GUIDE.md",
    "IMPORT_INSTRUCTIONS.md",
    "使用說明_批量導入300所大學.md",
    "使用說明_無需ADB.md",
    "完成總結_300所大學導入.md",
    "快速使用指南_JSON格式.md",
    "快速參考_批量導入.md",
    "快速導入指南.md",
    "批量導入完成說明.md",
    "導入指南_大學json.md",
    "直接導入說明.md",
    "驗證JSON數據格式.md",
    "📖 電腦直接導入操作指南.md",
    "📘 JSON重建使用說明.txt",
    "🔥 快速導入說明.txt",
    "🚀 立即執行導入.txt",
    "⚡ 快速開始.txt",
    "✅ 快速開始檢查清單.txt",
    "🎯 解決方案總結.txt",
    "修复总结报告.md",
    "修復完成報告.txt",
    "老師問題解決方案.md",
    "老師演示文檔.md",
    "Firebase數據格式診斷使用說明.md",
    "Firebase集合名稱修正說明.md"
)

# 其他過時文件
$otherFiles = @(
    "示例_中國科學院大學.json",
    "JSON數據驗證工具.py",
    "查看導入進度.bat"
)

$deletedCount = 0

Write-Host "刪除重複的導入腳本..."
foreach ($file in $importScripts) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "已刪除: $file" -ForegroundColor Green
        $deletedCount++
    }
}

Write-Host ""
Write-Host "刪除重複的生成/編譯腳本..."
foreach ($file in $buildScripts) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "已刪除: $file" -ForegroundColor Green
        $deletedCount++
    }
}

Write-Host ""
Write-Host "刪除重複的 JSON 修復腳本..."
foreach ($file in $jsonScripts) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "已刪除: $file" -ForegroundColor Green
        $deletedCount++
    }
}

Write-Host ""
Write-Host "刪除過時的說明文檔..."
foreach ($file in $oldDocs) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "已刪除: $file" -ForegroundColor Green
        $deletedCount++
    }
}

Write-Host ""
Write-Host "刪除其他過時文件..."
foreach ($file in $otherFiles) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "已刪除: $file" -ForegroundColor Green
        $deletedCount++
    }
}

Write-Host ""
Write-Host "========================================"
Write-Host "清理完成！" -ForegroundColor Cyan
Write-Host "========================================"
Write-Host ""
Write-Host "總共刪除了 $deletedCount 個文件" -ForegroundColor Yellow
Write-Host ""
Write-Host "查看詳細清理報告: 清理總結.md"
Write-Host ""

