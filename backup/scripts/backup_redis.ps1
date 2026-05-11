$ErrorActionPreference = "Continue"

$REDIS_HOST = "127.0.0.1"
$REDIS_PORT = "6379"
$REDIS_PASSWORD = "infini_rag_flow"
$BACKUP_DIR = "c:\Users\29675\Desktop\MedCloudRAG\backup\redis"
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Redis Data Backup Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=redis" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] Redis container is not running!" -ForegroundColor Red
    exit 1
}
Write-Host "[INFO] Redis container: $containerName" -ForegroundColor Green

Write-Host ""
Write-Host "[INFO] Triggering BGSAVE..." -ForegroundColor Yellow
docker exec $containerName valkey-cli -a $REDIS_PASSWORD BGSAVE

Write-Host "[INFO] Waiting for BGSAVE to complete..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

Write-Host "[INFO] Copying dump.rdb from container..." -ForegroundColor Yellow
$outputFile = Join-Path $BACKUP_DIR "dump_${TIMESTAMP}.rdb"
docker cp "${containerName}:/data/dump.rdb" $outputFile

if (Test-Path $outputFile) {
    $fileSize = (Get-Item $outputFile).Length / 1KB
    $sizeStr = [math]::Round($fileSize, 2)
    Write-Host "[OK] Redis backup complete: $outputFile ($sizeStr KB)" -ForegroundColor Green

    $latestFile = Join-Path $BACKUP_DIR "dump_latest.rdb"
    Copy-Item $outputFile $latestFile -Force
    Write-Host "[OK] Updated latest copy: $latestFile" -ForegroundColor Green
} else {
    Write-Host "[WARN] dump.rdb not found in container, Redis data may be empty" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Redis Backup Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
