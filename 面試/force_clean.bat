@echo off
echo 正在彻底清理所有Gradle缓存和构建文件...

REM 停止所有Gradle进程
taskkill /f /im java.exe 2>nul
gradlew --stop 2>nul

REM 清理用户级Gradle缓存
echo 清理用户级Gradle缓存...
rmdir /s /q "%USERPROFILE%\.gradle" 2>nul

REM 清理项目级缓存
echo 清理项目级缓存...
rmdir /s /q ".gradle" 2>nul
rmdir /s /q "app\build" 2>nul
rmdir /s /q "build" 2>nul

REM 清理临时文件
echo 清理临时文件...
del /q "%TEMP%\ijMapper*.gradle" 2>nul
del /q "%TEMP%\gradle*" 2>nul

REM 清理Android Studio缓存
echo 清理Android Studio缓存...
rmdir /s /q "%USERPROFILE%\.android" 2>nul

echo 清理完成！
echo.
echo 现在请检查您的Java版本：
java -version
echo.
echo 如果Java版本是21，请安装Java 11或17
echo 然后重新运行: gradlew build
