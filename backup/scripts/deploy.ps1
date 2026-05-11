$ErrorActionPreference = "Continue"

$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$BACKUP_DIR = Split-Path -Parent $SCRIPT_DIR
$BASE_DIR = Split-Path -Parent $BACKUP_DIR

Write-Host ""
Write-Host "============================================" -ForegroundColor Magenta
Write-Host "  MedCloudRAG - One-Click Deploy Script" -ForegroundColor Magenta
Write-Host "  Time: $(Get-Date)" -ForegroundColor Magenta
Write-Host "============================================" -ForegroundColor Magenta
Write-Host ""

function Wait-For-Service {
    param([string]$Name, [scriptblock]$Check, [int]$MaxRetries = 30)
    Write-Host "[INFO] Waiting for $Name to be ready..." -ForegroundColor Yellow
    for ($i = 0; $i -lt $MaxRetries; $i++) {
        try {
            $result = & $Check
            if ($result) {
                Write-Host "[OK] $Name is ready" -ForegroundColor Green
                return $true
            }
        } catch {}
        Write-Host "  Waiting... ($i)" -ForegroundColor Gray
        Start-Sleep -Seconds 5
    }
    Write-Host "[ERROR] $Name is not ready after $MaxRetries retries!" -ForegroundColor Red
    return $false
}

Write-Host "[Step 1] Checking prerequisites..." -ForegroundColor Cyan

$dockerOk = $false
try { $dockerVer = docker --version; $dockerOk = $true; Write-Host "  Docker: $dockerVer" -ForegroundColor Green } catch { Write-Host "  [ERROR] Docker not found!" -ForegroundColor Red }

$composeOk = $false
try { $composeVer = docker compose version; $composeOk = $true; Write-Host "  Compose: $composeVer" -ForegroundColor Green } catch { Write-Host "  [ERROR] Docker Compose not found!" -ForegroundColor Red }

if (-not $dockerOk -or -not $composeOk) {
    Write-Host "[ERROR] Prerequisites not met. Please install Docker and Docker Compose." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "[Step 2] Starting Docker base services..." -ForegroundColor Cyan

$dockerDir = "$BASE_DIR\ragflow-0.23.1\docker"
if (Test-Path $dockerDir) {
    Push-Location $dockerDir
    docker compose --profile elasticsearch --profile cpu up -d mysql minio redis es01
    Pop-Location
} else {
    Write-Host "[ERROR] Docker directory not found: $dockerDir" -ForegroundColor Red
    exit 1
}

Write-Host ""
$mysqlReady = Wait-For-Service "MySQL" {
    $c = (docker ps --filter "name=mysql" --format "{{.Names}}").Trim()
    if ($c) {
        $r = docker exec $c mysql -uroot -pinfini_rag_flow -e "SELECT 1" 2>$null
        return ($LASTEXITCODE -eq 0)
    }
    return $false
}

$minioReady = Wait-For-Service "MinIO" {
    try { $r = Invoke-WebRequest -Uri "http://127.0.0.1:9000/minio/health/live" -UseBasicParsing -TimeoutSec 5; return ($r.StatusCode -eq 200) } catch { return $false }
}

$redisReady = Wait-For-Service "Redis" {
    $c = (docker ps --filter "name=redis" --format "{{.Names}}").Trim()
    if ($c) {
        $r = docker exec $c valkey-cli -a infini_rag_flow ping 2>$null
        return ($r -match "PONG")
    }
    return $false
}

$esReady = Wait-For-Service "Elasticsearch" {
    try {
        $cred = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("elastic:infini_rag_flow"))
        $h = @{ "Authorization" = "Basic $cred" }
        $r = Invoke-RestMethod -Uri "http://127.0.0.1:1200/_cluster/health" -Headers $h -TimeoutSec 5
        return ($r.status -eq "green" -or $r.status -eq "yellow")
    } catch { return $false }
} -MaxRetries 60

if (-not $mysqlReady -or -not $minioReady -or -not $redisReady -or -not $esReady) {
    Write-Host "[ERROR] Not all base services are ready!" -ForegroundColor Red
    Write-Host "  MySQL: $mysqlReady, MinIO: $minioReady, Redis: $redisReady, ES: $esReady" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "[Step 3] Restoring MySQL databases..." -ForegroundColor Cyan
powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\init_mysql.ps1"

Write-Host ""
Write-Host "[Step 4] Restoring MinIO data..." -ForegroundColor Cyan
powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\init_minio.ps1"

Write-Host ""
Write-Host "[Step 5] Restoring Elasticsearch data..." -ForegroundColor Cyan
powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\init_elasticsearch.ps1"

Write-Host ""
Write-Host "[Step 6] Starting RAGFlow application..." -ForegroundColor Cyan
Push-Location $dockerDir
docker compose --profile elasticsearch --profile cpu up -d ragflow-cpu
Pop-Location

Write-Host ""
Write-Host "[Step 7] Starting OnlyOffice service..." -ForegroundColor Cyan
$onlyofficeDir = "$BASE_DIR\onlyoffice"
if (Test-Path $onlyofficeDir) {
    Push-Location $onlyofficeDir
    docker compose up -d
    Pop-Location
    Write-Host "[OK] OnlyOffice started" -ForegroundColor Green
} else {
    Write-Host "[WARN] OnlyOffice directory not found" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "[Step 8] Verifying all services..." -ForegroundColor Cyan
Start-Sleep -Seconds 10

$services = @(
    @{ Name = "MySQL"; Container = "mysql"; Port = 5455 },
    @{ Name = "MinIO"; Container = "minio"; Port = 9000 },
    @{ Name = "Redis"; Container = "redis"; Port = 6379 },
    @{ Name = "Elasticsearch"; Container = "es01"; Port = 1200 },
    @{ Name = "RAGFlow"; Container = "ragflow"; Port = 9380 }
)

foreach ($svc in $services) {
    $running = docker ps --filter "name=$($svc.Container)" --format "{{.Names}}" 2>$null
    if ($running) {
        Write-Host "  [OK] $($svc.Name): Running on port $($svc.Port)" -ForegroundColor Green
    } else {
        Write-Host "  [--] $($svc.Name): Not running" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Magenta
Write-Host "  Deployment Complete!" -ForegroundColor Magenta
Write-Host "============================================" -ForegroundColor Magenta
Write-Host ""
Write-Host "  Next steps:" -ForegroundColor White
Write-Host "  1. Build and start qiwen-file-master backend:" -ForegroundColor White
Write-Host "     cd $BASE_DIR\qiwen-file-master && mvn spring-boot:run" -ForegroundColor Gray
Write-Host "  2. Build and start qiwen-file-web-master frontend:" -ForegroundColor White
Write-Host "     cd $BASE_DIR\qiwen-file-web-master && npm run serve" -ForegroundColor Gray
Write-Host ""
Write-Host "  Access URLs:" -ForegroundColor White
Write-Host "  - RAGFlow Web:       http://localhost:80" -ForegroundColor Gray
Write-Host "  - RAGFlow API:       http://localhost:9380" -ForegroundColor Gray
Write-Host "  - MinIO Console:     http://localhost:9001" -ForegroundColor Gray
Write-Host "  - OnlyOffice:        http://localhost:8088" -ForegroundColor Gray
Write-Host "  - Elasticsearch:     http://localhost:1200" -ForegroundColor Gray
Write-Host ""
