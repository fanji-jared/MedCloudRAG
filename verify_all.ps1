[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$sb = New-Object System.Text.StringBuilder

# === Verify 任务书 ===
$rwPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + ".md"
$rw = [System.IO.File]::ReadAllText($rwPath, [System.Text.Encoding]::UTF8)

Write-Host "=== TASK BOOK VERIFICATION ==="
Write-Host "Vue.js: $($rw.Contains('Vue.js'))"
Write-Host "Vue3: $($rw.Contains('Vue3'))"

# User mgmt: should have user list, add user, role assign, quota mgmt, check user status
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237); [void]$sb.Append([char]0x5217); [void]$sb.Append([char]0x8868); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x770B)
Write-Host "user_list_view: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x65B0); [void]$sb.Append([char]0x589E); [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237)
Write-Host "add_user: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x89D2); [void]$sb.Append([char]0x8272); [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x914D)
Write-Host "role_assign: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x989D); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
Write-Host "quota_mgmt: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x770B); [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001)
Write-Host "check_user_status: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x770B); [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7)
Write-Host "check_oplog (should be False): $($rw.Contains($sb.ToString()))"

# File mgmt: upload, download, preview, share, metadata, quota apply
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x9884); [void]$sb.Append([char]0x89C8)
Write-Host "preview: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x5143); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
Write-Host "metadata_mgmt: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x989D); [void]$sb.Append([char]0x7533); [void]$sb.Append([char]0x8BF7)
Write-Host "quota_apply: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x7C7B); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
Write-Host "classify_mgmt (should be False): $($rw.Contains($sb.ToString()))"

# KB mgmt: create, file_assoc_parse, perm_auth
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790)
Write-Host "file_assoc_parse: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743)
Write-Host "perm_auth: $($rw.Contains($sb.ToString()))"

# Q&A: semantic, qa, summary
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6458); [void]$sb.Append([char]0x8981); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210)
Write-Host "summary_gen: $($rw.Contains($sb.ToString()))"

# Security: JWT, encrypt, watermark, log audit (NO data backup)
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD); [void]$sb.Append([char]0x529F); [void]$sb.Append([char]0x80FD)
Write-Host "backup_func (should be False): $($rw.Contains($sb.ToString()))"

# System mgmt: oplog query, data backup, config, monitor
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2)
Write-Host "oplog_query: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
Write-Host "data_backup: $($rw.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
Write-Host "kb_maintain (should be False): $($rw.Contains($sb.ToString()))"

Write-Host ""
Write-Host "=== OPENING REPORT VERIFICATION ==="
$ktPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + ".md"
$kt = [System.IO.File]::ReadAllText($ktPath, [System.Text.Encoding]::UTF8)

# Same checks for KT
Write-Host "preview: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x9884); [void]$sb.Append([char]0x89C8)
Write-Host "preview: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x989D); [void]$sb.Append([char]0x7533); [void]$sb.Append([char]0x8BF7)
Write-Host "quota_apply: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790)
Write-Host "file_assoc_parse: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743)
Write-Host "perm_auth: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6458); [void]$sb.Append([char]0x8981); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210)
Write-Host "summary_gen: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2)
Write-Host "oplog_query: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
Write-Host "data_backup: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
Write-Host "kb_maintain (should be False): $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x770B); [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001)
Write-Host "check_user_status: $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x770B); [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7)
Write-Host "check_oplog (should be False): $($kt.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD); [void]$sb.Append([char]0x529F); [void]$sb.Append([char]0x80FD)
Write-Host "backup_func (should be False): $($kt.Contains($sb.ToString()))"
