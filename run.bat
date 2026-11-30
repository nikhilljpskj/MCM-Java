@echo off
setlocal enabledelayedexpansion
title Mail Campaign Manager (MCM) - Runner

:: Change directory to script directory
cd /d "%~dp0"

:MENU
cls
echo ==============================================================================
echo       MAIL CAMPAIGN MANAGER (MCM) - ENTERPRISE RUNNER
echo       Java 17/21 ^| Spring Boot 3 ^| Oracle ^| Redis 7 ^| Apache POI
echo ==============================================================================
echo.
echo   [1] Start Application (Local Dev Mode - Embedded H2 ^& Local Queue)
echo   [2] Start Full Production Stack via Docker (Redis + Oracle + MCM)
echo   [3] Run Automated Test Suite (JUnit 5 + Mockito)
echo   [4] Build Production Executable JAR (target/*.jar)
echo   [5] Stop Docker Compose Containers
echo   [6] Open Dashboard in Default Browser (http://localhost:8080/dashboard)
echo   [7] Exit
echo.
echo ==============================================================================
set /p CHOICE="Select an option [1-7]: "

if "%CHOICE%"=="1" goto RUN_LOCAL
if "%CHOICE%"=="2" goto RUN_DOCKER
if "%CHOICE%"=="3" goto RUN_TESTS
if "%CHOICE%"=="4" goto BUILD_JAR
if "%CHOICE%"=="5" goto STOP_DOCKER
if "%CHOICE%"=="6" goto OPEN_BROWSER
if "%CHOICE%"=="7" goto EXIT

echo Invalid selection. Please choose a number from 1 to 7.
timeout /t 2 >nul
goto MENU

:RUN_LOCAL
echo.
echo [INFO] Checking Java version...
java -version
if %errorlevel% neq 0 (
    echo [ERROR] Java JDK is not installed or not found on PATH.
    echo Please install OpenJDK 17 or 21 and try again.
    pause
    goto MENU
)
echo.
echo [INFO] Starting Mail Campaign Manager on port 8080...
echo [INFO] Access the Dashboard at: http://localhost:8080/dashboard
echo [INFO] Default Login: admin / admin123
echo.
call mvnw.cmd spring-boot:run
pause
goto MENU

:RUN_DOCKER
echo.
echo [INFO] Starting Redis 7, Oracle Database 23c, and MCM app containers...
docker-compose up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start Docker Compose. Ensure Docker Desktop is running.
    pause
    goto MENU
)
echo.
echo [INFO] Containers started successfully!
docker-compose ps
echo.
echo [INFO] Open http://localhost:8080/dashboard in your browser.
pause
goto MENU

:RUN_TESTS
echo.
echo [INFO] Running all unit and integration tests...
call mvnw.cmd test
echo.
pause
goto MENU

:BUILD_JAR
echo.
echo [INFO] Packaging Spring Boot standalone executable JAR...
call mvnw.cmd clean package -DskipTests
if %errorlevel% equ 0 (
    echo.
    echo [SUCCESS] Standalone JAR created at:
    echo target\mail-campaign-manager-1.0.0-SNAPSHOT.jar
    echo.
    echo You can run it with: java -jar target\mail-campaign-manager-1.0.0-SNAPSHOT.jar
) else (
    echo [ERROR] Build failed. Review compiler output above.
)
echo.
pause
goto MENU

:STOP_DOCKER
echo.
echo [INFO] Stopping all Docker Compose services...
docker-compose down
echo.
pause
goto MENU

:OPEN_BROWSER
echo.
echo [INFO] Opening http://localhost:8080/dashboard in browser...
start http://localhost:8080/dashboard
goto MENU

:EXIT
echo.
echo Exiting Mail Campaign Manager Runner. Happy coding!
exit /b 0
