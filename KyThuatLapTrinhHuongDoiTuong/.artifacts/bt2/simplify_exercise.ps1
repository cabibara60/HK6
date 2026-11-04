$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$taskRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$reportFile = Get-ChildItem -LiteralPath $taskRoot -Filter 'BT2*.docx' -File | Select-Object -First 1
$backupPath = Join-Path $PSScriptRoot 'ban-day-du-12-trang.docx'
if (-not (Test-Path -LiteralPath $backupPath)) { Copy-Item -LiteralPath $reportFile.FullName -Destination $backupPath }
$zip = [System.IO.Compression.ZipFile]::OpenRead($backupPath)
try {
    $reader = New-Object System.IO.StreamReader($zip.GetEntry('word/document.xml').Open())
    [xml]$document = $reader.ReadToEnd()
    $reader.Close()
} finally { $zip.Dispose() }
$ns = New-Object System.Xml.XmlNamespaceManager($document.NameTable)
$ns.AddNamespace('w','http://schemas.openxmlformats.org/wordprocessingml/2006/main')
$drawings = @($document.SelectNodes('//w:p[w:r/w:drawing]', $ns) | ForEach-Object { $_.OuterXml })
$baseSection = $document.SelectSingleNode('//w:sectPr', $ns)
$body = $document.SelectSingleNode('//w:body', $ns)
$script:parts = New-Object System.Collections.Generic.List[string]
function Escape-Xml([string]$value) { [System.Security.SecurityElement]::Escape($value) }
function Add-Paragraph([string]$text, [int]$size=26, [bool]$bold=$false, [string]$align='left') {
    $boldTag = if ($bold) { '<w:b/>' } else { '' }
    $keep = if ($bold) { '<w:keepNext/>' } else { '' }
    $safe = Escape-Xml $text
    $script:parts.Add("<w:p><w:pPr><w:spacing w:after='80' w:line='259' w:lineRule='auto'/><w:jc w:val='$align'/>$keep</w:pPr><w:r><w:rPr><w:rFonts w:ascii='Times New Roman' w:hAnsi='Times New Roman' w:eastAsia='Times New Roman'/>$boldTag<w:sz w:val='$size'/></w:rPr><w:t xml:space='preserve'>$safe</w:t></w:r></w:p>")
}
function Add-Table($headers, $rows, [int]$firstWidth=2700, [int]$size=24) {
    $widths = @($firstWidth, (9524-$firstWidth))
    $tableXml = New-Object System.Text.StringBuilder
    [void]$tableXml.Append("<w:tbl><w:tblPr><w:tblStyle w:val='TableGrid'/><w:tblW w:w='9524' w:type='dxa'/><w:tblLayout w:type='fixed'/></w:tblPr><w:tblGrid><w:gridCol w:w='$($widths[0])'/><w:gridCol w:w='$($widths[1])'/></w:tblGrid>")
    $allRows = @(@{cells=$headers;header=$true})
    foreach ($row in $rows) { $allRows += @{cells=$row;header=$false} }
    foreach ($row in $allRows) {
        $headerTag = if ($row.header) { '<w:tblHeader/>' } else { '' }
        [void]$tableXml.Append("<w:tr><w:trPr><w:cantSplit/>$headerTag</w:trPr>")
        for ($i=0; $i -lt 2; $i++) {
            $shade = if ($row.header) { "<w:shd w:fill='ECECEC'/>" } else { '' }
            $boldTag = if ($row.header) { '<w:b/>' } else { '' }
            $safe = Escape-Xml $row.cells[$i]
            [void]$tableXml.Append("<w:tc><w:tcPr><w:tcW w:w='$($widths[$i])' w:type='dxa'/>$shade</w:tcPr><w:p><w:pPr><w:spacing w:before='40' w:after='60' w:line='240' w:lineRule='auto'/></w:pPr><w:r><w:rPr><w:rFonts w:ascii='Times New Roman' w:hAnsi='Times New Roman'/>$boldTag<w:sz w:val='$size'/></w:rPr><w:t>$safe</w:t></w:r></w:p></w:tc>")
        }
        [void]$tableXml.Append('</w:tr>')
    }
    [void]$tableXml.Append('</w:tbl>')
    $script:parts.Add($tableXml.ToString())
    $script:parts.Add("<w:p><w:pPr><w:spacing w:after='40'/></w:pPr></w:p>")
}
function Get-Section([bool]$landscape) {
    $section = $baseSection.CloneNode($true)
    $page = $section.SelectSingleNode('w:pgSz', $ns)
    [void]$page.SetAttribute('w', $ns.LookupNamespace('w'), $(if ($landscape) { '16838' } else { '11906' }))
    [void]$page.SetAttribute('h', $ns.LookupNamespace('w'), $(if ($landscape) { '11906' } else { '16838' }))
    if ($landscape) { [void]$page.SetAttribute('orient', $ns.LookupNamespace('w'),'landscape') } else { $page.RemoveAttribute('orient', $ns.LookupNamespace('w')) }
    return $section.OuterXml
}
function End-Section([bool]$landscape) { $script:parts.Add('<w:p><w:pPr>' + (Get-Section $landscape) + '</w:pPr></w:p>') }

Add-Paragraph 'BÀI TẬP 2: BIỂU ĐỒ LỚP VÀ ERD' 32 $true 'center'
Add-Paragraph 'Đề tài: SportHub – Đặt sân thể thao và thuê dụng cụ' 28 $true 'center'
Add-Paragraph 'Họ và tên: Nguyễn Đức Anh                    MSV: K24DTCN115'
Add-Paragraph 'Môn học: Kỹ thuật lập trình hướng đối tượng'
Add-Paragraph 'SportHub hỗ trợ khách hàng đặt sân, thuê dụng cụ và thanh toán tiền mặt. Quản trị viên quản lý sân, lịch đóng sân, dụng cụ và xác nhận thu tiền.'
Add-Paragraph '1. Biểu đồ lớp' 28 $true
Add-Paragraph 'Các lớp chính và ý nghĩa trong bài toán:'
$classRows = @(
    @('User','Lưu thông tin tài khoản, gồm khách hàng và quản trị viên.'),
    @('Court','Lưu thông tin sân, giá thuê theo giờ và trạng thái hoạt động.'),
    @('CourtClosure','Lưu khoảng thời gian sân tạm đóng và lý do đóng sân.'),
    @('Booking','Lưu đơn đặt sân: khách đặt, sân, thời gian, tổng tiền và trạng thái đơn.'),
    @('EquipmentType','Lưu loại dụng cụ, tổng số lượng và giá thuê.'),
    @('RentalAllocation','Lưu dụng cụ thuê trong một đơn, số lượng, giá thuê, số đã giao và đã trả.'),
    @('PaymentRecord','Lưu lần thu tiền của một đơn: số tiền, thời điểm và người thu.')
)
Add-Table @('Lớp','Ý nghĩa') $classRows 2381 24
Add-Paragraph 'Sơ đồ ở trang sau thể hiện thuộc tính, phương thức và quan hệ giữa các lớp. Các thuộc tính đặt private; phương thức đặt public để thực hiện thao tác nghiệp vụ.'
Add-Paragraph 'Chú thích: “−” là private; “+” là public. Bội số 1 là đúng một; 0..1 là không hoặc một; 0..* là không hoặc nhiều.' 24
End-Section $false

Add-Paragraph 'Sơ đồ lớp của SportHub' 28 $true
$script:parts.Add($drawings[0])
Add-Paragraph 'Các đường nối thể hiện quan hệ giữa các lớp; số ở hai đầu biểu thị bội số của quan hệ.' 22 $false 'center'
$script:parts.Add('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')
Add-Paragraph '2. Lược đồ cơ sở dữ liệu (ERD)' 28 $true
$script:parts.Add($drawings[1])
Add-Paragraph 'PK: khóa chính; FK: khóa ngoại; UQ: duy nhất. equipment_type_id tham chiếu equipment_types.id.' 22 $false 'center'
End-Section $true

Add-Paragraph 'Giải thích các bảng và quan hệ' 28 $true
$tableRows = @(
    @('users','Tài khoản và vai trò người dùng.'),
    @('courts','Thông tin sân và giá thuê sân.'),
    @('court_closures','Lịch đóng sân, sân bị đóng và người tạo lịch.'),
    @('bookings','Đơn đặt sân, khách đặt, khung giờ và tổng tiền.'),
    @('equipment_types','Danh mục dụng cụ, số lượng và giá thuê.'),
    @('rental_allocations','Các dòng thuê dụng cụ thuộc từng đơn đặt sân.'),
    @('payment_records','Biên nhận thu tiền của đơn đặt sân.')
)
Add-Table @('Bảng','Dữ liệu lưu trữ') $tableRows 2835 24
Add-Paragraph 'Các quan hệ trong lược đồ' 26 $true
$relationRows = @(
    @('users – bookings (1–n)','Một khách có thể tạo nhiều đơn; mỗi đơn thuộc một khách.'),
    @('courts – bookings (1–n)','Một sân có nhiều đơn ở các thời điểm khác nhau; mỗi đơn đặt một sân.'),
    @('courts – court_closures (1–n)','Một sân có thể có nhiều khoảng thời gian đóng sân.'),
    @('users – court_closures (1–n)','Một quản trị viên có thể tạo nhiều lịch đóng sân.'),
    @('bookings – rental_allocations (1–n)','Một đơn có thể có nhiều dòng thuê dụng cụ; cũng có thể không thuê.'),
    @('equipment_types – rental_allocations (1–n)','Một loại dụng cụ có thể xuất hiện trong nhiều dòng thuê.'),
    @('bookings – payment_records (1–0..1)','Một đơn có tối đa một biên nhận; chưa thu tiền thì chưa có biên nhận.'),
    @('users – payment_records (1–n)','Một quản trị viên có thể xác nhận thu tiền cho nhiều đơn.')
)
Add-Table @('Quan hệ','Giải thích') $relationRows 4025 23
Add-Paragraph 'Lưu ý: Không đặt trùng giờ trên cùng một sân; số dụng cụ thuê không vượt số còn lại. Bảng rental_allocations liên kết đơn đặt sân với loại dụng cụ và lưu số lượng thuê.' 24
$script:parts.Add((Get-Section $false))
$body.InnerXml = [string]::Join('', $script:parts)

$zip = [System.IO.Compression.ZipFile]::Open($reportFile.FullName, [System.IO.Compression.ZipArchiveMode]::Update)
try {
    $zip.GetEntry('word/document.xml').Delete()
    $entry = $zip.CreateEntry('word/document.xml')
    $writer = New-Object System.IO.StreamWriter($entry.Open(), (New-Object System.Text.UTF8Encoding($false)))
    $document.Save($writer)
    $writer.Close()
} finally { $zip.Dispose() }
Write-Output ('Updated=' + $reportFile.FullName)
Write-Output ('Tables=' + $document.SelectNodes('//w:tbl', $ns).Count)
Write-Output ('Diagrams=' + $document.SelectNodes('//w:drawing', $ns).Count)
