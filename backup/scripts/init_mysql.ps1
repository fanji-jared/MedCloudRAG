$ErrorActionPreference = "Stop"

$MYSQL_USER = "root"
$MYSQL_PASSWORD = "infini_rag_flow"
$BACKUP_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path | Split-Path -Parent
$MYSQL_BACKUP_DIR = Join-Path $BACKUP_DIR "mysql"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MySQL Database Restore Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=mysql" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] MySQL container is not running!" -ForegroundColor Red
    Write-Host "[INFO] Please start Docker services first." -ForegroundColor Yellow
    exit 1
}
Write-Host "[INFO] MySQL container: $containerName" -ForegroundColor Green

Write-Host "[INFO] Waiting for MySQL to be ready..." -ForegroundColor Yellow
$maxRetries = 30
$ready = $false
for ($i = 0; $i -lt $maxRetries; $i++) {
    $result = docker exec $containerName mysql -u$MYSQL_USER -p$MYSQL_PASSWORD -e "SELECT 1" 2>$null
    if ($LASTEXITCODE -eq 0) {
        $ready = $true
        break
    }
    Write-Host "  Waiting... ($i)" -ForegroundColor Gray
    Start-Sleep -Seconds 2
}
if (-not $ready) {
    Write-Host "[ERROR] MySQL is not ready after $maxRetries retries!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] MySQL is ready" -ForegroundColor Green

$databases = @("rag_flow", "medcloud_file")

foreach ($db in $databases) {
    $sqlFile = Join-Path $MYSQL_BACKUP_DIR "${db}_full_latest.sql"
    if (-not (Test-Path $sqlFile)) {
        $timestampFiles = Get-ChildItem $MYSQL_BACKUP_DIR -Filter "${db}_full_*.sql" | Sort-Object Name -Descending
        if ($timestampFiles.Count -gt 0) {
            $sqlFile = $timestampFiles[0].FullName
        } else {
            Write-Host "[WARN] No backup file found for database: $db" -ForegroundColor Yellow
            continue
        }
    }

    Write-Host ""
    Write-Host "[INFO] Restoring database: $db from $sqlFile" -ForegroundColor Yellow

    $containerSqlPath = "/tmp/${db}_restore.sql"
    docker cp $sqlFile "${containerName}:${containerSqlPath}"

    $userArg = "-u$MYSQL_USER"
    $passArg = "-p$MYSQL_PASSWORD"
    docker exec $containerName mysql $userArg $passArg --default-character-set=utf8mb4 -e "DROP DATABASE IF EXISTS \`$db\`;"

    docker exec $containerName mysql $userArg $passArg --default-character-set=utf8mb4 < $sqlFile 2>$null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[INFO] Trying alternative restore method..." -ForegroundColor Yellow
        docker exec $containerName bash -c "mysql $userArg $passArg --default-character-set=utf8mb4 < $containerSqlPath"
    }

    $verifyResult = docker exec $containerName mysql $userArg $passArg --default-character-set=utf8mb4 -e "USE \`$db\`; SHOW TABLES;" 2>$null
    $tableCount = ($verifyResult | Measure-Object -Line).Lines - 1
    Write-Host "[OK] Database $db restored. Tables found: $tableCount" -ForegroundColor Green

    docker exec $containerName rm -f $containerSqlPath
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MySQL Restore Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
