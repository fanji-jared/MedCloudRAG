[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$rwPath = "c:\Users\29675\Desktop\MedCloudRAG" + "\" + [char]0x4E8C + [char]0x6B21 + [char]0x5F00 + [char]0x53D1 + [char]0x6307 + [char]0x5BFC + [char]0x6587 + [char]0x6863 + "\" + [char]0x8BBA + [char]0x6587 + [char]0x7EC8 + [char]0x7A3F + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + "\" + [char]0x4EFB + [char]0x52A1 + [char]0x4E66 + ".md"
$content = [System.IO.File]::ReadAllText($rwPath, [System.Text.Encoding]::UTF8)
$lines = $content -split "`n"
Write-Host "Line count: $($lines.Count)"
Write-Host "Line 13 length: $($lines[12].Length)"
Write-Host "---LINE 13 START---"
Write-Host $lines[12]
Write-Host "---LINE 13 END---"
