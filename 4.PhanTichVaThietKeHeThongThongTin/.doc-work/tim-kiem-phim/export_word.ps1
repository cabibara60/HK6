$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$documentsToExport = @(
    @{ Source = (Join-Path $taskRoot 'Nguyễn Đức Anh - K24DTCN115 - Đảm bảo chất lượng phần mềm - Tìm kiếm phim.docx'); Target = (Join-Path $PSScriptRoot 'assignment.pdf') },
    @{ Source = (Join-Path $PSScriptRoot 'reference.docx'); Target = (Join-Path $PSScriptRoot 'reference.pdf') }
)
$wordApp = $null
try {
    $wordApp = New-Object -ComObject Word.Application
    $wordApp.Visible = $false
    $wordApp.DisplayAlerts = 0
    $wordApp.AutomationSecurity = 3
    foreach ($item in $documentsToExport) {
        if (($item.Target -like '*reference.pdf') -and (Test-Path -LiteralPath $item.Target)) { continue }
        $wordDoc = $null
        try {
            $wordDoc = $wordApp.Documents.Open($item.Source, $false, $true)
            $wordDoc.Repaginate()
            $pageCount = $wordDoc.ComputeStatistics(2)
            $wordDoc.ExportAsFixedFormat($item.Target, 17)
            Write-Output ($item.Target + ' | pages=' + $pageCount)
        } finally {
            if ($null -ne $wordDoc) { $wordDoc.Close(0) }
        }
    }
} finally {
    if ($null -ne $wordApp) { $wordApp.Quit() }
}
