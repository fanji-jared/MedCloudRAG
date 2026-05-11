$ErrorActionPreference = "Continue"

$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$BACKUP_DIR = Split-Path -Parent $SCRIPT_DIR
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host ""
Write-Host "============================================" -ForegroundColor Magenta
Write-Host "  MedCloudRAG - One-Click Backup Script" -ForegroundColor Magenta
Write-Host "  Time: $(Get-Date)" -ForegroundColor Magenta
Write-Host "============================================" -ForegroundColor Magenta
Write-Host ""

$overallSuccess = $true

Write-Host "[1/5] Backing up MySQL databases..." -ForegroundColor Cyan
try {
    powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\backup_mysql.ps1"
    if ($LASTEXITCODE -ne 0) { $overallSuccess = $false }
} catch {
    Write-Host "[ERROR] MySQL backup failed: $($_.Exception.Message)" -ForegroundColor Red
    $overallSuccess = $false
}

Write-Host ""
Write-Host "[2/5] Backing up MinIO data..." -ForegroundColor Cyan
try {
    powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\backup_minio.ps1"
    if ($LASTEXITCODE -ne 0) { $overallSuccess = $false }
} catch {
    Write-Host "[ERROR] MinIO backup failed: $($_.Exception.Message)" -ForegroundColor Red
    $overallSuccess = $false
}

Write-Host ""
Write-Host "[3/5] Backing up Elasticsearch data..." -ForegroundColor Cyan
try {
    powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\backup_elasticsearch.ps1"
    if ($LASTEXITCODE -ne 0) { $overallSuccess = $false }
} catch {
    Write-Host "[ERROR] Elasticsearch backup failed: $($_.Exception.Message)" -ForegroundColor Red
    $overallSuccess = $false
}

Write-Host ""
Write-Host "[4/5] Backing up Redis data..." -ForegroundColor Cyan
try {
    powershell -ExecutionPolicy Bypass -File "$SCRIPT_DIR\backup_redis.ps1"
} catch {
    Write-Host "[WARN] Redis backup failed (non-critical): $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "[5/5] Backing up configuration files..." -ForegroundColor Cyan
$CFG_DIR = Join-Path $BACKUP_DIR "configs"
$BASE_DIR = Split-Path -Parent $BACKUP_DIR

$configFiles = @(
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\service_conf.yaml"; Dst = "$CFG_DIR\service_conf.yaml" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\docker\.env"; Dst = "$CFG_DIR\.env" },
    @{ Src = "$BASE_DIR\qiwen-file-master\src\main\resources\config\application.properties"; Dst = "$CFG_DIR\application.properties" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\llm_factories.json"; Dst = "$CFG_DIR\llm_factories.json" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\private.pem"; Dst = "$CFG_DIR\private.pem" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\public.pem"; Dst = "$CFG_DIR\public.pem" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\mapping.json"; Dst = "$CFG_DIR\mapping.json" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\os_mapping.json"; Dst = "$CFG_DIR\os_mapping.json" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\conf\infinity_mapping.json"; Dst = "$CFG_DIR\infinity_mapping.json" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\docker\entrypoint.sh"; Dst = "$CFG_DIR\entrypoint.sh" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\docker\service_conf.yaml.template"; Dst = "$CFG_DIR\service_conf.yaml.template" },
    @{ Src = "$BASE_DIR\ragflow-0.23.1\docker\init.sql"; Dst = "$CFG_DIR\init.sql" },
    @{ Src = "$BASE_DIR\onlyoffice\docker-compose.yml"; Dst = "$CFG_DIR\onlyoffice-docker-compose.yml" }
)

foreach ($cfg in $configFiles) {
    if (Test-Path $cfg.Src) {
        Copy-Item $cfg.Src $cfg.Dst -Force
        Write-Host "  [OK] $($cfg.Src | Split-Path -Leaf)" -ForegroundColor Green
    } else {
        Write-Host "  [SKIP] $($cfg.Src | Split-Path -Leaf) not found" -ForegroundColor Yellow
    }
}

$nginxDir = "$CFG_DIR\nginx"
New-Item -ItemType Directory -Force -Path $nginxDir | Out-Null
Copy-Item "$BASE_DIR\ragflow-0.23.1\docker\nginx\*" $nginxDir -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "============================================" -ForegroundColor Magenta
Write-Host "  Backup Summary" -ForegroundColor Magenta
Write-Host "============================================" -ForegroundColor Magenta

$mysqlFiles = Get-ChildItem "$BACKUP_DIR\mysql" -Filter "*_latest.*" -ErrorAction SilentlyContinue
$minioFiles = Get-ChildItem "$BACKUP_DIR\minio" -Filter "*_latest.*" -ErrorAction SilentlyContinue
$esFiles = Get-ChildItem "$BACKUP_DIR\elasticsearch" -Filter "*_latest.*" -ErrorAction SilentlyContinue
$redisFiles = Get-ChildItem "$BACKUP_DIR\redis" -Filter "*_latest.*" -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "  MySQL:       $(if ($mysqlFiles.Count -gt 0) { 'OK' } else { 'MISSING' })" -ForegroundColor $(if ($mysqlFiles.Count -gt 0) { 'Green' } else { 'Red' })
Write-Host "  MinIO:       $(if ($minioFiles.Count -gt 0) { 'OK' } else { 'MISSING' })" -ForegroundColor $(if ($minioFiles.Count -gt 0) { 'Green' } else { 'Red' })
Write-Host "  Elastic:     $(if ($esFiles.Count -gt 0) { 'OK' } else { 'MISSING' })" -ForegroundColor $(if ($esFiles.Count -gt 0) { 'Green' } else { 'Red' })
Write-Host "  Redis:       $(if ($redisFiles.Count -gt 0) { 'OK' } else { 'OPTIONAL' })" -ForegroundColor $(if ($redisFiles.Count -gt 0) { 'Green' } else { 'Yellow' })
Write-Host "  Configs:     $(if (Test-Path "$CFG_DIR\service_conf.yaml") { 'OK' } else { 'MISSING' })" -ForegroundColor $(if (Test-Path "$CFG_DIR\service_conf.yaml") { 'Green' } else { 'Red' })

$totalSize = (Get-ChildItem $BACKUP_DIR -Recurse -File -ErrorAction SilentlyContinue | Measure-Object -Property Length -Sum).Sum / 1MB
Write-Host ""
Write-Host "  Total backup size: $([math]::Round($totalSize, 2)) MB" -ForegroundColor White
Write-Host ""

if ($overallSuccess) {
    Write-Host "  All critical backups completed successfully!" -ForegroundColor Green
} else {
    Write-Host "  Some backups had errors. Please check above." -ForegroundColor Red
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Magenta
