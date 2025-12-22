@echo off
call gradlew.bat --stop
call gradlew.bat clean
adb uninstall com.youthcareerguide.app
call gradlew.bat :app:assembleDebug --no-build-cache
adb install -r app\build\outputs\apk\debug\app-debug.apk
echo Done!
pause

