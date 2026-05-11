$ErrorActionPreference = "Stop"

$MINIO_USER = "rag_flow"
$MINIO_PASSWORD = "infini_rag_flow"
$MINIO_BUCKET = "medcloud-files"
$BACKUP_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path | Split-Path -Parent
$MINIO_BACKUP_DIR = Join-Path $BACKUP_DIR "minio"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MinIO Data Restore Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=minio" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] MinIO container is not running!" -ForegroundColor Red
    Write-Host "[INFO] Please start Docker services first." -ForegroundColor Yellow
    exit 1
}
Write-Host "[INFO] MinIO container: $containerName" -ForegroundColor Green

Write-Host "[INFO] Waiting for MinIO to be ready..." -ForegroundColor Yellow
$maxRetries = 30
$ready = $false
for ($i = 0; $i -lt $maxRetries; $i++) {
    try {
        $r = Invoke-WebRequest -Uri "http://127.0.0.1:9000/minio/health/live" -UseBasicParsing -TimeoutSec 5 -ErrorAction SilentlyContinue
        if ($r.StatusCode -eq 200) {
            $ready = $true
            break
        }
    } catch {}
    Write-Host "  Waiting... ($i)" -ForegroundColor Gray
    Start-Sleep -Seconds 2
}
if (-not $ready) {
    Write-Host "[ERROR] MinIO is not ready after $maxRetries retries!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] MinIO is ready" -ForegroundColor Green

Write-Host "[INFO] Configuring mc alias..." -ForegroundColor Yellow
docker exec $containerName mc alias set local http://localhost:9000 $MINIO_USER $MINIO_PASSWORD

Write-Host "[INFO] Creating bucket: $MINIO_BUCKET ..." -ForegroundColor Yellow
docker exec $containerName mc mb "local/$MINIO_BUCKET" --ignore-existing

$archiveFile = Join-Path $MINIO_BACKUP_DIR "${MINIO_BUCKET}_latest.zip"
if (-not (Test-Path $archiveFile)) {
    $timestampFiles = Get-ChildItem $MINIO_BACKUP_DIR -Filter "${MINIO_BUCKET}_*.zip" | Sort-Object Name -Descending
    if ($timestampFiles.Count -gt 0) {
        $archiveFile = $timestampFiles[0].FullName
    } else {
        Write-Host "[ERROR] No MinIO backup file found!" -ForegroundColor Red
        exit 1
    }
}

Write-Host "[INFO] Extracting backup archive: $archiveFile" -ForegroundColor Yellow
$tempDir = Join-Path $MINIO_BACKUP_DIR "temp_restore"
New-Item -ItemType Directory -Force -Path $tempDir | Out-Null
Expand-Archive -Path $archiveFile -DestinationPath $tempDir -Force

Write-Host "[INFO] Copying data to container..." -ForegroundColor Yellow
docker cp "$tempDir\." "${containerName}:/tmp/minio_restore/"

Write-Host "[INFO] Uploading data to MinIO bucket..." -ForegroundColor Yellow
docker exec $containerName mc cp --recursive "/tmp/minio_restore/" "local/$MINIO_BUCKET/"

Write-Host "[INFO] Verifying bucket contents..." -ForegroundColor Yellow
docker exec $containerName mc ls "local/$MINIO_BUCKET/"

docker exec $containerName rm -rf /tmp/minio_restore
Remove-Item -Recurse -Force $tempDir

Write-Host ""
Write-Host "[OK] MinIO data restore complete!" -ForegroundColor Green
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MinIO Restore Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
