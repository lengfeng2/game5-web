@echo off
echo ========================================
echo       海边钓鱼游戏 - 编译运行脚本
echo ========================================
echo.

REM 检查Java是否安装
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Java环境，请先安装JDK！
    echo 下载地址: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo [信息] Java环境检测通过
echo.

REM 创建输出目录
if exist "out" rd /s /q "out"
mkdir "out"

echo [信息] 正在编译Java源文件...
javac -encoding UTF-8 -d out src\com\fishing\*.java

if errorlevel 1 (
    echo.
    echo [错误] 编译失败！请检查代码错误。
    pause
    exit /b 1
)

echo [信息] 编译成功！
echo.
echo [信息] 正在启动游戏...
echo.

REM 运行游戏
cd out
java com.fishing.FishingGame
cd ..

echo.
echo ========================================
echo             游戏已结束
echo ========================================
pause
