# MedCloudRAG Database Backup Script
# Usage: .\backup_database.ps1 -Action backup -Database medcloud_file

param(
    [string]$Action = "backup",
    [string]$Database = "medcloud_file"
)

$Date = Get-Date -Format "yyyyMMdd_HHmmss"
$BackupDir = "c:\Users\29675\Desktop\MedCloudRAG\database_backup"

$MySQLHost = "127.0.0.1"
$MySQLPort = "5455"
$MySQLUser = "root"
$MySQLPassword = "infini_rag_flow"

function Write-Log {
    param([string]$Message)
    $Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    Write-Host "[$Timestamp] $Message"
}

function Test-MySQLConnection {
    Write-Log "Testing MySQL connection..."
    try {
        $Result = mysql -h $MySQLHost -P $MySQLPort -u $MySQLUser -p$MySQLPassword -e "SELECT 1" 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Log "MySQL connection successful"
            return $true
        }
    } catch {
        Write-Log "MySQL connection failed: $_"
        return $false
    }
    return $false
}

function Backup-Database {
    param([string]$DbName)
    
    $BackupFile = Join-Path $BackupDir "${DbName}_$Date.sql"
    $BackupZip = "$BackupFile.zip"
    
    Write-Log "Starting backup database: $DbName"
    Write-Log "Backup file: $BackupFile"
    
    $mysqldumpArgs = @(
        "-h", $MySQLHost,
        "-P", $MySQLPort,
        "-u", $MySQLUser,
        "-p$MySQLPassword",
        "--databases", $DbName,
        "--routines",
        "--triggers",
        "--events",
        "--single-transaction",
        "--quick",
        "--lock-tables=false",
        "--result-file=$BackupFile"
    )
    
    try {
        & mysqldump @mysqldumpArgs 2>&1 | Out-Null
        
        if (Test-Path $BackupFile) {
            $FileSize = (Get-Item $BackupFile).Length / 1MB
            Write-Log "Backup successful! File size: $([math]::Round($FileSize, 2)) MB"
            
            Compress-Archive -Path $BackupFile -DestinationPath $BackupZip -Force
            Remove-Item $BackupFile -Force
            Write-Log "Compression complete: $BackupZip"
            
            return $true
        } else {
            Write-Log "Backup failed: File not created"
            return $false
        }
    } catch {
        Write-Log "Backup failed: $_"
        return $false
    }
}

function Backup-SchemaOnly {
    param([string]$DbName)
    
    $BackupFile = Join-Path $BackupDir "${DbName}_schema_$Date.sql"
    
    Write-Log "Exporting database schema: $DbName"
    
    $mysqldumpArgs = @(
        "-h", $MySQLHost,
        "-P", $MySQLPort,
        "-u", $MySQLUser,
        "-p$MySQLPassword",
        "--no-data",
        "--routines",
        "--triggers",
        "--events",
        "--result-file=$BackupFile",
        $DbName
    )
    
    try {
        & mysqldump @mysqldumpArgs 2>&1 | Out-Null
        
        if (Test-Path $BackupFile) {
            Write-Log "Schema export successful: $BackupFile"
            return $true
        }
    } catch {
        Write-Log "Schema export failed: $_"
        return $false
    }
}

function Backup-DataOnly {
    param([string]$DbName)
    
    $BackupFile = Join-Path $BackupDir "${DbName}_data_$Date.sql"
    
    Write-Log "Exporting database data: $DbName"
    
    $mysqldumpArgs = @(
        "-h", $MySQLHost,
        "-P", $MySQLPort,
        "-u", $MySQLUser,
        "-p$MySQLPassword",
        "--no-create-info",
        "--complete-insert",
        "--result-file=$BackupFile",
        $DbName
    )
    
    try {
        & mysqldump @mysqldumpArgs 2>&1 | Out-Null
        
        if (Test-Path $BackupFile) {
            $FileSize = (Get-Item $BackupFile).Length / 1MB
            Write-Log "Data export successful! File size: $([math]::Round($FileSize, 2)) MB"
            return $true
        }
    } catch {
        Write-Log "Data export failed: $_"
        return $false
    }
}

function Clean-OldBackups {
    param([int]$DaysToKeep = 30)
    
    Write-Log "Cleaning backups older than $DaysToKeep days..."
    
    $OldBackups = Get-ChildItem $BackupDir -Filter "*.zip" | Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-$DaysToKeep) }
    
    foreach ($Backup in $OldBackups) {
        Remove-Item $Backup.FullName -Force
        Write-Log "Deleted old backup: $($Backup.Name)"
    }
}

function Show-BackupList {
    Write-Log "Current backup files:"
    Get-ChildItem $BackupDir -Filter "*.zip" | Sort-Object LastWriteTime -Descending | ForEach-Object {
        $Size = [math]::Round($_.Length / 1MB, 2)
        Write-Host "  $($_.Name) - $Size MB - $($_.LastWriteTime)"
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MedCloudRAG Database Backup Tool" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if (-not (Test-Path $BackupDir)) {
    New-Item -ItemType Directory -Path $BackupDir | Out-Null
    Write-Log "Created backup directory: $BackupDir"
}

switch ($Action.ToLower()) {
    "backup" {
        if (Test-MySQLConnection) {
            Backup-Database -DbName $Database
            Clean-OldBackups -DaysToKeep 30
            Show-BackupList
        }
    }
    "schema" {
        if (Test-MySQLConnection) {
            Backup-SchemaOnly -DbName $Database
        }
    }
    "data" {
        if (Test-MySQLConnection) {
            Backup-DataOnly -DbName $Database
        }
    }
    "list" {
        Show-BackupList
    }
    "all" {
        if (Test-MySQLConnection) {
            Backup-Database -DbName "medcloud_file"
            Backup-SchemaOnly -DbName "medcloud_file"
            Backup-DataOnly -DbName "medcloud_file"
            Clean-OldBackups -DaysToKeep 30
            Show-BackupList
        }
    }
    default {
        Write-Host "Usage: .\backup_database.ps1 -Action <backup|schema|data|list|all> -Database <dbname>"
        Write-Host "  backup  - Full backup (default)"
        Write-Host "  schema  - Export schema only"
        Write-Host "  data    - Export data only"
        Write-Host "  list    - Show backup list"
        Write-Host "  all     - Execute all backup operations"
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Log "Operation completed"
