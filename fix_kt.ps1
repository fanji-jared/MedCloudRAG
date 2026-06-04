[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# Build path for 开题报告
$ktPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + ".md"

Write-Host "Reading kt file..."
$content = [System.IO.File]::ReadAllText($ktPath, [System.Text.Encoding]::UTF8)
$original = $content

$sb = New-Object System.Text.StringBuilder

# Fix 1: "解析和向量化处理" -> "文件关联解析和向量化处理，同时提供知识库的权限授权管理功能"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5411); [void]$sb.Append([char]0x91CF); [void]$sb.Append([char]0x5316); [void]$sb.Append([char]0x5904); [void]$sb.Append([char]0x7406)
$old_kb = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5411); [void]$sb.Append([char]0x91CF); [void]$sb.Append([char]0x5316); [void]$sb.Append([char]0x5904); [void]$sb.Append([char]0x7406); [void]$sb.Append([char]0xFF0C); [void]$sb.Append([char]0x540C); [void]$sb.Append([char]0x65F6); [void]$sb.Append([char]0x63D0); [void]$sb.Append([char]0x4F9B); [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7684); [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406); [void]$sb.Append([char]0x529F); [void]$sb.Append([char]0x80FD)
$new_kb = $sb.ToString()

Write-Host "Contains old_kb (parse+vector): $($content.Contains($old_kb))"
$content = $content.Replace($old_kb, $new_kb)

# Fix 2: "系统参数配置、运行状态监控和知识库维护" -> "系统参数配置、运行状态监控、操作日志查询和数据备份"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7CFB); [void]$sb.Append([char]0x7EDF); [void]$sb.Append([char]0x53C2); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x7F6E); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x8FD0); [void]$sb.Append([char]0x884C); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001); [void]$sb.Append([char]0x76D1); [void]$sb.Append([char]0x63A7); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
$old_sys = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7CFB); [void]$sb.Append([char]0x7EDF); [void]$sb.Append([char]0x53C2); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x7F6E); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x8FD0); [void]$sb.Append([char]0x884C); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001); [void]$sb.Append([char]0x76D1); [void]$sb.Append([char]0x63A7); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
$new_sys = $sb.ToString()

Write-Host "Contains old_sys (kb_maintain): $($content.Contains($old_sys))"
$content = $content.Replace($old_sys, $new_sys)

# Write back
if ($content -ne $original) {
    [System.IO.File]::WriteAllText($ktPath, $content, [System.Text.Encoding]::UTF8)
    Write-Host "KT: File updated successfully"
} else {
    Write-Host "KT: No changes made"
}

# Verify
$verify = [System.IO.File]::ReadAllText($ktPath, [System.Text.Encoding]::UTF8)
Write-Host "=== VERIFY KT ==="
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790)
Write-Host "file_assoc: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743)
Write-Host "perm_auth: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2)
Write-Host "oplog_query: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
Write-Host "data_backup: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
Write-Host "kb_maintain (should be False): $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5411); [void]$sb.Append([char]0x91CF); [void]$sb.Append([char]0x5316); [void]$sb.Append([char]0x5904); [void]$sb.Append([char]0x7406)
Write-Host "parse+vector (should be False): $($verify.Contains($sb.ToString()))"
