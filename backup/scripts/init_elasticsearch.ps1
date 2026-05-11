$ErrorActionPreference = "Continue"

$ES_HOST = "http://127.0.0.1:1200"
$ES_USER = "elastic"
$ES_PASS = "infini_rag_flow"
$BACKUP_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path | Split-Path -Parent
$ES_BACKUP_DIR = Join-Path $BACKUP_DIR "elasticsearch"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Elasticsearch Data Restore Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$containerName = (docker ps --filter "name=es01" --format "{{.Names}}").Trim()
if (-not $containerName) {
    Write-Host "[ERROR] Elasticsearch container is not running!" -ForegroundColor Red
    Write-Host "[INFO] Please start Docker services first." -ForegroundColor Yellow
    exit 1
}
Write-Host "[INFO] Elasticsearch container: $containerName" -ForegroundColor Green

Write-Host "[INFO] Waiting for Elasticsearch to be ready..." -ForegroundColor Yellow
$cred = "${ES_USER}:${ES_PASS}"
$base64cred = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($cred))
$headers = @{ "Authorization" = "Basic $base64cred" }

$maxRetries = 30
$ready = $false
for ($i = 0; $i -lt $maxRetries; $i++) {
    try {
        $r = Invoke-RestMethod -Uri "$ES_HOST/_cluster/health" -Headers $headers -TimeoutSec 5 -ErrorAction SilentlyContinue
        if ($r.status -eq "green" -or $r.status -eq "yellow") {
            $ready = $true
            break
        }
    } catch {}
    Write-Host "  Waiting... ($i)" -ForegroundColor Gray
    Start-Sleep -Seconds 5
}
if (-not $ready) {
    Write-Host "[ERROR] Elasticsearch is not ready after $maxRetries retries!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Elasticsearch is ready" -ForegroundColor Green

$snapshotZip = Join-Path $ES_BACKUP_DIR "es_snapshot_latest.zip"
if (Test-Path $snapshotZip) {
    Write-Host ""
    Write-Host "[INFO] Found snapshot backup, restoring via Snapshot API..." -ForegroundColor Yellow

    docker exec $containerName bash -c "mkdir -p /usr/share/elasticsearch/backup"

    $tempDir = Join-Path $ES_BACKUP_DIR "temp_restore"
    New-Item -ItemType Directory -Force -Path $tempDir | Out-Null
    Expand-Archive -Path $snapshotZip -DestinationPath $tempDir -Force

    docker cp "$tempDir\." "${containerName}:/usr/share/elasticsearch/backup/"
    Remove-Item -Recurse -Force $tempDir

    $repoJson = '{"type":"fs","settings":{"location":"/usr/share/elasticsearch/backup","compress":true}}'
    $repoFile = Join-Path $env:TEMP "es_repo.json"
    Set-Content -Path $repoFile -Value $repoJson -NoNewline

    try {
        Invoke-RestMethod -Uri "$ES_HOST/_snapshot/medcloud_backup" -Method Put -ContentType "application/json" -Headers $headers -Body (Get-Content $repoFile -Raw)
        Write-Host "[OK] Repository registered" -ForegroundColor Green
    } catch {
        Write-Host "[WARN] Could not register repository: $($_.Exception.Message)" -ForegroundColor Yellow
    }
    Remove-Item $repoFile -Force -ErrorAction SilentlyContinue

    Write-Host "[INFO] Listing available snapshots..." -ForegroundColor Yellow
    try {
        $snapshots = Invoke-RestMethod -Uri "$ES_HOST/_snapshot/medcloud_backup/_all" -Headers $headers
        foreach ($snap in $snapshots.snapshots) {
            Write-Host "  - Snapshot: $($snap.snapshot), Indices: $($snap.indices -join ', '), Start: $($snap.start_time)" -ForegroundColor White
        }

        if ($snapshots.snapshots.Count -gt 0) {
            $latestSnap = $snapshots.snapshots[-1].snapshot
            Write-Host ""
            Write-Host "[INFO] Restoring snapshot: $latestSnap ..." -ForegroundColor Yellow

            $restoreJson = '{"indices":"*","ignore_unavailable":true,"include_global_state":true}'
            $restoreFile = Join-Path $env:TEMP "es_restore.json"
            Set-Content -Path $restoreFile -Value $restoreJson -NoNewline

            try {
                Invoke-RestMethod -Uri "$ES_HOST/_snapshot/medcloud_backup/${latestSnap}/_restore?wait_for_completion=true" -Method Post -ContentType "application/json" -Headers $headers -Body (Get-Content $restoreFile -Raw)
                Write-Host "[OK] Snapshot restored successfully" -ForegroundColor Green
            } catch {
                Write-Host "[ERROR] Snapshot restore failed: $($_.Exception.Message)" -ForegroundColor Red
            }
            Remove-Item $restoreFile -Force -ErrorAction SilentlyContinue
        }
    } catch {
        Write-Host "[ERROR] Could not list snapshots: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host ""
    Write-Host "[INFO] No snapshot backup found. Looking for API export files..." -ForegroundColor Yellow

    $apiExportZip = Join-Path $ES_BACKUP_DIR "es_api_export_latest.zip"
    if (-not (Test-Path $apiExportZip)) {
        $timestampFiles = Get-ChildItem $ES_BACKUP_DIR -Filter "es_api_export_*.zip" | Sort-Object Name -Descending
        if ($timestampFiles.Count -gt 0) {
            $apiExportZip = $timestampFiles[0].FullName
        }
    }

    if (Test-Path $apiExportZip) {
        Write-Host "[INFO] Found API export: $apiExportZip" -ForegroundColor Yellow
        $tempDir = Join-Path $ES_BACKUP_DIR "temp_restore"
        New-Item -ItemType Directory -Force -Path $tempDir | Out-Null
        Expand-Archive -Path $apiExportZip -DestinationPath $tempDir -Force

        $mappingFiles = Get-ChildItem $tempDir -Filter "*_mapping_*.json"
        foreach ($mf in $mappingFiles) {
            $baseName = $mf.Name -replace '_mapping_.*\.json$', ''
            Write-Host "[INFO] Restoring index: $baseName" -ForegroundColor Yellow

            $mappingContent = Get-Content $mf.FullName -Raw

            $settingsFile = Get-ChildItem $tempDir -Filter "${baseName}_settings_*.json" | Select-Object -First 1
            if ($settingsFile) {
                $settingsContent = Get-Content $settingsFile.FullName -Raw
                try {
                    $settingsObj = $settingsContent | ConvertFrom-Json
                    $indexSettings = $settingsObj."$baseName".settings.index
                    $bodyObj = @{
                        settings = @{
                            number_of_shards = $indexSettings.number_of_shards
                            number_of_replicas = $indexSettings.number_of_replicas
                        }
                    }
                    $createBody = ($bodyObj | ConvertTo-Json -Depth 10) + "`n" + $mappingContent
                } catch {
                    $createBody = $mappingContent
                }
            } else {
                $createBody = $mappingContent
            }

            try {
                Invoke-RestMethod -Uri "$ES_HOST/${baseName}" -Method Put -ContentType "application/json" -Headers $headers -Body $createBody
                Write-Host "[OK] Index $baseName created with mapping" -ForegroundColor Green
            } catch {
                Write-Host "[WARN] Could not create index $baseName : $($_.Exception.Message)" -ForegroundColor Yellow
            }

            $dataFile = Get-ChildItem $tempDir -Filter "${baseName}_data_*.json" | Select-Object -First 1
            if ($dataFile) {
                Write-Host "[INFO] Importing data for index: $baseName" -ForegroundColor Yellow
                $dataContent = Get-Content $dataFile.FullName -Raw
                try {
                    $dataObj = $dataContent | ConvertFrom-Json
                    $bulkLines = @()
                    foreach ($hit in $dataObj.hits.hits) {
                        $action = @{ index = @{ _index = $baseName; _id = $hit._id } } | ConvertTo-Json -Compress
                        $source = $hit._source | ConvertTo-Json -Depth 100 -Compress
                        $bulkLines += $action
                        $bulkLines += $source
                    }
                    $bulkBody = $bulkLines -join "`n"
                    Invoke-RestMethod -Uri "$ES_HOST/${baseName}/_bulk" -Method Post -ContentType "application/x-ndjson" -Headers $headers -Body $bulkBody
                    Write-Host "[OK] Data imported for index: $baseName" -ForegroundColor Green
                } catch {
                    Write-Host "[WARN] Could not import data for $baseName : $($_.Exception.Message)" -ForegroundColor Yellow
                }
            }
        }

        Remove-Item -Recurse -Force $tempDir
    } else {
        Write-Host "[WARN] No Elasticsearch backup files found!" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "[INFO] Current indices after restore:" -ForegroundColor Yellow
try {
    $indices = Invoke-RestMethod -Uri "$ES_HOST/_cat/indices?format=json" -Headers $headers
    foreach ($idx in $indices) {
        Write-Host "  - $($idx.index): $($idx.'docs.count') docs" -ForegroundColor White
    }
} catch {}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Elasticsearch Restore Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
