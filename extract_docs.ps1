[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Add-Type -AssemblyName System.IO.Compression.FileSystem

# 读取docx文件的函数
function Read-DocxContent($filePath) {
    $zipPath = "temp_$([System.Guid]::NewGuid().ToString().Substring(0,8)).zip"
    $extractPath = "temp_docx_$([System.Guid]::NewGuid().ToString().Substring(0,8))"
    
    try {
        Copy-Item $filePath $zipPath -Force
        [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $extractPath)
        
        $xmlPath = Join-Path $extractPath "word\document.xml"
        [xml]$xml = Get-Content $xmlPath -Encoding UTF8
        
        $ns = New-Object System.Xml.XmlNamespaceManager($xml.NameTable)
        $ns.AddNamespace("w", "http://schemas.openxmlformats.org/wordprocessingml/2006/main")
        
        $textNodes = $xml.SelectNodes("//w:t", $ns)
        $fullText = ($textNodes | ForEach-Object { $_.InnerText }) -join ""
        
        return $fullText
    }
    finally {
        if (Test-Path $zipPath) { Remove-Item $zipPath -Force }
        if (Test-Path $extractPath) { Remove-Item $extractPath -Recurse -Force }
    }
}

# 读取所有docx文件
$files = Get-ChildItem -Path "." -Filter "*.docx"

foreach ($file in $files) {
    Write-Host "========== $($file.Name) ==========" -ForegroundColor Green
    $content = Read-DocxContent $file.FullName
    Write-Host $content
    Write-Host ""
}
