@echo off
echo ========================================
echo   シンプル自動入力ツール
echo ========================================
echo.
echo どちらのバージョンを実行しますか？
echo.
echo 1. 通常版（インクリメンタル入力）
echo 2. 超高速版（クリップボード使用）
echo.
set /p choice="選択してください (1 or 2): "

if "%choice%"=="1" (
    echo.
    echo 通常版を起動します...
    echo.
    javac SimpleBruteForce.java
    java SimpleBruteForce
) else if "%choice%"=="2" (
    echo.
    echo 超高速版を起動します...
    echo.
    javac SuperFastBruteForce.java
    java SuperFastBruteForce
) else (
    echo 無効な選択です
    pause
    exit /b 1
)

pause