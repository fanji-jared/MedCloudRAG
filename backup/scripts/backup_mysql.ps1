$ErrorActionPreference = "Stop"

$MYSQL_HOST = "127.0.0.1"
$MYSQL_PORT = "5455"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "infini_rag_flow"
$BACKUP_DIR = "c:\Users\29675\Desktop\MedCloudRAG\backup\mysql"
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MySQL Database Backup Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=mysql" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] MySQL container is not running!" -ForegroundColor Red
    exit 1
}
Write-Host "[INFO] MySQL container: $containerName" -ForegroundColor Green

$databases = @("rag_flow", "medcloud_file")

foreach ($db in $databases) {
    $backupFile = "${db}_backup.sql"
    $outputFile = Join-Path $BACKUP_DIR "${db}_full_${TIMESTAMP}.sql"
    Write-Host ""
    Write-Host "[INFO] Backing up database: $db ..." -ForegroundColor Yellow

    $userArg = "-u$MYSQL_USER"
    $passArg = "-p$MYSQL_PASSWORD"
    docker exec $containerName mysqldump $userArg $passArg --default-character-set=utf8mb4 --single-transaction --routines --triggers --events --set-gtid-purged=OFF --databases $db --result-file=/tmp/$backupFile

    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Backup failed for database: $db" -ForegroundColor Red
        continue
    }

    docker cp "${containerName}:/tmp/$backupFile" $outputFile

    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Failed to copy backup from container!" -ForegroundColor Red
        continue
    }

    docker exec $containerName rm -f /tmp/$backupFile

    $fileSize = (Get-Item $outputFile).Length / 1MB
    $sizeStr = [math]::Round($fileSize, 2)
    Write-Host "[OK] Database $db backup complete: $outputFile ($sizeStr MB)" -ForegroundColor Green

    $latestFile = Join-Path $BACKUP_DIR "${db}_full_latest.sql"
    Copy-Item $outputFile $latestFile -Force
    Write-Host "[OK] Updated latest copy: $latestFile" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MySQL Backup Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
