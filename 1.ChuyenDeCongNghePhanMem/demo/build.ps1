param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$MavenCommand = 'mvn',
    [string]$NpmCommand = 'npm'
)
$ErrorActionPreference = 'Stop'
if ($JavaHome) { $env:JAVA_HOME = $JavaHome }
Push-Location (Join-Path $PSScriptRoot 'frontend')
try {
    & $NpmCommand ci --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'Không cài được thư viện giao diện.' }
    & $NpmCommand run build
    if ($LASTEXITCODE -ne 0) { throw 'Build giao diện thất bại.' }
} finally { Pop-Location }
$static = Join-Path $PSScriptRoot 'backend\src\main\resources\static'
New-Item -ItemType Directory -Path $static -Force | Out-Null
Copy-Item -Path (Join-Path $PSScriptRoot 'frontend\dist\*') -Destination $static -Recurse -Force
Push-Location (Join-Path $PSScriptRoot 'backend')
try {
    & $MavenCommand -B -ntp -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw 'Build Java thất bại.' }
} finally { Pop-Location }
Write-Output 'Đã đóng gói: backend/target/room-booking-demo-1.0.0.jar'
