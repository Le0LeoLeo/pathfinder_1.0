@echo off
echo Stopping Gradle...
call gradlew.bat --stop

echo.
echo Cleaning build...
call gradlew.bat clean

echo.
echo Uninstalling old app...
adb uninstall com.youthcareerguide.app

echo.
echo Building...
call gradlew.bat :app:assembleDebug

echo.
echo Installing...
adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo Done!
pause

