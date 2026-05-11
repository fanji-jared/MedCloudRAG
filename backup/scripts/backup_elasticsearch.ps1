$ErrorActionPreference = "Continue"

$ES_HOST = "http://127.0.0.1:1200"
$ES_USER = "elastic"
$ES_PASS = "infini_rag_flow"
$BACKUP_DIR = "c:\Users\29675\Desktop\MedCloudRAG\backup\elasticsearch"
$TIMESTAMP = Get-Date -Format "yyyyMMdd_HHmmss"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Elasticsearch Data Backup Script" -ForegroundColor Cyan
Write-Host "  Time: $(Get-Date)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$cred = "${ES_USER}:${ES_PASS}"
$base64cred = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($cred))
$headers = @{ "Authorization" = "Basic $base64cred" }

Write-Host ""
Write-Host "[INFO] Listing current indices..." -ForegroundColor Yellow
$indicesRaw = Invoke-RestMethod -Uri "$ES_HOST/_cat/indices?format=json" -Headers $headers
foreach ($idx in $indicesRaw) {
    Write-Host "  - $($idx.index): $($idx.'docs.count') docs, $($idx.'store.size') size" -ForegroundColor White
}

Write-Host ""
Write-Host "[INFO] Trying snapshot approach..." -ForegroundColor Yellow

$containerName = (docker ps --filter "name=es01" --format "{{.Names}}").Trim()
if ($containerName) {
    docker exec $containerName bash -c "mkdir -p /usr/share/elasticsearch/backup"

    $repoJson = '{"type":"fs","settings":{"location":"/usr/share/elasticsearch/backup","compress":true}}'
    $repoFile = Join-Path $env:TEMP "es_repo.json"
    Set-Content -Path $repoFile -Value $repoJson -NoNewline

    try {
        Invoke-RestMethod -Uri "$ES_HOST/_snapshot/medcloud_backup" -Method Put -ContentType "application/json" -Headers $headers -Body (Get-Content $repoFile -Raw)
        Write-Host "[OK] Repository created" -ForegroundColor Green

        $snapJson = '{"indices":"*","ignore_unavailable":true,"include_global_state":true}'
        $snapFile = Join-Path $env:TEMP "es_snap.json"
        Set-Content -Path $snapFile -Value $snapJson -NoNewline

        $snapshotName = "snapshot_${TIMESTAMP}"
        Write-Host "[INFO] Creating snapshot (this may take a while)..." -ForegroundColor Yellow
        $result = Invoke-RestMethod -Uri "$ES_HOST/_snapshot/medcloud_backup/${snapshotName}?wait_for_completion=true" -Method Put -ContentType "application/json" -Headers $headers -Body (Get-Content $snapFile -Raw)
        Remove-Item $snapFile -Force -ErrorAction SilentlyContinue

        Write-Host "[OK] Snapshot created" -ForegroundColor Green

        $snapshotHostDir = Join-Path $BACKUP_DIR "snapshot_${TIMESTAMP}"
        New-Item -ItemType Directory -Force -Path $snapshotHostDir | Out-Null
        docker cp "${containerName}:/usr/share/elasticsearch/backup/." $snapshotHostDir

        if ((Get-ChildItem $snapshotHostDir -Recurse -File | Measure-Object).Count -gt 0) {
            $archiveFile = Join-Path $BACKUP_DIR "es_snapshot_${TIMESTAMP}.zip"
            Compress-Archive -Path "$snapshotHostDir\*" -DestinationPath $archiveFile -Force
            $latestArchive = Join-Path $BACKUP_DIR "es_snapshot_latest.zip"
            Copy-Item $archiveFile $latestArchive -Force
            $fileSize = (Get-Item $archiveFile).Length / 1MB
            $sizeStr = [math]::Round($fileSize, 2)
            Write-Host "[OK] ES snapshot backup: $archiveFile ($sizeStr MB)" -ForegroundColor Green
            Remove-Item -Recurse -Force $snapshotHostDir
        }

        Remove-Item $repoFile -Force -ErrorAction SilentlyContinue
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "  Elasticsearch Backup Complete!" -ForegroundColor Cyan
        Write-Host "========================================" -ForegroundColor Cyan
        exit 0
    } catch {
        Write-Host "[WARN] Snapshot approach failed: $($_.Exception.Message)" -ForegroundColor Yellow
        Write-Host "[INFO] Falling back to API export method..." -ForegroundColor Yellow
        Remove-Item $repoFile -Force -ErrorAction SilentlyContinue
    }
}

Write-Host ""
Write-Host "[INFO] Exporting indices via REST API..." -ForegroundColor Yellow

foreach ($idx in $indicesRaw) {
    $indexName = $idx.index
    Write-Host "[INFO] Exporting index: $indexName" -ForegroundColor Yellow

    try {
        $mappingFile = Join-Path $BACKUP_DIR "${indexName}_mapping_${TIMESTAMP}.json"
        $mapping = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_mapping" -Headers $headers
        $mapping | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 $mappingFile

        $settingsFile = Join-Path $BACKUP_DIR "${indexName}_settings_${TIMESTAMP}.json"
        $settings = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_settings" -Headers $headers
        $settings | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 $settingsFile

        $dataFile = Join-Path $BACKUP_DIR "${indexName}_data_${TIMESTAMP}.json"
        $data = Invoke-RestMethod -Uri "$ES_HOST/${indexName}/_search?size=10000" -Headers $headers
        $data | ConvertTo-Json -Depth 100 | Out-File -Encoding utf8 $dataFile

        Write-Host "[OK] Exported index: $indexName" -ForegroundColor Green
    } catch {
        Write-Host "[ERROR] Failed to export index $indexName : $($_.Exception.Message)" -ForegroundColor Red
    }
}

$archiveFile = Join-Path $BACKUP_DIR "es_api_export_${TIMESTAMP}.zip"
$exportFiles = Get-ChildItem $BACKUP_DIR -Filter "*_${TIMESTAMP}.json"
if ($exportFiles.Count -gt 0) {
    Compress-Archive -Path $exportFiles.FullName -DestinationPath $archiveFile -Force
    $latestArchive = Join-Path $BACKUP_DIR "es_snapshot_latest.zip"
    Copy-Item $archiveFile $latestArchive -Force
    Write-Host "[OK] ES API export: $archiveFile" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Elasticsearch Backup Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
