# ===============================================
# 澳門升學AI諮詢系統 - 批量導入腳本
# ===============================================
# 功能: 將D:\android的AI系統完整導入到當前app
# 作者: AI Assistant
# 日期: 2025-10-29
# ===============================================

param(
    [switch]$DryRun = $false,  # 試運行模式（不實際復制）
    [switch]$SkipBackend = $false,  # 跳過Python後端
    [switch]$SkipAssets = $false,   # 跳過Assets文件
    [switch]$Verbose = $false       # 詳細輸出
)

# 配置路徑
$SourceRoot = "D:\android"
$TargetRoot = "D:\APP_CPA\主介面"
$SourcePackage = "com\macau\university\chatbot"
$TargetPackage = "com\youthcareerguide\app\ai\chatbot"

# 顏色輸出函數
function Write-ColorOutput($ForegroundColor) {
    $fc = $host.UI.RawUI.ForegroundColor
    $host.UI.RawUI.ForegroundColor = $ForegroundColor
    if ($args) {
        Write-Output $args
    }
    $host.UI.RawUI.ForegroundColor = $fc
}

function Write-Success { Write-ColorOutput Green $args }
function Write-Info { Write-ColorOutput Cyan $args }
function Write-Warning { Write-ColorOutput Yellow $args }
function Write-Error { Write-ColorOutput Red $args }

# 開始
Write-Success "`n========================================"
Write-Success "  澳門升學AI系統 - 批量導入腳本"
Write-Success "========================================"
Write-Info "源目錄: $SourceRoot"
Write-Info "目標目錄: $TargetRoot"
if ($DryRun) {
    Write-Warning "`n⚠️  試運行模式 - 不會實際復制文件`n"
}
Write-Success "========================================`n"

# 統計變量
$TotalFiles = 0
$CopiedFiles = 0
$SkippedFiles = 0
$ErrorFiles = 0

# ===============================================
# 第1步: 創建目錄結構
# ===============================================
Write-Info "[步驟 1/6] 創建目標目錄結構...`n"

$TargetDirs = @(
    "app\src\main\java\$TargetPackage\service",
    "app\src\main\java\$TargetPackage\data\model",
    "app\src\main\java\$TargetPackage\network",
    "app\src\main\java\$TargetPackage\utils",
    "app\src\main\java\$TargetPackage\ui\screens",
    "app\src\main\java\$TargetPackage\ui\components",
    "app\src\main\java\$TargetPackage\ui\theme",
    "app\src\main\java\$TargetPackage\viewmodel",
    "app\src\main\java\$TargetPackage\repository",
    "app\src\main\java\$TargetPackage\di",
    "app\src\main\assets",
    "backend"
)

foreach ($dir in $TargetDirs) {
    $fullPath = Join-Path $TargetRoot $dir
    if (-not (Test-Path $fullPath)) {
        if (-not $DryRun) {
            New-Item -ItemType Directory -Path $fullPath -Force | Out-Null
        }
        Write-Success "  ✓ 創建: $dir"
    } else {
        Write-Info "  → 已存在: $dir"
    }
}

Write-Success "`n✅ 目錄結構創建完成`n"

# ===============================================
# 第2步: 復制Kotlin服務層文件
# ===============================================
Write-Info "[步驟 2/6] 復制服務層文件...`n"

$ServiceFiles = @(
    "service\IntelligentQAService.kt",
    "service\PersonalityQuizService.kt",
    "service\MajorSelectionService.kt",
    "service\LocalQAManager.kt",
    "service\PriorityResponseService.kt",
    "service\QATemplateInitializer.kt"
)

foreach ($file in $ServiceFiles) {
    $TotalFiles++
    $sourcePath = Join-Path (Join-Path (Join-Path $SourceRoot "app\src\main\java") $SourcePackage) $file
    $targetPath = Join-Path (Join-Path (Join-Path $TargetRoot "app\src\main\java") $TargetPackage) $file
    
    if (Test-Path $sourcePath) {
        if (-not $DryRun) {
            try {
                # 讀取文件內容
                $content = Get-Content $sourcePath -Raw -Encoding UTF8
                
                # 替換包名
                $content = $content -replace "package com\.macau\.university\.chatbot", "package com.youthcareerguide.app.ai.chatbot"
                $content = $content -replace "import com\.macau\.university\.chatbot", "import com.youthcareerguide.app.ai.chatbot"
                
                # 寫入目標文件
                Set-Content $targetPath -Value $content -Encoding UTF8
                
                $CopiedFiles++
                Write-Success "  ✓ 復制: $file"
            } catch {
                $ErrorFiles++
                Write-Error "  ✗ 錯誤: $file - $_"
            }
        } else {
            Write-Info "  → 將復制: $file"
        }
    } else {
        $SkippedFiles++
        Write-Warning "  ⚠ 未找到: $file"
    }
}

Write-Success "`n✅ 服務層文件復制完成 ($CopiedFiles/$TotalFiles)`n"

# ===============================================
# 第3步: 復制數據層文件
# ===============================================
Write-Info "[步驟 3/6] 復制數據層文件...`n"

$DataFiles = @(
    "data\AppDatabase.kt",
    "data\ChatMessage.kt",
    "data\ChatMessageDao.kt",
    "data\LocalQADatabase.kt",
    "data\Major.kt",
    "data\MajorDao.kt",
    "data\UserProfile.kt",
    "data\UserProfileDao.kt",
    "data\MajorSelection.kt",
    "data\MajorSelectionDao.kt",
    "data\MacauEducationStats.kt",
    "data\MainlandEngineeringData.kt",
    "data\model\DeepSeekModels.kt",
    "data\model\ChatRecord.kt"
)

foreach ($file in $DataFiles) {
    $TotalFiles++
    $sourcePath = Join-Path (Join-Path (Join-Path $SourceRoot "app\src\main\java") $SourcePackage) $file
    $targetPath = Join-Path (Join-Path (Join-Path $TargetRoot "app\src\main\java") $TargetPackage) $file
    
    if (Test-Path $sourcePath) {
        if (-not $DryRun) {
            try {
                $content = Get-Content $sourcePath -Raw -Encoding UTF8
                $content = $content -replace "package com\.macau\.university\.chatbot", "package com.youthcareerguide.app.ai.chatbot"
                $content = $content -replace "import com\.macau\.university\.chatbot", "import com.youthcareerguide.app.ai.chatbot"
                Set-Content $targetPath -Value $content -Encoding UTF8
                $CopiedFiles++
                Write-Success "  ✓ 復制: $file"
            } catch {
                $ErrorFiles++
                Write-Error "  ✗ 錯誤: $file - $_"
            }
        } else {
            Write-Info "  → 將復制: $file"
        }
    } else {
        $SkippedFiles++
        Write-Warning "  ⚠ 未找到: $file"
    }
}

Write-Success "`n✅ 數據層文件復制完成`n"

# ===============================================
# 第4步: 復制網絡層和工具類
# ===============================================
Write-Info "[步驟 4/6] 復制網絡層和工具類...`n"

$NetworkAndUtilFiles = @(
    "network\DeepSeekApiService.kt",
    "utils\TextCleaner.kt",
    "utils\TextFormatter.kt",
    "utils\InitializationHelper.kt",
    "utils\MacauEducationQATemplatesSimplified.kt",
    "utils\QAImportHelper.kt"
)

foreach ($file in $NetworkAndUtilFiles) {
    $TotalFiles++
    $sourcePath = Join-Path (Join-Path (Join-Path $SourceRoot "app\src\main\java") $SourcePackage) $file
    $targetPath = Join-Path (Join-Path (Join-Path $TargetRoot "app\src\main\java") $TargetPackage) $file
    
    if (Test-Path $sourcePath) {
        if (-not $DryRun) {
            try {
                $content = Get-Content $sourcePath -Raw -Encoding UTF8
                $content = $content -replace "package com\.macau\.university\.chatbot", "package com.youthcareerguide.app.ai.chatbot"
                $content = $content -replace "import com\.macau\.university\.chatbot", "import com.youthcareerguide.app.ai.chatbot"
                Set-Content $targetPath -Value $content -Encoding UTF8
                $CopiedFiles++
                Write-Success "  ✓ 復制: $file"
            } catch {
                $ErrorFiles++
                Write-Error "  ✗ 錯誤: $file - $_"
            }
        } else {
            Write-Info "  → 將復制: $file"
        }
    } else {
        $SkippedFiles++
        Write-Warning "  ⚠ 未找到: $file"
    }
}

Write-Success "`n✅ 網絡層和工具類復制完成`n"

# ===============================================
# 第5步: 復制Python後端系統
# ===============================================
if (-not $SkipBackend) {
    Write-Info "[步驟 5/6] 復制Python後端系統...`n"
    
    $BackendFiles = @(
        "backend\holland_personality_quiz_system.py",
        "backend\macau_education_qa_system.py",
        "backend\personality_quiz_system.py",
        "backend\text_cleaner.py",
        "backend\config.json",
        "backend\requirements.txt",
        "backend\holland_riasec_majors_database.json"
    )
    
    foreach ($file in $BackendFiles) {
        $TotalFiles++
        $sourcePath = Join-Path $SourceRoot $file
        $targetPath = Join-Path $TargetRoot $file
        
        if (Test-Path $sourcePath) {
            if (-not $DryRun) {
                try {
                    Copy-Item $sourcePath $targetPath -Force
                    $CopiedFiles++
                    Write-Success "  ✓ 復制: $file"
                } catch {
                    $ErrorFiles++
                    Write-Error "  ✗ 錯誤: $file - $_"
                }
            } else {
                Write-Info "  → 將復制: $file"
            }
        } else {
            $SkippedFiles++
            Write-Warning "  ⚠ 未找到: $file"
        }
    }
    
    Write-Success "`n✅ Python後端系統復制完成`n"
} else {
    Write-Warning "[步驟 5/6] 跳過Python後端系統復制`n"
}

# ===============================================
# 第6步: 復制Assets數據文件
# ===============================================
if (-not $SkipAssets) {
    Write-Info "[步驟 6/6] 復制Assets數據文件...`n"
    
    # 查找並復制JSON數據文件
    $AssetsSourceDir = Join-Path $SourceRoot "backend"
    $AssetsTargetDir = Join-Path $TargetRoot "app\src\main\assets"
    
    $AssetFiles = @(
        "holland_riasec_majors_database.json",
        "holland_riasec_majors.json"
    )
    
    foreach ($file in $AssetFiles) {
        $TotalFiles++
        $sourcePath = Join-Path $AssetsSourceDir $file
        $targetPath = Join-Path $AssetsTargetDir $file
        
        if (Test-Path $sourcePath) {
            if (-not $DryRun) {
                try {
                    Copy-Item $sourcePath $targetPath -Force
                    $CopiedFiles++
                    Write-Success "  ✓ 復制: $file"
                } catch {
                    $ErrorFiles++
                    Write-Error "  ✗ 錯誤: $file - $_"
                }
            } else {
                Write-Info "  → 將復制: $file"
            }
        } else {
            $SkippedFiles++
            Write-Warning "  ⚠ 未找到: $file"
        }
    }
    
    Write-Success "`n✅ Assets數據文件復制完成`n"
} else {
    Write-Warning "[步驟 6/6] 跳過Assets文件復制`n"
}

# ===============================================
# 生成導入報告
# ===============================================
Write-Success "`n========================================"
Write-Success "           導入完成報告"
Write-Success "========================================`n"

Write-Info "總文件數: $TotalFiles"
Write-Success "成功復制: $CopiedFiles"
Write-Warning "跳過文件: $SkippedFiles"
if ($ErrorFiles -gt 0) {
    Write-Error "錯誤文件: $ErrorFiles"
}

if ($DryRun) {
    Write-Warning "`n⚠️  這是試運行，未實際復制文件"
    Write-Info "移除 -DryRun 參數以執行實際導入"
} else {
    Write-Success "`n✅ 所有文件已成功導入！"
}

Write-Success "`n========================================`n"

# ===============================================
# 下一步提示
# ===============================================
if (-not $DryRun -and $ErrorFiles -eq 0) {
    Write-Info "下一步操作:"
    Write-Info "1. 打開 Android Studio"
    Write-Info "2. 同步 Gradle (File → Sync Project with Gradle Files)"
    Write-Info "3. 更新 build.gradle 添加必要依賴"
    Write-Info "4. 配置 DeepSeek API Key"
    Write-Info "5. 運行測試驗證功能"
    Write-Info "`n詳細說明請查看: AI系統導入指南.md`n"
}

# ===============================================
# 創建集成示例文件
# ===============================================
if (-not $DryRun) {
    $IntegrationExample = @"
// ===== AI系統集成示例 =====
// 文件: YourActivity.kt

package com.youthcareerguide.app

import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import kotlinx.coroutines.launch

class YourActivity : AppCompatActivity() {
    
    private lateinit var intelligentQAService: IntelligentQAService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化數據庫
        val database = AppDatabase.getDatabase(this)
        
        // 初始化本地QA管理器
        val localQAManager = LocalQAManager(database.localQADao())
        
        // 初始化DeepSeek API服務
        val apiService = RetrofitClient.getDeepSeekApiService()
        
        // 初始化智能QA服務
        intelligentQAService = IntelligentQAService(
            apiService = apiService,
            localQAManager = localQAManager
        )
        
        // 使用示例
        lifecycleScope.launch {
            val response = intelligentQAService.generateIntelligentResponse(
                "我想了解澳門升學"
            )
            // 顯示回應
            textView.text = response
        }
    }
}
"@
    
    $ExamplePath = Join-Path $TargetRoot "AI系統集成示例.kt"
    Set-Content $ExamplePath -Value $IntegrationExample -Encoding UTF8
    Write-Success "✓ 已生成集成示例文件: AI系統集成示例.kt`n"
}

Write-Success "========================================`n"


