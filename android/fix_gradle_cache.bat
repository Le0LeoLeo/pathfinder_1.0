@echo off
echo ========================================
echo Gradle Cache Fix Script
echo ========================================
echo.

echo Step 1: Stopping Gradle Daemons...
gradlew --stop 2>nul
echo Gradle daemons stopped.
echo.

echo Step 2: Cleaning project build directories...
if exist "build" (
    rmdir /s /q "build"
    echo Project build directory cleaned.
) else (
    echo No project build directory found.
)

if exist "app\build" (
    rmdir /s /q "app\build"
    echo App build directory cleaned.
) else (
    echo No app build directory found.
)
echo.

echo Step 3: Cleaning Gradle user cache...
set GRADLE_CACHE=%USERPROFILE%\.gradle\caches
if exist "%GRADLE_CACHE%" (
    echo Cleaning %GRADLE_CACHE%...
    rmdir /s /q "%GRADLE_CACHE%" 2>nul
    if exist "%GRADLE_CACHE%" (
        echo Warning: Some cache files may still be in use.
        echo Attempting to clean specific transform caches...
        if exist "%GRADLE_CACHE%\transforms-4" (
            rmdir /s /q "%GRADLE_CACHE%\transforms-4" 2>nul
        )
    )
    echo Gradle cache cleaned.
) else (
    echo No Gradle cache found.
)
echo.

echo Step 4: Cleaning Gradle wrapper cache...
set GRADLE_WRAPPER_CACHE=%USERPROFILE%\.gradle\wrapper
if exist "%GRADLE_WRAPPER_CACHE%" (
    rmdir /s /q "%GRADLE_WRAPPER_CACHE%" 2>nul
    echo Gradle wrapper cache cleaned.
) else (
    echo No Gradle wrapper cache found.
)
echo.

echo Step 5: Refreshing Gradle wrapper...
if exist "gradlew.bat" (
    gradlew wrapper --gradle-version=8.0 --no-daemon
    echo Gradle wrapper refreshed.
) else (
    echo Warning: gradlew.bat not found in current directory.
)
echo.

echo ========================================
echo Cache cleaning completed!
echo ========================================
echo.
echo Now attempting a clean build...
gradlew clean --no-daemon --stacktrace
echo.
echo You can now try building your project with:
echo gradlew assembleDebug --no-daemon
echo.
pause
