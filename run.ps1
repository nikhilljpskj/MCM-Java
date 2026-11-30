<#
.SYNOPSIS
    Mail Campaign Manager (MCM) - PowerShell CLI & Interactive Runner

.DESCRIPTION
    Provides automated commands to start, test, build, and deploy MCM.

.EXAMPLE
    .\run.ps1
    .\run.ps1 -Mode dev
    .\run.ps1 -Mode test
    .\run.ps1 -Mode docker
    .\run.ps1 -Mode build
#>

param (
    [ValidateSet("dev", "docker", "test", "build", "stop", "browser", "menu")]
    [string]$Mode = "menu"
)

$PSScriptRoot = Split-Path -Parent -Path $MyInvocation.MyCommand.Definition
Set-Location -Path $PSScriptRoot

function Show-Header {
    Clear-Host
    Write-Host "==============================================================================" -ForegroundColor Cyan
    Write-Host "      MAIL CAMPAIGN MANAGER (MCM) - ENTERPRISE RUNNER (PowerShell)" -ForegroundColor White
    Write-Host "      Java 17/21 | Spring Boot 3 | Oracle | Redis 7 | Apache POI" -ForegroundColor Yellow
    Write-Host "==============================================================================" -ForegroundColor Cyan
    Write-Host ""
}

function Run-Dev {
    Write-Host "`n[INFO] Checking Java Runtime..." -ForegroundColor Green
    java -version
    Write-Host "`n[INFO] Starting Mail Campaign Manager in Local Dev Mode (Port 8080)..." -ForegroundColor Green
    Write-Host "[INFO] Dashboard: http://localhost:8080/dashboard (admin / admin123)" -ForegroundColor Yellow
    & ".\mvnw.cmd" spring-boot:run
}

function Run-Docker {
    Write-Host "`n[INFO] Starting Docker Compose Stack (Redis 7 + Oracle 23c + MCM)..." -ForegroundColor Green
    docker-compose up -d
    docker-compose ps
    Write-Host "`n[INFO] Stack running at http://localhost:8080/dashboard" -ForegroundColor Yellow
}

function Run-Tests {
    Write-Host "`n[INFO] Executing automated test suite..." -ForegroundColor Green
    & ".\mvnw.cmd" test
}

function Run-Build {
    Write-Host "`n[INFO] Building production JAR..." -ForegroundColor Green
    & ".\mvnw.cmd" clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-Host "`n[SUCCESS] Standalone JAR created at: target\mail-campaign-manager-1.0.0-SNAPSHOT.jar" -ForegroundColor Green
    }
}

function Stop-Docker {
    Write-Host "`n[INFO] Stopping Docker Compose containers..." -ForegroundColor Yellow
    docker-compose down
}

function Open-Browser {
    Write-Host "`n[INFO] Opening Dashboard in default browser..." -ForegroundColor Green
    Start-Process "http://localhost:8080/dashboard"
}

# Process Command Flags or Show Interactive Menu
switch ($Mode) {
    "dev"     { Run-Dev; exit }
    "docker"  { Run-Docker; exit }
    "test"    { Run-Tests; exit }
    "build"   { Run-Build; exit }
    "stop"    { Stop-Docker; exit }
    "browser" { Open-Browser; exit }
}

# Interactive Menu Loop
do {
    Show-Header
    Write-Host "  [1] Start Application (Local Dev Mode - Embedded H2 & Local Queue)" -ForegroundColor White
    Write-Host "  [2] Start Full Production Stack via Docker (Redis + Oracle + MCM)" -ForegroundColor White
    Write-Host "  [3] Run Automated Test Suite (JUnit 5 + Mockito)" -ForegroundColor White
    Write-Host "  [4] Build Production Executable JAR (target/*.jar)" -ForegroundColor White
    Write-Host "  [5] Stop Docker Compose Containers" -ForegroundColor White
    Write-Host "  [6] Open Dashboard in Browser (http://localhost:8080/dashboard)" -ForegroundColor White
    Write-Host "  [7] Exit" -ForegroundColor White
    Write-Host ""
    Write-Host "==============================================================================" -ForegroundColor Cyan
    $choice = Read-Host "Select an option [1-7]"

    switch ($choice) {
        "1" { Run-Dev; Pause }
        "2" { Run-Docker; Pause }
        "3" { Run-Tests; Pause }
        "4" { Run-Build; Pause }
        "5" { Stop-Docker; Pause }
        "6" { Open-Browser }
        "7" { Write-Host "Exiting. Happy coding!"; exit }
        default { Write-Host "Invalid option. Please try again." -ForegroundColor Red; Start-Sleep -Seconds 1 }
    }
} while ($true)
