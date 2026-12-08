$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$gradle = Get-Command gradle -ErrorAction SilentlyContinue
if (-not $gradle) { throw 'Gradle не найден. Установите JDK 17 и Gradle 8.2+ либо запустите сборку через GitHub Actions.' }
Push-Location $projectRoot
try { gradle --no-daemon assembleDebug; Write-Host "APK: $projectRoot\app\build\outputs\apk\debug\app-debug.apk" }
finally { Pop-Location }
