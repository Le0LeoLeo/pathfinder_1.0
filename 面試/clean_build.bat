@echo off
echo 正在清理Gradle缓存和构建文件...

REM 停止Gradle守护进程
gradlew --stop

REM 清理项目构建文件
gradlew clean

REM 清理Gradle缓存
rmdir /s /q %USERPROFILE%\.gradle\caches
rmdir /s /q %USERPROFILE%\.gradle\daemon

REM 清理项目缓存
rmdir /s /q .gradle
rmdir /s /q app\build
rmdir /s /q build

echo 清理完成！现在可以重新构建项目了。
echo 请运行: gradlew build
