$ErrorActionPreference = "Stop"

$MINIO_ENDPOINT = "http://127.0.0.1:9000"
$MINIO_USER = "rag_flow"
$MINIO_PASSWORD = "infini_rag_flow"
$MINIO_BUCKET = "medcloud-files"
$BACKUP_DIR = "c:\Users\29675\Desktop\MedCloudRAG\backup\minio"
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MinIO Data Backup Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=minio" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] MinIO container is not running!" -ForegroundColor Red
    exit 1
}
Write-Host "[INFO] MinIO container: $containerName" -ForegroundColor Green

Write-Host ""
Write-Host "[INFO] Configuring mc alias inside container..." -ForegroundColor Yellow
docker exec $containerName mc alias set local http://localhost:9000 $MINIO_USER $MINIO_PASSWORD
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Failed to configure mc alias!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] mc alias configured" -ForegroundColor Green

Write-Host ""
Write-Host "[INFO] Listing buckets..." -ForegroundColor Yellow
docker exec $containerName mc ls local/
Write-Host ""

Write-Host "[INFO] Listing objects in bucket: $MINIO_BUCKET ..." -ForegroundColor Yellow
docker exec $containerName mc ls "local/$MINIO_BUCKET" --recursive
Write-Host ""

$tempDir = Join-Path $BACKUP_DIR "temp_${TIMESTAMP}"
New-Item -ItemType Directory -Force -Path $tempDir | Out-Null

Write-Host "[INFO] Downloading bucket data to temp directory..." -ForegroundColor Yellow
docker exec $containerName mc cp --recursive "local/$MINIO_BUCKET" "/tmp/minio_backup/$MINIO_BUCKET"
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Failed to copy data inside container!" -ForegroundColor Red
    exit 1
}

Write-Host "[INFO] Copying data from container to host..." -ForegroundColor Yellow
docker cp "${containerName}:/tmp/minio_backup/." $tempDir
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Failed to copy data from container!" -ForegroundColor Red
    exit 1
}

docker exec $containerName rm -rf /tmp/minio_backup

$archiveFile = Join-Path $BACKUP_DIR "${MINIO_BUCKET}_${TIMESTAMP}.zip"
Write-Host "[INFO] Compressing backup data..." -ForegroundColor Yellow
Compress-Archive -Path "$tempDir\*" -DestinationPath $archiveFile -Force

$latestArchive = Join-Path $BACKUP_DIR "${MINIO_BUCKET}_latest.zip"
Copy-Item $archiveFile $latestArchive -Force

Remove-Item -Recurse -Force $tempDir

$fileSize = (Get-Item $archiveFile).Length / 1MB
$sizeStr = [math]::Round($fileSize, 2)
Write-Host ""
Write-Host "[OK] MinIO backup complete: $archiveFile ($sizeStr MB)" -ForegroundColor Green
Write-Host "[OK] Updated latest copy: $latestArchive" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MinIO Backup Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
