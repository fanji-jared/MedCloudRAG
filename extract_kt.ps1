[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$ktPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + "\" + [char]0x5F00 + [char]0x9898 + [char]0x62A5 + [char]0x544A + ".md"
$content = [System.IO.File]::ReadAllText($ktPath, [System.Text.Encoding]::UTF8)
$lines = $content -split "`n"
Write-Host "Line count: $($lines.Count)"
Write-Host "Line 45 length: $($lines[44].Length)"

$line45 = $lines[44]

# Check for key terms using char codes
$term_vue3 = "Vue3"
$term_vuejs = "Vue.js"
$term_kb_maintain = [char]0x77E5 + [char]0x8BC6 + [char]0x5E93 + [char]0x7EF4 + [char]0x62A4
$term_oplog_query = [char]0x64CD + [char]0x4F5C + [char]0x65E5 + [char]0x5FD7 + [char]0x67E5 + [char]0x8BE2
$term_backup = [char]0x6570 + [char]0x636E + [char]0x5907 + [char]0x4EFD + [char]0x529F + [char]0x80FD
$term_check_oplog = [char]0x67E5 + [char]0x770B + [char]0x64CD + [char]0x4F5C + [char]0x65E5 + [char]0x5FD7
$term_check_status = [char]0x67E5 + [char]0x770B + [char]0x7528 + [char]0x6237 + [char]0x72B6 + [char]0x6001
$term_preview = [char]0x9884 + [char]0x89C8
$term_quota = [char]0x914D + [char]0x989D + [char]0x7533 + [char]0x8BF7
$term_file_assoc = [char]0x6587 + [char]0x4EF6 + [char]0x5173 + [char]0x8054 + [char]0x89E3 + [char]0x6790
$term_perm_auth = [char]0x6743 + [char]0x9650 + [char]0x6388 + [char]0x6743
$term_summary = [char]0x6458 + [char]0x8981 + [char]0x751F + [char]0x6210
$term_classify = [char]0x5206 + [char]0x7C7B + [char]0x7BA1 + [char]0x7406
$term_parse_vec = [char]0x89E3 + [char]0x6790 + [char]0x548C + [char]0x5411 + [char]0x91CF + [char]0x5316 + [char]0x5904 + [char]0x7406
$term_semantic_qa = [char]0x8BED + [char]0x4E49 + [char]0x68C0 + [char]0x7D22 + [char]0x548C + [char]0x95EE + [char]0x7B54 + [char]0x751F + [char]0x6210

if ($line45.Contains($term_vue3)) { Write-Host "FOUND: Vue3" } else { Write-Host "NOT_FOUND: Vue3" }
if ($line45.Contains($term_vuejs)) { Write-Host "FOUND: Vue.js" } else { Write-Host "NOT_FOUND: Vue.js" }
if ($line45.Contains($term_kb_maintain)) { Write-Host "FOUND: 知识库维护" } else { Write-Host "NOT_FOUND: 知识库维护" }
if ($line45.Contains($term_oplog_query)) { Write-Host "FOUND: 操作日志查询" } else { Write-Host "NOT_FOUND: 操作日志查询" }
if ($line45.Contains($term_backup)) { Write-Host "FOUND: 数据备份功能" } else { Write-Host "NOT_FOUND: 数据备份功能" }
if ($line45.Contains($term_check_oplog)) { Write-Host "FOUND: 查看操作日志" } else { Write-Host "NOT_FOUND: 查看操作日志" }
if ($line45.Contains($term_check_status)) { Write-Host "FOUND: 查看用户状态" } else { Write-Host "NOT_FOUND: 查看用户状态" }
if ($line45.Contains($term_preview)) { Write-Host "FOUND: 预览" } else { Write-Host "NOT_FOUND: 预览" }
if ($line45.Contains($term_quota)) { Write-Host "FOUND: 配额申请" } else { Write-Host "NOT_FOUND: 配额申请" }
if ($line45.Contains($term_file_assoc)) { Write-Host "FOUND: 文件关联解析" } else { Write-Host "NOT_FOUND: 文件关联解析" }
if ($line45.Contains($term_perm_auth)) { Write-Host "FOUND: 权限授权" } else { Write-Host "NOT_FOUND: 权限授权" }
if ($line45.Contains($term_summary)) { Write-Host "FOUND: 摘要生成" } else { Write-Host "NOT_FOUND: 摘要生成" }
if ($line45.Contains($term_classify)) { Write-Host "FOUND: 分类管理" } else { Write-Host "NOT_FOUND: 分类管理" }
if ($line45.Contains($term_parse_vec)) { Write-Host "FOUND: 解析和向量化处理" } else { Write-Host "NOT_FOUND: 解析和向量化处理" }
if ($line45.Contains($term_semantic_qa)) { Write-Host "FOUND: 语义检索和问答生成" } else { Write-Host "NOT_FOUND: 语义检索和问答生成" }
