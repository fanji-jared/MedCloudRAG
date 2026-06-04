[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# Build path using char concatenation (this method works)
$rwPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + ".md"

Write-Host "Path built, reading file..."
$content = [System.IO.File]::ReadAllText($rwPath, [System.Text.Encoding]::UTF8)
$original = $content

# Build Chinese strings using StringBuilder
$sb = New-Object System.Text.StringBuilder

# Mod 6: Vue3 -> Vue.js
$content = $content.Replace("Vue3", "Vue.js")

# Mod 7: "上传、下载、分享和分类管理" -> "上传、下载、预览、分享和元数据管理"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x4E0A); [void]$sb.Append([char]0x4F20); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x4E0B); [void]$sb.Append([char]0x8F7D); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x4EAB); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x7C7B); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
$old_file = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x4E0A); [void]$sb.Append([char]0x4F20); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x4E0B); [void]$sb.Append([char]0x8F7D); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x9884); [void]$sb.Append([char]0x89C8); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x4EAB); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5143); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
$new_file = $sb.ToString()

Write-Host "Old file term: $old_file"
Write-Host "New file term: $new_file"
Write-Host "Contains old_file: $($content.Contains($old_file))"
$content = $content.Replace($old_file, $new_file)

# Add quota: "用户可为文件添加自定义元数据信息" -> add "，同时支持配额申请功能"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237); [void]$sb.Append([char]0x53EF); [void]$sb.Append([char]0x4E3A); [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x6DFB); [void]$sb.Append([char]0x52A0); [void]$sb.Append([char]0x81EA); [void]$sb.Append([char]0x5B9A); [void]$sb.Append([char]0x4E49); [void]$sb.Append([char]0x5143); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x4FE1); [void]$sb.Append([char]0x606F)
$old_meta = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7528); [void]$sb.Append([char]0x6237); [void]$sb.Append([char]0x53EF); [void]$sb.Append([char]0x4E3A); [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x6DFB); [void]$sb.Append([char]0x52A0); [void]$sb.Append([char]0x81EA); [void]$sb.Append([char]0x5B9A); [void]$sb.Append([char]0x4E49); [void]$sb.Append([char]0x5143); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x4FE1); [void]$sb.Append([char]0x606F); [void]$sb.Append([char]0xFF0C); [void]$sb.Append([char]0x540C); [void]$sb.Append([char]0x65F6); [void]$sb.Append([char]0x652F); [void]$sb.Append([char]0x6301); [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x989D); [void]$sb.Append([char]0x7533); [void]$sb.Append([char]0x8BF7); [void]$sb.Append([char]0x529F); [void]$sb.Append([char]0x80FD)
$new_meta = $sb.ToString()

Write-Host "Contains old_meta: $($content.Contains($old_meta))"
$content = $content.Replace($old_meta, $new_meta)

# Mod 8: "解析和向量化处理" -> "文件关联解析和向量化处理，同时提供知识库的权限授权管理功能"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5411); [void]$sb.Append([char]0x91CF); [void]$sb.Append([char]0x5316); [void]$sb.Append([char]0x5904); [void]$sb.Append([char]0x7406)
$old_kb = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x5411); [void]$sb.Append([char]0x91CF); [void]$sb.Append([char]0x5316); [void]$sb.Append([char]0x5904); [void]$sb.Append([char]0x7406); [void]$sb.Append([char]0xFF0C); [void]$sb.Append([char]0x540C); [void]$sb.Append([char]0x65F6); [void]$sb.Append([char]0x63D0); [void]$sb.Append([char]0x4F9B); [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7684); [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406); [void]$sb.Append([char]0x529F); [void]$sb.Append([char]0x80FD)
$new_kb = $sb.ToString()

Write-Host "Contains old_kb: $($content.Contains($old_kb))"
$content = $content.Replace($old_kb, $new_kb)

# Mod 9: "语义检索和问答生成" -> "语义检索、问答生成和摘要生成"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x8BED); [void]$sb.Append([char]0x4E49); [void]$sb.Append([char]0x68C0); [void]$sb.Append([char]0x7D22); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x95EE); [void]$sb.Append([char]0x7B54); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210)
$old_qa = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x8BED); [void]$sb.Append([char]0x4E49); [void]$sb.Append([char]0x68C0); [void]$sb.Append([char]0x7D22); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x95EE); [void]$sb.Append([char]0x7B54); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x6458); [void]$sb.Append([char]0x8981); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210)
$new_qa = $sb.ToString()

Write-Host "Contains old_qa: $($content.Contains($old_qa))"
$content = $content.Replace($old_qa, $new_qa)

# Mod 10b: "系统参数配置、运行状态监控和知识库维护" -> "系统参数配置、运行状态监控、操作日志查询和数据备份"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7CFB); [void]$sb.Append([char]0x7EDF); [void]$sb.Append([char]0x53C2); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x7F6E); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x8FD0); [void]$sb.Append([char]0x884C); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001); [void]$sb.Append([char]0x76D1); [void]$sb.Append([char]0x63A7); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
$old_sys = $sb.ToString()

$sb.Clear() | Out-Null; [void]$sb.Append([char]0x7CFB); [void]$sb.Append([char]0x7EDF); [void]$sb.Append([char]0x53C2); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x7F6E); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x8FD0); [void]$sb.Append([char]0x884C); [void]$sb.Append([char]0x72B6); [void]$sb.Append([char]0x6001); [void]$sb.Append([char]0x76D1); [void]$sb.Append([char]0x63A7); [void]$sb.Append([char]0x3001); [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2); [void]$sb.Append([char]0x548C); [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
$new_sys = $sb.ToString()

Write-Host "Contains old_sys: $($content.Contains($old_sys))"
$content = $content.Replace($old_sys, $new_sys)

# Write back
if ($content -ne $original) {
    [System.IO.File]::WriteAllText($rwPath, $content, [System.Text.Encoding]::UTF8)
    Write-Host "RW: File updated successfully"
} else {
    Write-Host "RW: No changes made"
}

# Verify
$verify = [System.IO.File]::ReadAllText($rwPath, [System.Text.Encoding]::UTF8)
Write-Host "=== VERIFY RW ==="
Write-Host "Vue.js: $($verify.Contains('Vue.js'))"
Write-Host "Vue3: $($verify.Contains('Vue3'))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x9884); [void]$sb.Append([char]0x89C8)
Write-Host "preview: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x914D); [void]$sb.Append([char]0x989D); [void]$sb.Append([char]0x7533); [void]$sb.Append([char]0x8BF7)
Write-Host "quota: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6587); [void]$sb.Append([char]0x4EF6); [void]$sb.Append([char]0x5173); [void]$sb.Append([char]0x8054); [void]$sb.Append([char]0x89E3); [void]$sb.Append([char]0x6790)
Write-Host "file_assoc: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6743); [void]$sb.Append([char]0x9650); [void]$sb.Append([char]0x6388); [void]$sb.Append([char]0x6743)
Write-Host "perm_auth: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6458); [void]$sb.Append([char]0x8981); [void]$sb.Append([char]0x751F); [void]$sb.Append([char]0x6210)
Write-Host "summary: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x64CD); [void]$sb.Append([char]0x4F5C); [void]$sb.Append([char]0x65E5); [void]$sb.Append([char]0x5FD7); [void]$sb.Append([char]0x67E5); [void]$sb.Append([char]0x8BE2)
Write-Host "oplog_query: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x6570); [void]$sb.Append([char]0x636E); [void]$sb.Append([char]0x5907); [void]$sb.Append([char]0x4EFD)
Write-Host "data_backup: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x5206); [void]$sb.Append([char]0x7C7B); [void]$sb.Append([char]0x7BA1); [void]$sb.Append([char]0x7406)
Write-Host "classify_mgmt: $($verify.Contains($sb.ToString()))"
$sb.Clear() | Out-Null; [void]$sb.Append([char]0x77E5); [void]$sb.Append([char]0x8BC6); [void]$sb.Append([char]0x5E93); [void]$sb.Append([char]0x7EF4); [void]$sb.Append([char]0x62A4)
Write-Host "kb_maintain: $($verify.Contains($sb.ToString()))"
