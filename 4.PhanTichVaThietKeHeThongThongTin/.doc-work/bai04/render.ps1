$ErrorActionPreference = 'Stop'
$rootDir = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$sourceDoc = Join-Path $rootDir '2026-11-10\N02 Nguyễn Đức Anh.docx'
$targetPdf = Join-Path $PSScriptRoot 'Bai04.pdf'
$app = $null
$doc = $null
try {
    $app = New-Object -ComObject Word.Application
    $app.Visible = $false
    $app.DisplayAlerts = 0
    $app.AutomationSecurity = 3
    $doc = $app.Documents.Open($sourceDoc, $false, $true)
    $doc.Repaginate()
    $count = $doc.ComputeStatistics(2)
    $doc.ExportAsFixedFormat($targetPdf, 17)
    Write-Output ('Word pages: ' + $count)
} finally {
    if ($null -ne $doc) { $doc.Close(0) }
    if ($null -ne $app) { $app.Quit() }
}
