param([switch]$Pdf)
$ErrorActionPreference = 'Stop'
$reportRoot = Split-Path -Parent $PSScriptRoot
$reportName = 'K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe'
$docxPath = Join-Path $reportRoot ($reportName + '.docx')
$pdfPath = Join-Path $reportRoot ($reportName + '.pdf')
$wordApp = $null
$wordDocument = $null
try {
    Write-Output 'Starting Word COM'
    $wordApp = New-Object -ComObject Word.Application
    $wordApp.Visible = $false
    $wordApp.DisplayAlerts = 0
    Write-Output 'Opening document'
    $wordDocument = $wordApp.Documents.Open($docxPath, $false, $false)
    Write-Output 'Updating document fields'
    $wordDocument.Fields.Update() | Out-Null
    Write-Output 'Updating TOC by index'
    $tocCount = $wordDocument.TablesOfContents.Count
    for ($tocIndex = 1; $tocIndex -le $tocCount; $tocIndex++) {
        $toc = $wordDocument.TablesOfContents.Item($tocIndex)
        $toc.Update()
        $toc.Range.Font.Name = 'Times New Roman'
        $toc.Range.Font.Size = 10
        $toc.Range.ParagraphFormat.LineSpacingRule = 4
        $toc.Range.ParagraphFormat.LineSpacing = 12.5
        $toc.Range.ParagraphFormat.SpaceBefore = 0
        $toc.Range.ParagraphFormat.SpaceAfter = 2
        $toc.Range.ParagraphFormat.KeepWithNext = 0
        $toc.Range.ParagraphFormat.KeepTogether = 0
    }
    Write-Output 'Repaginating'
    $wordDocument.Repaginate()
    for ($tocIndex = 1; $tocIndex -le $tocCount; $tocIndex++) { $wordDocument.TablesOfContents.Item($tocIndex).UpdatePageNumbers() }
    Write-Output 'Saving DOCX'
    $wordDocument.Save()
    if ($Pdf) {
        Write-Output 'Exporting PDF'
        $wordDocument.ExportAsFixedFormat($pdfPath, 17)
    }
    $pageCount = $wordDocument.ComputeStatistics(2)
    $pageTexts = [System.Collections.Generic.List[object]]::new()
    for ($pageIndex = 1; $pageIndex -le $pageCount; $pageIndex++) {
        $startRange = $wordDocument.GoTo(1, 1, $pageIndex)
        $startPosition = $startRange.Start
        if ($pageIndex -lt $pageCount) {
            $endRange = $wordDocument.GoTo(1, 1, ($pageIndex + 1))
            $endPosition = $endRange.Start
        } else { $endPosition = $wordDocument.Content.End }
        $pageTexts.Add([pscustomobject]@{page=$pageIndex; text=$wordDocument.Range($startPosition, $endPosition).Text})
    }
    $pageTexts | ConvertTo-Json -Depth 3 | Set-Content -Encoding UTF8 (Join-Path $reportRoot '.work/word-pages.json')
    Write-Output ('Word rendered pages: ' + $wordDocument.ComputeStatistics(2))
    if ($Pdf) { Write-Output ('PDF: ' + $pdfPath) }
}
finally {
    if ($null -ne $wordDocument) {
        $wordDocument.Close(0)
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($wordDocument) | Out-Null
    }
    if ($null -ne $wordApp) {
        $wordApp.Quit()
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($wordApp) | Out-Null
    }
}
