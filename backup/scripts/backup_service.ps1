# MedCloudRAG Backup Service Script
# Called by Java backend for full system backup
# Usage: powershell -ExecutionPolicy Bypass -File backup_service.ps1 -BackupDir <dir> -BackupId <id>
param(
    [Parameter(Mandatory=$true)]
    [string]$BackupDir,
    [Parameter(Mandatory=$true)]
    [string]$BackupId
)

$ErrorActionPreference = "Continue"

# ===== Configuration (matches application.properties) =====
$MYSQL_HOST = "127.0.0.1"
$MYSQL_PORT = "5455"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "infini_rag_flow"
$MYSQL_DATABASES = @("rag_flow", "medcloud_file")

$MINIO_ENDPOINT = "http://127.0.0.1:9000"
$MINIO_USER = "rag_flow"
$MINIO_PASSWORD = "infini_rag_flow"
$MINIO_BUCKET = "medcloud-files"

$ES_HOST = "http://127.0.0.1:1200"
$ES_USER = "elastic"
$ES_PASS = "infini_rag_flow"

$REDIS_HOST = "127.0.0.1"
$REDIS_PORT = "6379"
$REDIS_PASSWORD = "infini_rag_flow"

# ===== Status file for Java backend to read =====
$StatusFile = Join-Path $BackupDir "$BackupId.status"

function Write-Status {
    param([string]$Status, [string]$Message = "", [string]$Progress = "")
    $statusObj = @{
        backupId = $BackupId
        status = $Status
        message = $Message
        progress = $Progress
        timestamp = (Get-Date -Format "yyyy-MM-dd HH:mm:ss")
    } | ConvertTo-Json -Compress
    Set-Content -Path $StatusFile -Value $statusObj -Encoding UTF8
}

# ===== Initialize =====
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"
$TempDir = Join-Path $BackupDir "temp_$BackupId"
$ZipFile = Join-Path $BackupDir "medcloud_backup_${TIMESTAMP}.zip"

try {
    Write-Status -Status "running" -Message "Initializing backup..." -Progress "0%"
    New-Item -ItemType Directory -Force -Path $TempDir | Out-Null

    # ===== [1/4] MySQL Backup =====
    Write-Status -Status "running" -Message "Backing up MySQL databases..." -Progress "10%"
    $mysqlDir = Join-Path $TempDir "mysql"
    New-Item -ItemType Directory -Force -Path $mysqlDir | Out-Null

    $mysqlContainer = (docker ps --filter "name=mysql" --format "{{.Names}}").Trim()
    if ($mysqlContainer) {
        foreach ($db in $MYSQL_DATABASES) {
            $backupFile = "${db}_full_${TIMESTAMP}.sql"
            Write-Host "[INFO] Backing up MySQL database: $db"
            docker exec $mysqlContainer mysqldump -u$MYSQL_USER -p$MYSQL_PASSWORD --default-character-set=utf8mb4 --single-transaction --routines --triggers --events --set-gtid-purged=OFF --databases $db --result-file=/tmp/$backupFile 2>$null
            if ($LASTEXITCODE -eq 0) {
                docker cp "${mysqlContainer}:/tmp/$backupFile" (Join-Path $mysqlDir "$backupFile")
                docker exec $mysqlContainer rm -f /tmp/$backupFile
                Write-Host "[OK] MySQL backup: $db"
            } else {
                Write-Host "[WARN] MySQL backup failed for: $db"
            }
        }
    } else {
        Write-Host "[WARN] MySQL container not found, skipping"
    }

    # ===== [2/4] MinIO Backup =====
    Write-Status -Status "running" -Message "Backing up MinIO data..." -Progress "35%"
    $minioDir = Join-Path $TempDir "minio"
    New-Item -ItemType Directory -Force -Path $minioDir | Out-Null

    $minioContainer = (docker ps --filter "name=minio" --format "{{.Names}}").Trim()
    if ($minioContainer) {
        Write-Host "[INFO] Backing up MinIO bucket: $MINIO_BUCKET"
        docker exec $minioContainer mc alias set local http://localhost:9000 $MINIO_USER $MINIO_PASSWORD 2>$null
        docker exec $minioContainer mc cp --recursive "local/$MINIO_BUCKET" "/tmp/minio_backup/$MINIO_BUCKET" 2>$null
        if ($LASTEXITCODE -eq 0) {
            docker cp "${minioContainer}:/tmp/minio_backup/." $minioDir
            docker exec $minioContainer rm -rf /tmp/minio_backup
            Write-Host "[OK] MinIO backup complete"
        } else {
            Write-Host "[WARN] MinIO backup failed"
        }
    } else {
        Write-Host "[WARN] MinIO container not found, skipping"
    }

    # ===== [3/4] Elasticsearch Backup =====
    Write-Status -Status "running" -Message "Backing up Elasticsearch data..." -Progress "60%"
    $esDir = Join-Path $TempDir "elasticsearch"
    New-Item -ItemType Directory -Force -Path $esDir | Out-Null

    try {
        $cred = "${ES_USER}:${ES_PASS}"
        $base64cred = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($cred))
        $headers = @{ "Authorization" = "Basic $base64cred" }

        $indicesRaw = Invoke-RestMethod -Uri "$ES_HOST/_cat/indices?format=json" -Headers $headers -ErrorAction Stop
        foreach ($idx in $indicesRaw) {
            $indexName = $idx.index
            try {
                $mapping = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_mapping" -Headers $headers
                $mapping | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 (Join-Path $esDir "${indexName}_mapping.json")

                $settings = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_settings" -Headers $headers
                $settings | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 (Join-Path $esDir "${indexName}_settings.json")

                $data = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_search?size=10000" -Headers $headers
                $data | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 (Join-Path $esDir "${indexName}_data.json")

                Write-Host "[OK] ES index exported: $indexName"
            } catch {
                Write-Host "[WARN] Failed to export ES index: $indexName"
            }
        }
    } catch {
        Write-Host "[WARN] Elasticsearch backup failed: $($_.Exception.Message)"
    }

    # ===== [4/4] Redis Backup =====
    Write-Status -Status "running" -Message "Backing up Redis data..." -Progress "80%"
    $redisDir = Join-Path $TempDir "redis"
    New-Item -ItemType Directory -Force -Path $redisDir | Out-Null

    $redisContainer = (docker ps --filter "name=redis" --format "{{.Names}}").Trim()
    if ($redisContainer) {
        Write-Host "[INFO] Backing up Redis"
        docker exec $redisContainer valkey-cli -a $REDIS_PASSWORD BGSAVE 2>$null
        Start-Sleep -Seconds 5
        $dumpFile = Join-Path $redisDir "dump.rdb"
        docker cp "${redisContainer}:/data/dump.rdb" $dumpFile 2>$null
        if (Test-Path $dumpFile) {
            Write-Host "[OK] Redis backup complete"
        } else {
            Write-Host "[WARN] Redis dump.rdb not found"
        }
    } else {
        Write-Host "[WARN] Redis container not found, skipping"
    }

    # ===== Package to ZIP =====
    Write-Status -Status "running" -Message "Compressing backup files..." -Progress "90%"
    Write-Host "[INFO] Compressing backup to ZIP..."

    # Create a metadata file
    $metadata = @{
        backupId = $BackupId
        timestamp = $TIMESTAMP
        createTime = (Get-Date -Format "yyyy-MM-dd HH:mm:ss")
        components = @("mysql", "minio", "elasticsearch", "redis")
    } | ConvertTo-Json
    Set-Content -Path (Join-Path $TempDir "backup_metadata.json") -Value $metadata -Encoding UTF8

    Compress-Archive -Path "$TempDir\*" -DestinationPath $ZipFile -Force

    # Cleanup temp directory
    Remove-Item -Recurse -Force $TempDir

    $fileSize = (Get-Item $ZipFile).Length
    Write-Status -Status "completed" -Message "Backup completed successfully" -Progress "100%"

    Write-Host "[OK] Backup complete: $ZipFile ($([math]::Round($fileSize / 1MB, 2)) MB)"
    exit 0

} catch {
    Write-Status -Status "failed" -Message "Backup failed: $($_.Exception.Message)" -Progress "0%"
    Write-Host "[ERROR] Backup failed: $($_.Exception.Message)"
    if (Test-Path $TempDir) {
        Remove-Item -Recurse -Force $TempDir -ErrorAction SilentlyContinue
    }
    exit 1
}
