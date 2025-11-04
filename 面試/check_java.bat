@echo off
echo 检查Java版本...
echo.

java -version
echo.

echo 检查JAVA_HOME环境变量...
if defined JAVA_HOME (
    echo JAVA_HOME = %JAVA_HOME%
    echo.
    "%JAVA_HOME%\bin\java" -version
) else (
    echo JAVA_HOME 未设置
)

echo.
echo 检查系统中安装的Java版本...
echo.

REM 检查常见的Java安装路径
set "java_paths=C:\Program Files\Java C:\Program Files (x86)\Java C:\Program Files\Eclipse Adoptium C:\Program Files\Eclipse Foundation"

for %%p in (%java_paths%) do (
    if exist "%%p" (
        echo 检查 %%p:
        dir "%%p" /b 2>nul | findstr /i "jdk\|jre" 2>nul
        echo.
    )
)

echo.
echo 推荐解决方案:
echo 1. 安装Java 11或Java 17
echo 2. 设置JAVA_HOME环境变量指向Java 11或17
echo 3. 重新运行构建
