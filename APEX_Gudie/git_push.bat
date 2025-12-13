@echo off
chcp 65001 >nul
echo 正在添加所有變更...
git add .
echo.
echo 正在提交變更...
git commit -m "更新代碼"
echo.
echo 正在推送到遠端...
git push
echo.
echo 完成！
pause


