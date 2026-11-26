# Starts Eureka + all microservices, each in its own PowerShell window.
# Services whose port is already in use are skipped.
# Usage (from the EURIEKA folder):  powershell -ExecutionPolicy Bypass -File .\start-all.ps1

$root = $PSScriptRoot

function Test-Port($port) {
    [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

function Start-Microservice($title, $port, $dir, $command) {
    if (Test-Port $port) {
        Write-Host "[skip] $title already running on port $port" -ForegroundColor Yellow
        return
    }
    Write-Host "[start] $title on port $port" -ForegroundColor Green
    $script = "`$Host.UI.RawUI.WindowTitle = '$title ($port)'; Set-Location '$root\$dir'; `$env:PORT = '$port'; `$env:SERVER_PORT = '$port'; $command"
    Start-Process powershell -ArgumentList '-NoExit', '-Command', $script
}

# 1. Eureka server first, then wait until it answers
Start-Microservice 'Eureka Server' 8761 'eureka-server' '.\mvnw.cmd spring-boot:run'
Write-Host 'Waiting for Eureka on http://localhost:8761 ...'
for ($i = 0; $i -lt 90; $i++) {
    try { Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 http://localhost:8761 | Out-Null; break } catch { Start-Sleep 2 }
}
Write-Host 'Eureka is up.' -ForegroundColor Green

# 2. Spring Boot clients
Start-Microservice 'Candidat' 8081 'candidat' '.\mvnw.cmd spring-boot:run'
Start-Microservice 'Candidat' 8091 'candidat' '.\mvnw.cmd spring-boot:run'
Start-Microservice 'Job'      8082 'job'      '.\mvnw.cmd spring-boot:run'

# 3. Node.js clients (port read from PORT)
Start-Microservice 'Meeting' 8083 'meeting' 'npm start'
Start-Microservice 'Meeting' 8093 'meeting' 'npm start'

# 4. Python clients (port read from PORT)
Start-Microservice 'Notification' 8084 'notification' '.\.venv\Scripts\python main.py'
Start-Microservice 'Notification' 8094 'notification' '.\.venv\Scripts\python main.py'

Write-Host ''
Write-Host 'All services launched. Dashboard: http://localhost:8761 (instances appear within ~30 s)' -ForegroundColor Cyan
Start-Process 'http://localhost:8761'
