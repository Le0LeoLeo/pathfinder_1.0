@echo off
cd /d "%~dp0"
call gradlew.bat :app:assembleDebug 2>&1 | findstr /C:"BUILD" /C:"error"


