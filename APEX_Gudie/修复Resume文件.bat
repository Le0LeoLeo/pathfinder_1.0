@echo off
chcp 65001 > nul
echo 正在修复 Resume 相关文件...

echo 删除 ResumeRepository.kt 中的多余闭括号...
powershell -Command "$content = Get-Content 'feature\resume\src\main\java\com\youthcareerguide\feature\resume\data\repository\ResumeRepository.kt' -Raw; $content = $content.TrimEnd(); $content = $content -replace '}\s*\r?\n\s*\r?\n\s*}$', '}'; [System.IO.File]::WriteAllText('feature\resume\src\main\java\com\youthcareerguide\feature\resume\data\repository\ResumeRepository.kt', $content, [System.Text.UTF8Encoding]::new($false))"

echo 清理 ResumeViewModel.kt 中的重复代码...
powershell -Command "$lines = Get-Content 'feature\resume\src\main\java\com\youthcareerguide\feature\resume\ui\viewmodel\ResumeViewModel.kt'; $newContent = $lines[0..74] -join \"`n\"; [System.IO.File]::WriteAllText('feature\resume\src\main\java\com\youthcareerguide\feature\resume\ui\viewmodel\ResumeViewModel.kt', $newContent + \"`n\", [System.Text.UTF8Encoding]::new($false))"

echo.
echo 修复完成！
pause


