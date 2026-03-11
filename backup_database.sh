#!/bin/bash
# MedCloudRAG 数据库备份脚本 (Linux/Mac)
# 使用方法: chmod +x backup_database.sh && ./backup_database.sh

set -e

ACTION=${1:-"backup"}
DATABASE=${2:-"medcloud_file"}

DATE=$(date +%Y%m%d_%H%M%S)
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKUP_DIR="$SCRIPT_DIR/database_backup"

MYSQL_HOST="127.0.0.1"
MYSQL_PORT="5455"
MYSQL_USER="root"
MYSQL_PASSWORD="infini_rag_flow"

log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1"
}

test_mysql_connection() {
    log "测试MySQL连接..."
    if mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "SELECT 1" &>/dev/null; then
        log "MySQL连接成功"
        return 0
    else
        log "MySQL连接失败"
        return 1
    fi
}

backup_database() {
    local db_name=$1
    local backup_file="$BACKUP_DIR/${db_name}_${DATE}.sql"
    
    log "开始备份数据库: $db_name"
    log "备份文件: $backup_file"
    
    mysqldump -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD \
        --databases $db_name \
        --routines --triggers --events \
        --single-transaction --quick --lock-tables=false \
        > "$backup_file"
    
    if [ -f "$backup_file" ]; then
        local size=$(du -h "$backup_file" | cut -f1)
        log "备份成功! 文件大小: $size"
        
        gzip "$backup_file"
        log "压缩完成: ${backup_file}.gz"
        return 0
    else
        log "备份失败: 文件未创建"
        return 1
    fi
}

backup_schema_only() {
    local db_name=$1
    local backup_file="$BACKUP_DIR/${db_name}_schema_${DATE}.sql"
    
    log "开始导出数据库结构: $db_name"
    
    mysqldump -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD \
        --no-data --routines --triggers --events \
        "$db_name" > "$backup_file"
    
    if [ -f "$backup_file" ]; then
        log "结构导出成功: $backup_file"
        return 0
    else
        log "结构导出失败"
        return 1
    fi
}

backup_data_only() {
    local db_name=$1
    local backup_file="$BACKUP_DIR/${db_name}_data_${DATE}.sql"
    
    log "开始导出数据库数据: $db_name"
    
    mysqldump -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD \
        --no-create-info --complete-insert \
        "$db_name" > "$backup_file"
    
    if [ -f "$backup_file" ]; then
        local size=$(du -h "$backup_file" | cut -f1)
        log "数据导出成功! 文件大小: $size"
        return 0
    else
        log "数据导出失败"
        return 1
    fi
}

clean_old_backups() {
    local days=${1:-30}
    log "清理 $days 天前的备份文件..."
    find "$BACKUP_DIR" -name "*.gz" -mtime +$days -delete
    find "$BACKUP_DIR" -name "*.sql" -mtime +$days -delete
}

show_backup_list() {
    log "当前备份文件列表:"
    ls -lh "$BACKUP_DIR"/*.gz 2>/dev/null || echo "  无备份文件"
}

mkdir -p "$BACKUP_DIR"

echo "========================================"
echo "  MedCloudRAG 数据库备份工具"
echo "========================================"

case "$ACTION" in
    backup)
        if test_mysql_connection; then
            backup_database "$DATABASE"
            clean_old_backups 30
            show_backup_list
        fi
        ;;
    schema)
        if test_mysql_connection; then
            backup_schema_only "$DATABASE"
        fi
        ;;
    data)
        if test_mysql_connection; then
            backup_data_only "$DATABASE"
        fi
        ;;
    list)
        show_backup_list
        ;;
    all)
        if test_mysql_connection; then
            backup_database "medcloud_file"
            backup_schema_only "medcloud_file"
            backup_data_only "medcloud_file"
            clean_old_backups 30
            show_backup_list
        fi
        ;;
    *)
        echo "用法: $0 <backup|schema|data|list|all> [数据库名]"
        echo "  backup  - 完整备份（默认）"
        echo "  schema  - 仅导出结构"
        echo "  data    - 仅导出数据"
        echo "  list    - 显示备份列表"
        echo "  all     - 执行所有备份操作"
        ;;
esac

echo "========================================"
log "操作完成"
