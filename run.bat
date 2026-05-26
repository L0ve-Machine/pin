@echo off
echo ========================================
echo High-Speed BruteForce Tester Launcher
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo WARNING: Maven not found, trying to run JAR directly...
    goto :run_jar
)

REM Build the project if needed
if not exist "target\bruteforce-tester-1.0.0-jar-with-dependencies.jar" (
    echo Building project...
    call mvn clean package
    if %errorlevel% neq 0 (
        echo ERROR: Build failed
        pause
        exit /b 1
    )
)

:run_jar
REM Run the application
echo Starting application...
echo.

if exist "target\bruteforce-tester-1.0.0-jar-with-dependencies.jar" (
    java -Xmx2G -jar target\bruteforce-tester-1.0.0-jar-with-dependencies.jar %*
) else (
    echo ERROR: JAR file not found. Please build the project first.
    echo Run: mvn clean package
    pause
    exit /b 1
)

pause